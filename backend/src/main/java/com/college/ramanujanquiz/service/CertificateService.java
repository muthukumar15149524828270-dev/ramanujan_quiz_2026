package com.college.ramanujanquiz.service;

import com.college.ramanujanquiz.config.AppProperties;
import com.college.ramanujanquiz.entity.AttemptStatus;
import com.college.ramanujanquiz.entity.Certificate;
import com.college.ramanujanquiz.entity.QuizAttempt;
import com.college.ramanujanquiz.entity.QuizSettings;
import com.college.ramanujanquiz.entity.Student;
import com.college.ramanujanquiz.exception.ApiException;
import com.college.ramanujanquiz.repository.CertificateRepository;
import com.college.ramanujanquiz.repository.QuizAttemptRepository;
import com.college.ramanujanquiz.repository.QuizSettingsRepository;
import com.college.ramanujanquiz.security.StudentAttemptAuth;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.Set;

/**
 * High-resolution PDF certificate generator.
 * Uses the college's uploaded original certificate template (PNG, JPG, or PDF) as background
 * preserving exact dimensions and aspect ratio, without redesigning it.
 * Strictly validates score > 20 (21–25) on the backend on EVERY request.
 */
@Service
public class CertificateService {
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/png", "image/jpeg", "image/jpg", "application/pdf"
    );

    private final CertificateRepository certificateRepository;
    private final QuizAttemptRepository attemptRepository;
    private final QuizSettingsRepository settingsRepository;
    private final Path storageDir;

    public CertificateService(CertificateRepository certificateRepository,
                              QuizAttemptRepository attemptRepository,
                              QuizSettingsRepository settingsRepository,
                              AppProperties properties) {
        this.certificateRepository = certificateRepository;
        this.attemptRepository = attemptRepository;
        this.settingsRepository = settingsRepository;
        this.storageDir = Paths.get(properties.getCertificates().getStorageDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.storageDir);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create certificate storage directory: " + this.storageDir, e);
        }
    }

    @Transactional
    public byte[] generateCertificateForStudent(StudentAttemptAuth auth) {
        QuizAttempt attempt = attemptRepository.findByIdWithStudent(auth.attemptId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ATTEMPT_NOT_FOUND", "Quiz attempt not found."));
        if (!attempt.getStudent().getId().equals(auth.studentId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Access denied.");
        }
        return generateAndTrack(attempt);
    }

    @Transactional
    public byte[] generateCertificateForAdmin(Long attemptId) {
        QuizAttempt attempt = attemptRepository.findByIdWithStudent(attemptId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ATTEMPT_NOT_FOUND", "Quiz attempt not found."));
        return generateAndTrack(attempt);
    }

    public String buildDownloadFilename(Long attemptId) {
        return attemptRepository.findByIdWithStudent(attemptId)
                .map(a -> "Ramanujan_Quiz_Certificate_" + a.getStudent().getRegisterNumber() + ".pdf")
                .orElse("Ramanujan_Quiz_Certificate.pdf");
    }

    @Transactional
    public QuizSettings uploadTemplate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "EMPTY_FILE", "Please select a certificate template file.");
        }
        String contentType = file.getContentType() != null ? file.getContentType().toLowerCase() : "";
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "template";
        String ext = getSafeExtension(original, contentType);
        if (!ALLOWED_CONTENT_TYPES.contains(contentType) && ext == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_FILE_TYPE",
                    "Only PNG, JPG/JPEG, or single-page PDF certificate templates are supported.");
        }
        if (ext == null) {
            ext = contentType.equals("application/pdf") ? ".pdf" : contentType.equals("image/png") ? ".png" : ".jpg";
        }

        String storedName = "college-certificate-template" + ext;
        Path target = storageDir.resolve(storedName).normalize();
        if (!target.startsWith(storageDir)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PATH", "Invalid filename.");
        }

        try {
            // Remove older template files with different extensions
            for (String oldExt : new String[]{".png", ".jpg", ".jpeg", ".pdf"}) {
                Path oldFile = storageDir.resolve("college-certificate-template" + oldExt);
                if (!oldFile.equals(target)) {
                    Files.deleteIfExists(oldFile);
                }
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            int widthPx = 0;
            int heightPx = 0;
            if (".pdf".equals(ext)) {
                try (PDDocument doc = Loader.loadPDF(target.toFile())) {
                    if (doc.getNumberOfPages() == 0) {
                        Files.deleteIfExists(target);
                        throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PDF", "Uploaded PDF contains no pages.");
                    }
                    PDRectangle box = doc.getPage(0).getMediaBox();
                    widthPx = Math.round(box.getWidth());
                    heightPx = Math.round(box.getHeight());
                }
            } else {
                BufferedImage img = ImageIO.read(target.toFile());
                if (img == null) {
                    Files.deleteIfExists(target);
                    throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_IMAGE", "Could not read image dimensions.");
                }
                widthPx = img.getWidth();
                heightPx = img.getHeight();
            }

            QuizSettings settings = settingsRepository.findById(1).orElseGet(() -> {
                QuizSettings s = new QuizSettings();
                s.setId(1);
                return s;
            });
            settings.setTemplateFilename(storedName);
            settings.setTemplateContentType(ext.equals(".pdf") ? "application/pdf" : ext.equals(".png") ? "image/png" : "image/jpeg");
            settings.setTemplateWidthPx(widthPx);
            settings.setTemplateHeightPx(heightPx);
            return settingsRepository.save(settings);
        } catch (ApiException ae) {
            throw ae;
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "TEMPLATE_SAVE_FAILED",
                    "Failed to store certificate template: " + e.getMessage());
        }
    }

    public record TemplateFileData(byte[] bytes, String contentType, String filename) {}

    @Transactional(readOnly = true)
    public TemplateFileData getTemplateFile() {
        QuizSettings settings = settingsRepository.findById(1).orElse(null);
        if (settings == null || settings.getTemplateFilename() == null) {
            return null;
        }
        Path path = storageDir.resolve(settings.getTemplateFilename()).normalize();
        if (!path.startsWith(storageDir) || !Files.exists(path)) {
            return null;
        }
        try {
            return new TemplateFileData(Files.readAllBytes(path), settings.getTemplateContentType(), settings.getTemplateFilename());
        } catch (IOException e) {
            return null;
        }
    }

    private byte[] generateAndTrack(QuizAttempt attempt) {
        QuizSettings settings = settingsRepository.findById(1).orElseGet(() -> {
            QuizSettings s = new QuizSettings();
            s.setId(1);
            return s;
        });

        // Strict server-side eligibility validation every single time
        if (attempt.getStatus() != AttemptStatus.SUBMITTED) {
            throw new ApiException(HttpStatus.CONFLICT, "NOT_SUBMITTED",
                    "Quiz attempt has not been submitted yet.");
        }
        if (attempt.getScore() <= settings.getPassingScoreExclusive() || !attempt.isQualified()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "NOT_ELIGIBLE",
                    "Certificate is only available for scores above 20 (21 to 25). Your score is "
                            + attempt.getScore() + "/" + attempt.getTotalQuestions() + ".");
        }

        Certificate cert = certificateRepository.findByAttemptId(attempt.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CERT_NOT_FOUND",
                        "Certificate record not found for this qualified attempt."));

        byte[] pdfBytes = renderPdf(attempt, cert, settings);

        cert.setDownloadCount(cert.getDownloadCount() + 1);
        cert.setLastDownloadedAt(Instant.now());
        certificateRepository.save(cert);

        return pdfBytes;
    }

    private byte[] renderPdf(QuizAttempt attempt, Certificate cert, QuizSettings settings) {
        Student student = attempt.getStudent();
        Path templatePath = null;
        if (settings.getTemplateFilename() != null) {
            Path candidate = storageDir.resolve(settings.getTemplateFilename()).normalize();
            if (candidate.startsWith(storageDir) && Files.exists(candidate)) {
                templatePath = candidate;
            }
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            if (templatePath != null && settings.getTemplateFilename().toLowerCase().endsWith(".pdf")) {
                try (PDDocument doc = Loader.loadPDF(templatePath.toFile())) {
                    PDPage page = doc.getPage(0);
                    PDRectangle box = page.getMediaBox();
                    try (PDPageContentStream cs = new PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
                        drawOverlays(cs, box.getWidth(), box.getHeight(), student, attempt, cert, settings);
                    }
                    doc.save(baos);
                }
            } else {
                try (PDDocument doc = new PDDocument()) {
                    PDPage page;
                    if (templatePath != null) {
                        PDImageXObject bg = PDImageXObject.createFromFile(templatePath.toString(), doc);
                        // Preserve exact original proportions, mapped neatly to print-ready points (~300/150 DPI feel)
                        float imgW = bg.getWidth();
                        float imgH = bg.getHeight();
                        float maxPtWidth = 842f; // A4 landscape reference width
                        float scale = maxPtWidth / Math.max(imgW, 1f);
                        float pageW = imgW * scale;
                        float pageH = imgH * scale;
                        page = new PDPage(new PDRectangle(pageW, pageH));
                        doc.addPage(page);
                        try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                            cs.drawImage(bg, 0, 0, pageW, pageH);
                            drawOverlays(cs, pageW, pageH, student, attempt, cert, settings);
                        }
                    } else {
                        // Clean fallback certificate ONLY when the college template has not been uploaded yet
                        float pageW = PDRectangle.A4.getHeight(); // 841.89
                        float pageH = PDRectangle.A4.getWidth();  // 595.28
                        page = new PDPage(new PDRectangle(pageW, pageH));
                        doc.addPage(page);
                        try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                            drawDefaultFallbackBackground(cs, pageW, pageH, settings);
                            drawOverlays(cs, pageW, pageH, student, attempt, cert, settings);
                        }
                    }
                    doc.save(baos);
                }
            }
            return baos.toByteArray();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "PDF_GENERATION_FAILED",
                    "Failed to generate certificate PDF.");
        }
    }

    private void drawOverlays(PDPageContentStream cs, float pageW, float pageH,
                              Student student, QuizAttempt attempt, Certificate cert,
                              QuizSettings settings) throws IOException {
        Color textColor = parseHexColor(settings.getCertTextColorHex());
        PDFont boldFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
        PDFont regularFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        PDFont serifBold = new PDType1Font(Standard14Fonts.FontName.TIMES_BOLD);

        // Student Name (always shown)
        drawCentered(cs, safePdfText(student.getFullName().toUpperCase()), serifBold,
                settings.getCertNameFontSize().floatValue(),
                (float) (pageW * settings.getCertNameXPct()),
                (float) (pageH * (1.0 - settings.getCertNameYPct())),
                textColor);

        if (settings.isCertShowRegNo()) {
            drawCentered(cs, safePdfText("Register No: " + student.getRegisterNumber()), boldFont,
                    settings.getCertRegFontSize().floatValue(),
                    (float) (pageW * settings.getCertRegXPct()),
                    (float) (pageH * (1.0 - settings.getCertRegYPct())),
                    textColor);
        }

        if (settings.isCertShowDept()) {
            drawCentered(cs, safePdfText(student.getDepartment() + "  |  " + student.getYearOfStudy()), regularFont,
                    settings.getCertDeptFontSize().floatValue(),
                    (float) (pageW * settings.getCertDeptXPct()),
                    (float) (pageH * (1.0 - settings.getCertDeptYPct())),
                    textColor);
        }

        if (settings.isCertShowScore()) {
            drawCentered(cs, safePdfText("Score Achieved: " + attempt.getScore() + " / " + attempt.getTotalQuestions() + "  (Qualified)"),
                    boldFont,
                    settings.getCertScoreFontSize().floatValue(),
                    (float) (pageW * settings.getCertScoreXPct()),
                    (float) (pageH * (1.0 - settings.getCertScoreYPct())),
                    textColor);
        }

        if (settings.isCertShowEvent()) {
            drawCentered(cs, safePdfText(settings.getEventTitle()), boldFont,
                    settings.getCertEventFontSize().floatValue(),
                    (float) (pageW * settings.getCertEventXPct()),
                    (float) (pageH * (1.0 - settings.getCertEventYPct())),
                    textColor);
        }

        if (settings.isCertShowDate()) {
            drawCentered(cs, safePdfText("Date: " + settings.getEventDate()), regularFont,
                    settings.getCertDateFontSize().floatValue(),
                    (float) (pageW * settings.getCertDateXPct()),
                    (float) (pageH * (1.0 - settings.getCertDateYPct())),
                    textColor);
        }

        if (settings.isCertShowId()) {
            drawCentered(cs, safePdfText("Certificate ID: " + cert.getCertificateCode()), regularFont,
                    settings.getCertIdFontSize().floatValue(),
                    (float) (pageW * settings.getCertIdXPct()),
                    (float) (pageH * (1.0 - settings.getCertIdYPct())),
                    textColor);
        }
    }

    private void drawDefaultFallbackBackground(PDPageContentStream cs, float w, float h, QuizSettings settings) throws IOException {
        // White paper with crisp Navy & Gold border (fallback until college uploads its original template)
        cs.setNonStrokingColor(new Color(255, 255, 255));
        cs.addRect(0, 0, w, h);
        cs.fill();

        cs.setStrokingColor(new Color(11, 31, 58));
        cs.setLineWidth(14);
        cs.addRect(18, 18, w - 36, h - 36);
        cs.stroke();

        cs.setStrokingColor(new Color(201, 162, 39));
        cs.setLineWidth(2.5f);
        cs.addRect(32, 32, w - 64, h - 64);
        cs.stroke();

        PDFont serifBold = new PDType1Font(Standard14Fonts.FontName.TIMES_BOLD);
        PDFont regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        Color navy = new Color(11, 31, 58);
        Color gold = new Color(176, 134, 24);

        drawCentered(cs, safePdfText(settings.getCollegeName().toUpperCase()), serifBold, 16, w / 2, h - 92, navy);
        drawCentered(cs, "CERTIFICATE OF MERIT", serifBold, 34, w / 2, h - 148, gold);
        drawCentered(cs, safePdfText(settings.getEventTitle()), serifBold, 18, w / 2, h - 186, navy);
        drawCentered(cs, safePdfText("This is proudly presented to"), regular, 13, w / 2, h - 236, new Color(71, 85, 105));
        drawCentered(cs, "for qualifying in the Set A Online Mathematics Quiz Competition", regular, 12, w / 2, 138, new Color(71, 85, 105));
        drawCentered(cs, "Default Preview Layout — Upload Original College Template in Admin Dashboard",
                regular, 8, w / 2, 46, new Color(148, 163, 184));
    }

    private void drawCentered(PDPageContentStream cs, String text, PDFont font, float size,
                              float centerX, float baselineY, Color color) throws IOException {
        float textWidth = font.getStringWidth(text) / 1000f * size;
        float x = centerX - textWidth / 2f;
        cs.beginText();
        cs.setFont(font, size);
        cs.setNonStrokingColor(color);
        cs.newLineAtOffset(x, baselineY);
        cs.showText(text);
        cs.endText();
    }

    private String safePdfText(String input) {
        if (input == null) return "";
        // Standard 14 Type1 fonts support WinAnsiEncoding; replace exotic glyphs cleanly
        return input
                .replace('\u2013', '-')
                .replace('\u2014', '-')
                .replace('\u2018', '\'')
                .replace('\u2019', '\'')
                .replace('\u201C', '"')
                .replace('\u201D', '"')
                .replaceAll("[^\\x20-\\x7E\\xA0-\\xFF]", "");
    }

    private Color parseHexColor(String hex) {
        try {
            if (hex != null && hex.matches("^#[0-9A-Fa-f]{6}$")) {
                return Color.decode(hex);
            }
        } catch (Exception ignored) {}
        return new Color(11, 31, 58);
    }

    private String getSafeExtension(String filename, String contentType) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png")) return ".png";
        if (lower.endsWith(".jpg")) return ".jpg";
        if (lower.endsWith(".jpeg")) return ".jpeg";
        if (lower.endsWith(".pdf")) return ".pdf";
        return null;
    }
}
