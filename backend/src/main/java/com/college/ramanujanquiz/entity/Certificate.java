package com.college.ramanujanquiz.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "certificates", indexes = {
        @Index(name = "idx_certificates_student", columnList = "student_id")
})
public class Certificate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "certificate_code", nullable = false, unique = true, length = 64)
    private String certificateCode;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false, unique = true)
    private QuizAttempt attempt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "score_snapshot", nullable = false)
    private Integer scoreSnapshot;

    @Column(name = "issued_at", nullable = false, updatable = false)
    private Instant issuedAt;

    @Column(name = "download_count", nullable = false)
    private Integer downloadCount = 0;

    @Column(name = "last_downloaded_at")
    private Instant lastDownloadedAt;

    @PrePersist
    void onCreate() {
        this.issuedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getCertificateCode() { return certificateCode; }
    public void setCertificateCode(String certificateCode) { this.certificateCode = certificateCode; }
    public QuizAttempt getAttempt() { return attempt; }
    public void setAttempt(QuizAttempt attempt) { this.attempt = attempt; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Integer getScoreSnapshot() { return scoreSnapshot; }
    public void setScoreSnapshot(Integer scoreSnapshot) { this.scoreSnapshot = scoreSnapshot; }
    public Instant getIssuedAt() { return issuedAt; }
    public Integer getDownloadCount() { return downloadCount; }
    public void setDownloadCount(Integer downloadCount) { this.downloadCount = downloadCount; }
    public Instant getLastDownloadedAt() { return lastDownloadedAt; }
    public void setLastDownloadedAt(Instant lastDownloadedAt) { this.lastDownloadedAt = lastDownloadedAt; }
}
