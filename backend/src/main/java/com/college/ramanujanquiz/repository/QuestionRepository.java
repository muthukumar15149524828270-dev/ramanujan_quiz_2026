package com.college.ramanujanquiz.repository;

import com.college.ramanujanquiz.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    @Query("SELECT DISTINCT q FROM Question q LEFT JOIN FETCH q.options WHERE q.questionSet = :set AND q.active = true ORDER BY q.questionNumber ASC")
    List<Question> findActiveWithOptionsBySet(@Param("set") String questionSet);

    @Query("SELECT DISTINCT q FROM Question q LEFT JOIN FETCH q.options ORDER BY q.questionNumber ASC")
    List<Question> findAllWithOptionsOrdered();

    Optional<Question> findByQuestionNumber(Integer questionNumber);
    long countByQuestionSetAndActiveTrue(String questionSet);
}
