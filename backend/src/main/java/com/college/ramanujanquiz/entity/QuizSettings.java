package com.college.ramanujanquiz.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "quiz_settings")
public class QuizSettings {
    @Id
    private Integer id = 1;

    @Column(name = "college_name", nullable = false, length = 200)
    private String collegeName = "Department of Mathematics & Engineering";

    @Column(name = "event_title", nullable = false, length = 200)
    private String eventTitle = "Ramanujan Birthday Mathematics Quiz 2026";

    @Column(name = "event_subtitle", nullable = false, length = 200)
    private String eventSubtitle = "Engineering Mathematics – Matrix and Calculus (Set A)";

    @Column(name = "event_date", nullable = false, length = 60)
    private String eventDate = "22 December 2026";

    @Column(name = "question_set", nullable = false, length = 10)
    private String questionSet = "SET_A";

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes = 25;

    /** Exclusive threshold: only score > 20 qualifies (21 to 25). */
    @Column(name = "passing_score_exclusive", nullable = false)
    private Integer passingScoreExclusive = 20;

    @Column(name = "registration_enabled", nullable = false)
    private boolean registrationEnabled = true;

    @Column(name = "quiz_open", nullable = false)
    private boolean quizOpen = true;

    @Column(name = "answer_key_visible", nullable = false)
    private boolean answerKeyVisible = false;

    @Column(name = "template_filename", length = 255)
    private String templateFilename;

    @Column(name = "template_content_type", length = 100)
    private String templateContentType;

    @Column(name = "template_width_px")
    private Integer templateWidthPx;

    @Column(name = "template_height_px")
    private Integer templateHeightPx;

    @Column(name = "cert_name_x_pct", nullable = false)
    private Double certNameXPct = 0.50;
    @Column(name = "cert_name_y_pct", nullable = false)
    private Double certNameYPct = 0.48;
    @Column(name = "cert_name_font_size", nullable = false)
    private Double certNameFontSize = 28.0;

    @Column(name = "cert_reg_x_pct", nullable = false)
    private Double certRegXPct = 0.50;
    @Column(name = "cert_reg_y_pct", nullable = false)
    private Double certRegYPct = 0.54;
    @Column(name = "cert_reg_font_size", nullable = false)
    private Double certRegFontSize = 15.0;
    @Column(name = "cert_show_reg_no", nullable = false)
    private boolean certShowRegNo = true;

    @Column(name = "cert_dept_x_pct", nullable = false)
    private Double certDeptXPct = 0.50;
    @Column(name = "cert_dept_y_pct", nullable = false)
    private Double certDeptYPct = 0.59;
    @Column(name = "cert_dept_font_size", nullable = false)
    private Double certDeptFontSize = 14.0;
    @Column(name = "cert_show_dept", nullable = false)
    private boolean certShowDept = true;

    @Column(name = "cert_score_x_pct", nullable = false)
    private Double certScoreXPct = 0.50;
    @Column(name = "cert_score_y_pct", nullable = false)
    private Double certScoreYPct = 0.65;
    @Column(name = "cert_score_font_size", nullable = false)
    private Double certScoreFontSize = 14.0;
    @Column(name = "cert_show_score", nullable = false)
    private boolean certShowScore = true;

    @Column(name = "cert_event_x_pct", nullable = false)
    private Double certEventXPct = 0.50;
    @Column(name = "cert_event_y_pct", nullable = false)
    private Double certEventYPct = 0.72;
    @Column(name = "cert_event_font_size", nullable = false)
    private Double certEventFontSize = 14.0;
    @Column(name = "cert_show_event", nullable = false)
    private boolean certShowEvent = false;

    @Column(name = "cert_date_x_pct", nullable = false)
    private Double certDateXPct = 0.28;
    @Column(name = "cert_date_y_pct", nullable = false)
    private Double certDateYPct = 0.84;
    @Column(name = "cert_date_font_size", nullable = false)
    private Double certDateFontSize = 12.0;
    @Column(name = "cert_show_date", nullable = false)
    private boolean certShowDate = true;

    @Column(name = "cert_id_x_pct", nullable = false)
    private Double certIdXPct = 0.76;
    @Column(name = "cert_id_y_pct", nullable = false)
    private Double certIdYPct = 0.90;
    @Column(name = "cert_id_font_size", nullable = false)
    private Double certIdFontSize = 10.0;
    @Column(name = "cert_show_id", nullable = false)
    private boolean certShowId = true;

    @Column(name = "cert_text_color_hex", nullable = false, length = 7)
    private String certTextColorHex = "#0B1F3A";

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    void onSave() {
        this.updatedAt = Instant.now();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCollegeName() { return collegeName; }
    public void setCollegeName(String collegeName) { this.collegeName = collegeName; }
    public String getEventTitle() { return eventTitle; }
    public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }
    public String getEventSubtitle() { return eventSubtitle; }
    public void setEventSubtitle(String eventSubtitle) { this.eventSubtitle = eventSubtitle; }
    public String getEventDate() { return eventDate; }
    public void setEventDate(String eventDate) { this.eventDate = eventDate; }
    public String getQuestionSet() { return questionSet; }
    public void setQuestionSet(String questionSet) { this.questionSet = questionSet; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
    public Integer getPassingScoreExclusive() { return passingScoreExclusive; }
    public void setPassingScoreExclusive(Integer passingScoreExclusive) { this.passingScoreExclusive = passingScoreExclusive; }
    public boolean isRegistrationEnabled() { return registrationEnabled; }
    public void setRegistrationEnabled(boolean registrationEnabled) { this.registrationEnabled = registrationEnabled; }
    public boolean isQuizOpen() { return quizOpen; }
    public void setQuizOpen(boolean quizOpen) { this.quizOpen = quizOpen; }
    public boolean isAnswerKeyVisible() { return answerKeyVisible; }
    public void setAnswerKeyVisible(boolean answerKeyVisible) { this.answerKeyVisible = answerKeyVisible; }
    public String getTemplateFilename() { return templateFilename; }
    public void setTemplateFilename(String templateFilename) { this.templateFilename = templateFilename; }
    public String getTemplateContentType() { return templateContentType; }
    public void setTemplateContentType(String templateContentType) { this.templateContentType = templateContentType; }
    public Integer getTemplateWidthPx() { return templateWidthPx; }
    public void setTemplateWidthPx(Integer templateWidthPx) { this.templateWidthPx = templateWidthPx; }
    public Integer getTemplateHeightPx() { return templateHeightPx; }
    public void setTemplateHeightPx(Integer templateHeightPx) { this.templateHeightPx = templateHeightPx; }
    public Double getCertNameXPct() { return certNameXPct; }
    public void setCertNameXPct(Double certNameXPct) { this.certNameXPct = certNameXPct; }
    public Double getCertNameYPct() { return certNameYPct; }
    public void setCertNameYPct(Double certNameYPct) { this.certNameYPct = certNameYPct; }
    public Double getCertNameFontSize() { return certNameFontSize; }
    public void setCertNameFontSize(Double certNameFontSize) { this.certNameFontSize = certNameFontSize; }
    public Double getCertRegXPct() { return certRegXPct; }
    public void setCertRegXPct(Double certRegXPct) { this.certRegXPct = certRegXPct; }
    public Double getCertRegYPct() { return certRegYPct; }
    public void setCertRegYPct(Double certRegYPct) { this.certRegYPct = certRegYPct; }
    public Double getCertRegFontSize() { return certRegFontSize; }
    public void setCertRegFontSize(Double certRegFontSize) { this.certRegFontSize = certRegFontSize; }
    public boolean isCertShowRegNo() { return certShowRegNo; }
    public void setCertShowRegNo(boolean certShowRegNo) { this.certShowRegNo = certShowRegNo; }
    public Double getCertDeptXPct() { return certDeptXPct; }
    public void setCertDeptXPct(Double certDeptXPct) { this.certDeptXPct = certDeptXPct; }
    public Double getCertDeptYPct() { return certDeptYPct; }
    public void setCertDeptYPct(Double certDeptYPct) { this.certDeptYPct = certDeptYPct; }
    public Double getCertDeptFontSize() { return certDeptFontSize; }
    public void setCertDeptFontSize(Double certDeptFontSize) { this.certDeptFontSize = certDeptFontSize; }
    public boolean isCertShowDept() { return certShowDept; }
    public void setCertShowDept(boolean certShowDept) { this.certShowDept = certShowDept; }
    public Double getCertScoreXPct() { return certScoreXPct; }
    public void setCertScoreXPct(Double certScoreXPct) { this.certScoreXPct = certScoreXPct; }
    public Double getCertScoreYPct() { return certScoreYPct; }
    public void setCertScoreYPct(Double certScoreYPct) { this.certScoreYPct = certScoreYPct; }
    public Double getCertScoreFontSize() { return certScoreFontSize; }
    public void setCertScoreFontSize(Double certScoreFontSize) { this.certScoreFontSize = certScoreFontSize; }
    public boolean isCertShowScore() { return certShowScore; }
    public void setCertShowScore(boolean certShowScore) { this.certShowScore = certShowScore; }
    public Double getCertEventXPct() { return certEventXPct; }
    public void setCertEventXPct(Double certEventXPct) { this.certEventXPct = certEventXPct; }
    public Double getCertEventYPct() { return certEventYPct; }
    public void setCertEventYPct(Double certEventYPct) { this.certEventYPct = certEventYPct; }
    public Double getCertEventFontSize() { return certEventFontSize; }
    public void setCertEventFontSize(Double certEventFontSize) { this.certEventFontSize = certEventFontSize; }
    public boolean isCertShowEvent() { return certShowEvent; }
    public void setCertShowEvent(boolean certShowEvent) { this.certShowEvent = certShowEvent; }
    public Double getCertDateXPct() { return certDateXPct; }
    public void setCertDateXPct(Double certDateXPct) { this.certDateXPct = certDateXPct; }
    public Double getCertDateYPct() { return certDateYPct; }
    public void setCertDateYPct(Double certDateYPct) { this.certDateYPct = certDateYPct; }
    public Double getCertDateFontSize() { return certDateFontSize; }
    public void setCertDateFontSize(Double certDateFontSize) { this.certDateFontSize = certDateFontSize; }
    public boolean isCertShowDate() { return certShowDate; }
    public void setCertShowDate(boolean certShowDate) { this.certShowDate = certShowDate; }
    public Double getCertIdXPct() { return certIdXPct; }
    public void setCertIdXPct(Double certIdXPct) { this.certIdXPct = certIdXPct; }
    public Double getCertIdYPct() { return certIdYPct; }
    public void setCertIdYPct(Double certIdYPct) { this.certIdYPct = certIdYPct; }
    public Double getCertIdFontSize() { return certIdFontSize; }
    public void setCertIdFontSize(Double certIdFontSize) { this.certIdFontSize = certIdFontSize; }
    public boolean isCertShowId() { return certShowId; }
    public void setCertShowId(boolean certShowId) { this.certShowId = certShowId; }
    public String getCertTextColorHex() { return certTextColorHex; }
    public void setCertTextColorHex(String certTextColorHex) { this.certTextColorHex = certTextColorHex; }
    public Instant getUpdatedAt() { return updatedAt; }
}
