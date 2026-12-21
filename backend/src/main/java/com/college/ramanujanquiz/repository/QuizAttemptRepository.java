package com.college.ramanujanquiz.repository;

import com.college.ramanujanquiz.entity.AttemptStatus;
import com.college.ramanujanquiz.entity.QuizAttempt;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    Optional<QuizAttempt> findByStudentId(Long studentId);

    @Query("SELECT a FROM QuizAttempt a JOIN FETCH a.student WHERE a.id = :id")
    Optional<QuizAttempt> findByIdWithStudent(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM QuizAttempt a JOIN FETCH a.student WHERE a.id = :id")
    Optional<QuizAttempt> findByIdForUpdate(@Param("id") Long id);

    long countByStatus(AttemptStatus status);
    long countByStatusAndQualifiedTrue(AttemptStatus status);
    long countByStatusAndQualifiedFalse(AttemptStatus status);
    long countByStatusAndLastHeartbeatAtAfter(AttemptStatus status, Instant since);

    @Query("SELECT AVG(a.score) FROM QuizAttempt a WHERE a.status = 'SUBMITTED'")
    Double findAverageScore();

    @Query("SELECT MAX(a.score) FROM QuizAttempt a WHERE a.status = 'SUBMITTED'")
    Integer findHighestScore();

    @Query("SELECT a FROM QuizAttempt a JOIN FETCH a.student s ORDER BY a.score DESC, s.registerNumber ASC")
    List<QuizAttempt> findAllWithStudentOrdered();

    @Query("SELECT a FROM QuizAttempt a WHERE a.status = 'IN_PROGRESS' AND a.expiresAt < :now")
    List<QuizAttempt> findExpiredInProgress(@Param("now") Instant now);
}
