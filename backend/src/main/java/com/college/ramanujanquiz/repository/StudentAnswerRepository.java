package com.college.ramanujanquiz.repository;

import com.college.ramanujanquiz.entity.StudentAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface StudentAnswerRepository extends JpaRepository<StudentAnswer, Long> {
    Optional<StudentAnswer> findByAttemptIdAndQuestionId(Long attemptId, Long questionId);

    @Query("SELECT sa FROM StudentAnswer sa JOIN FETCH sa.question q LEFT JOIN FETCH sa.selectedOption o WHERE sa.attempt.id = :attemptId")
    List<StudentAnswer> findByAttemptIdWithQuestionAndOption(@Param("attemptId") Long attemptId);

    @Query("SELECT sa FROM StudentAnswer sa JOIN FETCH sa.question WHERE sa.attempt.id = :attemptId")
    List<StudentAnswer> findByAttemptIdWithQuestion(@Param("attemptId") Long attemptId);
}
