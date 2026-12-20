package com.college.ramanujanquiz.controller;

import com.college.ramanujanquiz.dto.*;
import com.college.ramanujanquiz.entity.QuizSettings;
import com.college.ramanujanquiz.service.AdminService;
import com.college.ramanujanquiz.service.CertificateService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;
    private final CertificateService certificateService;

    public AdminController(AdminService adminService, CertificateService certificateService) {
        this.adminService = adminService;
        this.certificateService = certificateService;
    }

    @GetMapping("/stats")
    public AdminDashboardStatsDto stats() {
        return adminService.getStats();
    }

    @GetMapping("/students")
    public List<AdminStudentRowDto> students(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String yearOfStudy,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean qualified) {
        return adminService.listStudents(search, department, yearOfStudy, status, qualified);
    }

    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String yearOfStudy,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean qualified) {
        byte[] csv = adminService.exportCsv(search, department, yearOfStudy, status, qualified);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("ramanujan-quiz-2026-results.csv").build().toString())
                .body(csv);
    }

    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String yearOfStudy,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean qualified) {
        byte[] xlsx = adminService.exportExcel(search, department, yearOfStudy, status, qualified);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("ramanujan-quiz-2026-results.xlsx").build().toString())
                .body(xlsx);
    }

    @GetMapping("/questions")
    public List<AdminQuestionDto> listQuestions() {
        return adminService.listQuestions();
    }

    @PutMapping("/questions/{id}")
    public AdminQuestionDto updateQuestion(@PathVariable Long id,
                                           @Valid @RequestBody UpdateQuestionRequest req) {
        return adminService.updateQuestion(id, req);
    }

    @GetMapping("/settings")
    public QuizSettingsDto getSettings() {
        return adminService.getSettings();
    }

    @PutMapping("/settings")
    public QuizSettingsDto updateSettings(@RequestBody QuizSettingsDto req) {
        return adminService.updateSettings(req);
    }

    @PostMapping(value = "/certificate-template", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public QuizSettingsDto uploadTemplate(@RequestParam("file") MultipartFile file) {
        QuizSettings updated = certificateService.uploadTemplate(file);
        return adminService.toSettingsDto(updated);
    }

    @GetMapping("/certificate-template")
    public ResponseEntity<byte[]> getTemplatePreview() {
        CertificateService.TemplateFileData data = certificateService.getTemplateFile();
        if (data == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(data.contentType()))
                .body(data.bytes());
    }

    @GetMapping("/certificates/{attemptId}")
    public ResponseEntity<byte[]> downloadStudentCertificate(@PathVariable Long attemptId) {
        byte[] pdf = certificateService.generateCertificateForAdmin(attemptId);
        String filename = certificateService.buildDownloadFilename(attemptId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename).build().toString())
                .body(pdf);
    }
}
