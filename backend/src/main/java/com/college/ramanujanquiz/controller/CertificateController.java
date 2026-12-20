package com.college.ramanujanquiz.controller;

import com.college.ramanujanquiz.exception.ApiException;
import com.college.ramanujanquiz.security.StudentAttemptAuth;
import com.college.ramanujanquiz.service.CertificateService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/certificates")
public class CertificateController {
    private final CertificateService certificateService;

    public CertificateController(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @GetMapping("/my-certificate")
    public ResponseEntity<byte[]> downloadMyCertificate(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof StudentAttemptAuth sa)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Student authentication required.");
        }
        byte[] pdf = certificateService.generateCertificateForStudent(sa);
        String filename = certificateService.buildDownloadFilename(sa.attemptId());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(filename).build().toString())
                .body(pdf);
    }
}
