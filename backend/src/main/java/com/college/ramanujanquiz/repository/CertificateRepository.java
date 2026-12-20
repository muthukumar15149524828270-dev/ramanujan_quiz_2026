package com.college.ramanujanquiz.repository;

import com.college.ramanujanquiz.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    Optional<Certificate> findByAttemptId(Long attemptId);
    Optional<Certificate> findByCertificateCode(String certificateCode);

    @Query("SELECT c FROM Certificate c JOIN FETCH c.student JOIN FETCH c.attempt WHERE c.attempt.id = :attemptId")
    Optional<Certificate> findByAttemptIdWithDetails(@Param("attemptId") Long attemptId);
}
