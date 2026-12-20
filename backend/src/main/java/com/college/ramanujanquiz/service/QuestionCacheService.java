package com.college.ramanujanquiz.service;

import com.college.ramanujanquiz.dto.OptionPublicDto;
import com.college.ramanujanquiz.dto.QuestionPublicDto;
import com.college.ramanujanquiz.entity.Option;
import com.college.ramanujanquiz.entity.Question;
import com.college.ramanujanquiz.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory cache of active quiz questions WITHOUT answer keys.
 * Allows 600 simultaneous students to start the quiz with zero DB join pressure.
 * Automatically invalidated whenever an admin updates or creates a question.
 */
@Service
public class QuestionCacheService {
    private final QuestionRepository questionRepository;
    private final Map<String, List<QuestionPublicDto>> publicCache = new ConcurrentHashMap<>();
    private final Map<String, Map<Long, String>> answerKeyCache = new ConcurrentHashMap<>();

    public QuestionCacheService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @Transactional(readOnly = true)
    public List<QuestionPublicDto> getPublicQuestions(String questionSet) {
        return publicCache.computeIfAbsent(questionSet, set -> {
            List<Question> rows = questionRepository.findActiveWithOptionsBySet(set);
            return rows.stream()
                    .sorted(Comparator.comparing(Question::getQuestionNumber))
                    .map(q -> new QuestionPublicDto(
                            q.getId(),
                            q.getQuestionNumber(),
                            q.getSectionTitle(),
                            q.getQuestionText(),
                            q.getMarks(),
                            q.getOptions().stream()
                                    .sorted(Comparator.comparing(Option::getSortOrder))
                                    // CRITICAL: never include isCorrect in student-facing DTO
                                    .map(o -> new OptionPublicDto(o.getId(), o.getOptionKey(), o.getOptionText(), o.getSortOrder()))
                                    .toList()
                    ))
                    .toList();
        });
    }

    /** Internal backend-only lookup for fast, authoritative scoring inside transactions. */
    @Transactional(readOnly = true)
    public Map<Long, String> getCorrectOptionKeys(String questionSet) {
        return answerKeyCache.computeIfAbsent(questionSet, set -> {
            List<Question> rows = questionRepository.findActiveWithOptionsBySet(set);
            Map<Long, String> map = new ConcurrentHashMap<>();
            for (Question q : rows) {
                q.getOptions().stream()
                        .filter(Option::isCorrect)
                        .findFirst()
                        .ifPresent(o -> map.put(q.getId(), o.getOptionKey()));
            }
            return Map.copyOf(map);
        });
    }

    public void evictAll() {
        publicCache.clear();
        answerKeyCache.clear();
    }
}
