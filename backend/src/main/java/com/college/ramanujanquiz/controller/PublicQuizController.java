package com.college.ramanujanquiz.controller;

import com.college.ramanujanquiz.dto.AdminQuestionDto;
import com.college.ramanujanquiz.dto.PublicQuizInfoResponse;
import com.college.ramanujanquiz.entity.QuizSettings;
import com.college.ramanujanquiz.exception.ApiException;
import com.college.ramanujanquiz.service.AdminService;
import com.college.ramanujanquiz.service.StudentQuizService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicQuizController {
    private final StudentQuizService studentQuizService;
    private final AdminService adminService;

    public PublicQuizController(StudentQuizService studentQuizService, AdminService adminService) {
        this.studentQuizService = studentQuizService;
        this.adminService = adminService;
    }

    @GetMapping("/info")
    public PublicQuizInfoResponse info() {
        return studentQuizService.getPublicInfo();
    }

    /**
     * Strictly blocks answer key access before the quiz closes.
     */
    @GetMapping("/answer-key")
    public List<Map<String, Object>> answerKey() {
        QuizSettings s = studentQuizService.getSettings();
        if (s.isQuizOpen() || !s.isAnswerKeyVisible()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ANSWER_KEY_HIDDEN",
                    "The answer key is not available until the quiz has officially closed.");
        }
        return adminService.listQuestions().stream()
                .filter(AdminQuestionDto::active)
                .map(q -> {
                    String correctKey = q.options().stream()
                            .filter(o -> o.correct())
                            .map(o -> o.optionKey())
                            .findFirst().orElse("");
                    String correctText = q.options().stream()
                            .filter(o -> o.correct())
                            .map(o -> o.optionText())
                            .findFirst().orElse("");
                    return Map.<String, Object>of(
                            "questionNumber", q.questionNumber(),
                            "questionText", q.questionText(),
                            "correctOptionKey", correctKey,
                            "correctOptionText", correctText
                    );
                }).toList();
    }
}
