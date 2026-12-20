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

    @Query("""
        SELECT a FROM QuizAttempt a JOIN FETCH a.student s
        WHERE (:search IS NULL OR LOWER(s.registerNumber) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(s.fullName) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:department IS NULL OR LOWER(s.department) = LOWER(:department))
          AND (:yearOfStudy IS NULL OR LOWER(s.yearOfStudy) = LOWER(:yearOfStudy))
          AND (:status IS NULL OR a.status = :status)
          AND (:qualified IS NULL OR a.qualified = :qualified)
        ORDER BY a.score DESC, s.registerNumber ASC
        """)
    List<QuizAttempt> searchAttempts(
            @Param("search") String search,
            @Param("department") String department,
            @Param("yearOfStudy") String yearOfStudy,
            @Param("status") AttemptStatus status,
            @Param("qualified") Boolean qualified
    );

    @Query("SELECT a FROM QuizAttempt a WHERE a.status = 'IN_PROGRESS' AND a.expiresAt < :now")
    List<QuizAttempt> findExpiredInProgress(@Param("now") Instant now);
}
