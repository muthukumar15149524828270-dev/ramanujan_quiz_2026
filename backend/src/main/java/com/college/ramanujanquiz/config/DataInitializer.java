package com.college.ramanujanquiz.config;

import com.college.ramanujanquiz.entity.AdminUser;
import com.college.ramanujanquiz.entity.Option;
import com.college.ramanujanquiz.entity.Question;
import com.college.ramanujanquiz.entity.QuizSettings;
import com.college.ramanujanquiz.repository.AdminUserRepository;
import com.college.ramanujanquiz.repository.QuestionRepository;
import com.college.ramanujanquiz.repository.QuizSettingsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Idempotent startup initializer:
 *  - Ensures single-row quiz_settings exists
 *  - Seeds the bootstrap admin account (BCrypt-hashed) if none exists
 *  - Seeds all 25 exact Set A questions, options A–D, and answer key if missing
 */
@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final QuestionRepository questionRepository;
    private final QuizSettingsRepository quizSettingsRepository;
    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;

    public DataInitializer(QuestionRepository questionRepository,
                           QuizSettingsRepository quizSettingsRepository,
                           AdminUserRepository adminUserRepository,
                           PasswordEncoder passwordEncoder,
                           AppProperties appProperties) {
        this.questionRepository = questionRepository;
        this.quizSettingsRepository = quizSettingsRepository;
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.appProperties = appProperties;
    }

    @Override
    @Transactional
    public void run(String... args) {
        ensureSettings();
        ensureAdminUser();
        seedSetAQuestions();
    }

    private void ensureSettings() {
        if (quizSettingsRepository.findById(1).isEmpty()) {
            QuizSettings settings = new QuizSettings();
            settings.setId(1);
            quizSettingsRepository.save(settings);
            log.info("Initialized default quiz_settings row.");
        }
    }

    private void ensureAdminUser() {
        String username = appProperties.getAdmin().getBootstrapUsername();
        String password = appProperties.getAdmin().getBootstrapPassword();
        if (adminUserRepository.findByUsernameIgnoreCase(username).isEmpty()) {
            if (password == null || password.isBlank()) {
                log.warn("No ADMIN_PASSWORD configured; skipping bootstrap admin creation.");
                return;
            }
            AdminUser admin = new AdminUser();
            admin.setUsername(username);
            admin.setPasswordHash(passwordEncoder.encode(password));
            admin.setFullName(appProperties.getAdmin().getBootstrapFullName());
            admin.setRole("ROLE_ADMIN");
            admin.setActive(true);
            adminUserRepository.save(admin);
            log.info("Seeded bootstrap admin account '{}'.", username);
        }
    }

    private record SeedQuestion(
            int number,
            String section,
            String text,
            String optA,
            String optB,
            String optC,
            String optD,
            String correctKey
    ) {}

    private void seedSetAQuestions() {
        String part1 = "Part 1: Life & Legacy of Srinivasa Ramanujan";
        String part2 = "Part 2: Mathematical Discoveries & Legacy";

        List<SeedQuestion> questions = List.of(
                new SeedQuestion(1, part1,
                        "When was Srinivasa Ramanujan born?",
                        "December 22, 1885", "December 22, 1887", "November 22, 1887", "December 25, 1889", "B"),
                new SeedQuestion(2, part1,
                        "In which town of Tamil Nadu was Ramanujan born?",
                        "Madurai", "Thanjavur", "Erode", "Salem", "C"),
                new SeedQuestion(3, part1,
                        "In which town did Ramanujan spend most of his childhood?",
                        "Kumbakonam", "Trichy", "Kanchipuram", "Coimbatore", "A"),
                new SeedQuestion(4, part1,
                        "What was the name of Srinivasa Ramanujan’s father?",
                        "K. Srinivasa Iyengar", "R. Narayana Iyengar", "S. Subramania Iyer", "V. Ramaswamy Aiyer", "A"),
                new SeedQuestion(5, part1,
                        "Which Indian Prime Minister declared December 22 as National Mathematics Day?",
                        "Atal Bihari Vajpayee", "Narendra Modi", "Dr. Manmohan Singh", "Rajiv Gandhi", "C"),
                new SeedQuestion(6, part1,
                        "Which year was celebrated as the National Mathematics Year in India to mark his 125th birth anniversary?",
                        "2010", "2012", "2014", "2015", "B"),
                new SeedQuestion(7, part1,
                        "What was the name of Ramanujan’s mother?",
                        "Janakiammal", "Komalatammal", "Meenakshi", "Savitri", "B"),
                new SeedQuestion(8, part1,
                        "What was the name of Ramanujan’s wife?",
                        "Janaki", "Lakshmi", "Parvathi", "Saraswathi", "A"),
                new SeedQuestion(9, part1,
                        "Which family goddess did Ramanujan credit for inspiring his mathematical visions?",
                        "Meenakshi Amman", "Kamakshi Amman", "Namagiri Thayar", "Mariamman", "C"),
                new SeedQuestion(10, part1,
                        "Where did Ramanujan work as an accounts clerk before moving to England?",
                        "Reserve Bank of India", "Madras Port Trust", "Indian Railways", "Madras University", "B"),
                new SeedQuestion(11, part1,
                        "Which famous British mathematician recognized Ramanujan’s talent and invited him to England?",
                        "Alan Turing", "Bertrand Russell", "G. H. Hardy", "Isaac Newton", "C"),
                new SeedQuestion(12, part1,
                        "In which year did Ramanujan travel to England?",
                        "1910", "1912", "1914", "1916", "C"),
                new SeedQuestion(13, part1,
                        "At which famous university and college in England did Ramanujan study and conduct research?",
                        "Balliol College, Oxford", "Trinity College, Cambridge", "King's College, London", "Imperial College, London", "B"),
                new SeedQuestion(14, part1,
                        "Which prestigious scientific honor was Ramanujan elected to in 1918, becoming only the second Indian to receive it?",
                        "Nobel Prize", "Fields Medal", "Fellow of the Royal Society (FRS)", "Abel Prize", "C"),
                new SeedQuestion(15, part1,
                        "At what age did Srinivasa Ramanujan pass away?",
                        "28", "30", "32", "36", "C"),
                new SeedQuestion(16, part2,
                        "Which number is famously known as the Hardy–Ramanujan number (or Taxicab number)?",
                        "1729", "1927", "1279", "1792", "A"),
                new SeedQuestion(17, part2,
                        "Why is the number 1729 considered special?",
                        "It is the largest prime number known in the 1900s",
                        "It is the smallest number expressible as the sum of two cubes in two different ways (1³ + 12³ and 9³ + 10³)",
                        "It is the sum of the first 100 prime numbers",
                        "It is the smallest number divisible by 1 through 10", "B"),
                new SeedQuestion(18, part2,
                        "Which major branch of mathematics did Ramanujan contribute to the most?",
                        "Geometry", "Probability", "Number Theory", "Topology", "C"),
                new SeedQuestion(19, part2,
                        "Whose mathematics book inspired Ramanujan as a teenager and helped him teach himself advanced math?",
                        "Euclid", "G. S. Carr", "Leonhard Euler", "Carl Friedrich Gauss", "B"),
                new SeedQuestion(20, part2,
                        "Ramanujan discovered rapidly converging infinite series to calculate the value of which famous mathematical constant?",
                        "Golden Ratio (φ)", "Euler's Number (e)", "Pi (π)", "Square root of 2 (√2)", "C"),
                new SeedQuestion(21, part2,
                        "What is the name of the famous collection of Ramanujan's manuscripts discovered decades after his death?",
                        "The Secret Diary", "The Lost Notebook", "The Cambridge Papers", "The Infinity Scrolls", "B"),
                new SeedQuestion(22, part2,
                        "Which special mathematical functions did Ramanujan introduce in the final year of his life?",
                        "Hyperbolic functions", "Mock theta functions", "Trigonometric functions", "Logarithmic functions", "B"),
                new SeedQuestion(23, part2,
                        "Ramanujan made groundbreaking discoveries in \"partitions.\" What is a partition of a number?",
                        "Dividing a number by prime factors",
                        "A way of writing a whole number as a sum of other whole numbers",
                        "Splitting a geometric shape into equal parts",
                        "Finding the square root of a number", "B"),
                new SeedQuestion(24, part2,
                        "What is the title of the popular 2015 biographical movie based on Ramanujan’s life (starring Dev Patel)?",
                        "A Beautiful Mind", "The Imitation Game", "The Man Who Knew Infinity", "The Theory of Everything", "C"),
                new SeedQuestion(25, part2,
                        "Which mathematician famously remarked that \"every positive integer was one of Ramanujan's personal friends\"?",
                        "J. E. Littlewood", "David Hilbert", "Paul Erdős", "Srinivasa Iyengar", "A")
        );

        int seededCount = 0;
        for (SeedQuestion sq : questions) {
            if (questionRepository.findByQuestionNumber(sq.number()).isPresent()) {
                continue;
            }
            Question q = new Question();
            q.setQuestionNumber(sq.number());
            q.setQuestionSet("SET_A");
            q.setSectionTitle(sq.section());
            q.setQuestionText(sq.text());
            q.setMarks(1);
            q.setActive(true);

            List<Option> opts = new ArrayList<>();
            opts.add(buildOption(q, "A", sq.optA(), 1, "A".equals(sq.correctKey())));
            opts.add(buildOption(q, "B", sq.optB(), 2, "B".equals(sq.correctKey())));
            opts.add(buildOption(q, "C", sq.optC(), 3, "C".equals(sq.correctKey())));
            opts.add(buildOption(q, "D", sq.optD(), 4, "D".equals(sq.correctKey())));
            q.setOptions(opts);
            questionRepository.save(q);
            seededCount++;
        }

        if (seededCount > 0) {
            log.info("Seeded {} Set A mathematics quiz questions.", seededCount);
        }
    }

    private Option buildOption(Question q, String key, String text, int order, boolean correct) {
        Option o = new Option();
        o.setQuestion(q);
        o.setOptionKey(key);
        o.setOptionText(text);
        o.setSortOrder(order);
        o.setCorrect(correct);
        return o;
    }
}
