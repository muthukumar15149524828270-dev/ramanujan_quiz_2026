package com.college.ramanujanquiz;

import com.college.ramanujanquiz.dto.*;
import com.college.ramanujanquiz.entity.Question;
import com.college.ramanujanquiz.repository.QuestionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class QuizPlatformIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired QuestionRepository questionRepository;

    private static final Map<Integer, String> ANSWER_KEY = Map.ofEntries(
            Map.entry(1, "B"), Map.entry(2, "C"), Map.entry(3, "A"), Map.entry(4, "A"), Map.entry(5, "C"),
            Map.entry(6, "B"), Map.entry(7, "B"), Map.entry(8, "A"), Map.entry(9, "C"), Map.entry(10, "B"),
            Map.entry(11, "C"), Map.entry(12, "C"), Map.entry(13, "B"), Map.entry(14, "C"), Map.entry(15, "C"),
            Map.entry(16, "A"), Map.entry(17, "B"), Map.entry(18, "C"), Map.entry(19, "B"), Map.entry(20, "C"),
            Map.entry(21, "B"), Map.entry(22, "B"), Map.entry(23, "B"), Map.entry(24, "C"), Map.entry(25, "A")
    );

    @Test
    void all25SetAQuestionsAreSeededWithExactAnswerKey() {
        List<Question> questions = questionRepository.findActiveWithOptionsBySet("SET_A");
        assertThat(questions).hasSize(25);
        questions.sort(Comparator.comparing(Question::getQuestionNumber));
        for (Question q : questions) {
            assertThat(q.getOptions()).hasSize(4);
            String correct = q.getOptions().stream().filter(o -> o.isCorrect()).findFirst().orElseThrow().getOptionKey();
            assertThat(correct)
                    .as("Question %d answer key mismatch", q.getQuestionNumber())
                    .isEqualTo(ANSWER_KEY.get(q.getQuestionNumber()));
        }
    }

    @Test
    void answerKeyEndpointIsBlockedWhileQuizOpen() throws Exception {
        mvc.perform(get("/api/public/answer-key"))
                .andExpect(status().isForbidden());
    }

    @Test
    void duplicateNormalizedRegisterNumberIsRejected() throws Exception {
        RegisterRequest r1 = new RegisterRequest("Arun Kumar", " 23cs 101 ", "II Year", "CSE");
        mvc.perform(post("/api/quiz/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(r1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.registerNumber").value("23CS101"));

        RegisterRequest r2 = new RegisterRequest("Arun Clone", "23cs101", "II Year", "CSE");
        mvc.perform(post("/api/quiz/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(r2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_REGISTER_NUMBER"));
    }

    @Test
    void score21QualifiesAndGeneratesPdfWhileScore20IsDeniedCertificate() throws Exception {
        // Student A: answers 21 correctly -> Qualified -> PDF generated
        QuizSessionResponse sessionA = register("Priya Raman", "23ECE201", "III Year", "ECE");
        // Verify student payload does NOT expose isCorrect/correct
        String rawQuestionsJson = objectMapper.writeValueAsString(sessionA.questions());
        assertThat(rawQuestionsJson).doesNotContain("isCorrect").doesNotContain("\"correct\"");

        for (QuestionPublicDto q : sessionA.questions()) {
            String pick = q.questionNumber() <= 21 ? ANSWER_KEY.get(q.questionNumber()) : wrongKey(ANSWER_KEY.get(q.questionNumber()));
            saveAnswer(sessionA.attemptToken(), q.id(), pick);
        }

        QuizResultResponse resA = submit(sessionA.attemptToken(), "MANUAL");
        assertThat(resA.score()).isEqualTo(21);
        assertThat(resA.qualified()).isTrue();
        assertThat(resA.correctAnswers()).isEqualTo(21);
        assertThat(resA.wrongAnswers()).isEqualTo(4);
        assertThat(resA.unansweredQuestions()).isZero();
        assertThat(resA.certificateCode()).startsWith("RMQ2026-");

        // Idempotent second submit via TAB_SWITCH keeps original MANUAL reason & score
        QuizResultResponse resA2 = submit(sessionA.attemptToken(), "TAB_SWITCH");
        assertThat(resA2.score()).isEqualTo(21);
        assertThat(resA2.submissionReason()).isEqualTo("MANUAL");
        assertThat(resA2.certificateCode()).isEqualTo(resA.certificateCode());

        // Certificate download returns valid PDF bytes
        MvcResult pdfRes = mvc.perform(get("/api/certificates/my-certificate")
                        .header("Authorization", "Bearer " + sessionA.attemptToken()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn();
        byte[] pdfBytes = pdfRes.getResponse().getContentAsByteArray();
        assertThat(new String(pdfBytes, 0, 5)).isEqualTo("%PDF-");

        // Student B: answers 20 correctly -> NOT Qualified -> Certificate strictly denied (403)
        QuizSessionResponse sessionB = register("Karthik Raj", "23MECH202", "I Year", "MECH");
        for (QuestionPublicDto q : sessionB.questions()) {
            if (q.questionNumber() <= 20) {
                saveAnswer(sessionB.attemptToken(), q.id(), ANSWER_KEY.get(q.questionNumber()));
            }
        }
        QuizResultResponse resB = submit(sessionB.attemptToken(), "TAB_SWITCH");
        assertThat(resB.score()).isEqualTo(20);
        assertThat(resB.unansweredQuestions()).isEqualTo(5);
        assertThat(resB.qualified()).isFalse();
        assertThat(resB.qualificationStatus()).isEqualTo("Not Qualified");
        assertThat(resB.submissionReason()).isEqualTo("TAB_SWITCH");
        assertThat(resB.certificateCode()).isNull();

        mvc.perform(get("/api/certificates/my-certificate")
                        .header("Authorization", "Bearer " + sessionB.attemptToken()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("NOT_ELIGIBLE"));
    }

    @Test
    void adminEndpointsRequireValidAdminJwt() throws Exception {
        mvc.perform(get("/api/admin/stats")).andExpect(status().isUnauthorized());

        AdminLoginRequest login = new AdminLoginRequest("admin", "TestAdminPassword123!");
        MvcResult loginRes = mvc.perform(post("/api/admin/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();
        AdminLoginResponse admin = objectMapper.readValue(loginRes.getResponse().getContentAsString(), AdminLoginResponse.class);

        mvc.perform(get("/api/admin/stats")
                        .header("Authorization", "Bearer " + admin.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maxMarks").value(25));

        mvc.perform(get("/api/admin/export/csv")
                        .header("Authorization", "Bearer " + admin.token()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));

        mvc.perform(get("/api/admin/export/excel")
                        .header("Authorization", "Bearer " + admin.token()))
                .andExpect(status().isOk());
    }

    private QuizSessionResponse register(String name, String reg, String year, String dept) throws Exception {
        MvcResult res = mvc.perform(post("/api/quiz/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegisterRequest(name, reg, year, dept))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readValue(res.getResponse().getContentAsString(), QuizSessionResponse.class);
    }

    private void saveAnswer(String token, Long qid, String key) throws Exception {
        mvc.perform(post("/api/quiz/answer")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveAnswerRequest(qid, key))))
                .andExpect(status().isOk());
    }

    private QuizResultResponse submit(String token, String reason) throws Exception {
        MvcResult res = mvc.perform(post("/api/quiz/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SubmitQuizRequest(reason, null))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readValue(res.getResponse().getContentAsString(), QuizResultResponse.class);
    }

    private String wrongKey(String correct) {
        return "A".equals(correct) ? "B" : "A";
    }
}
