-- =============================================================================
-- RAMANUJAN BIRTHDAY MATHEMATICS QUIZ 2026 - SET A
-- EXACT 25 QUESTIONS SEED SCRIPT (IDEMPOTENT)
-- Do NOT alter question wording, options, order, or answer key.
-- =============================================================================

BEGIN;

DO $$
DECLARE
    v_qid BIGINT;
BEGIN
    -- Helper pattern: insert/skip question, then insert options A-D

    -- Q1 (Answer: B)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (1, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'When was Srinivasa Ramanujan born?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET
        question_text = EXCLUDED.question_text,
        section_title = EXCLUDED.section_title,
        active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'December 22, 1885', 1, FALSE),
        (v_qid, 'B', 'December 22, 1887', 2, TRUE),
        (v_qid, 'C', 'November 22, 1887', 3, FALSE),
        (v_qid, 'D', 'December 25, 1889', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q2 (Answer: C)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (2, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'In which town of Tamil Nadu was Ramanujan born?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Madurai', 1, FALSE),
        (v_qid, 'B', 'Thanjavur', 2, FALSE),
        (v_qid, 'C', 'Erode', 3, TRUE),
        (v_qid, 'D', 'Salem', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q3 (Answer: A)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (3, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'In which town did Ramanujan spend most of his childhood?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Kumbakonam', 1, TRUE),
        (v_qid, 'B', 'Trichy', 2, FALSE),
        (v_qid, 'C', 'Kanchipuram', 3, FALSE),
        (v_qid, 'D', 'Coimbatore', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q4 (Answer: A)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (4, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'What was the name of Srinivasa Ramanujan’s father?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'K. Srinivasa Iyengar', 1, TRUE),
        (v_qid, 'B', 'R. Narayana Iyengar', 2, FALSE),
        (v_qid, 'C', 'S. Subramania Iyer', 3, FALSE),
        (v_qid, 'D', 'V. Ramaswamy Aiyer', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q5 (Answer: C)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (5, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'Which Indian Prime Minister declared December 22 as National Mathematics Day?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Atal Bihari Vajpayee', 1, FALSE),
        (v_qid, 'B', 'Narendra Modi', 2, FALSE),
        (v_qid, 'C', 'Dr. Manmohan Singh', 3, TRUE),
        (v_qid, 'D', 'Rajiv Gandhi', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q6 (Answer: B)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (6, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'Which year was celebrated as the National Mathematics Year in India to mark his 125th birth anniversary?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', '2010', 1, FALSE),
        (v_qid, 'B', '2012', 2, TRUE),
        (v_qid, 'C', '2014', 3, FALSE),
        (v_qid, 'D', '2015', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q7 (Answer: B)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (7, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'What was the name of Ramanujan’s mother?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Janakiammal', 1, FALSE),
        (v_qid, 'B', 'Komalatammal', 2, TRUE),
        (v_qid, 'C', 'Meenakshi', 3, FALSE),
        (v_qid, 'D', 'Savitri', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q8 (Answer: A)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (8, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'What was the name of Ramanujan’s wife?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Janaki', 1, TRUE),
        (v_qid, 'B', 'Lakshmi', 2, FALSE),
        (v_qid, 'C', 'Parvathi', 3, FALSE),
        (v_qid, 'D', 'Saraswathi', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q9 (Answer: C)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (9, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'Which family goddess did Ramanujan credit for inspiring his mathematical visions?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Meenakshi Amman', 1, FALSE),
        (v_qid, 'B', 'Kamakshi Amman', 2, FALSE),
        (v_qid, 'C', 'Namagiri Thayar', 3, TRUE),
        (v_qid, 'D', 'Mariamman', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q10 (Answer: B)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (10, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'Where did Ramanujan work as an accounts clerk before moving to England?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Reserve Bank of India', 1, FALSE),
        (v_qid, 'B', 'Madras Port Trust', 2, TRUE),
        (v_qid, 'C', 'Indian Railways', 3, FALSE),
        (v_qid, 'D', 'Madras University', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q11 (Answer: C)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (11, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'Which famous British mathematician recognized Ramanujan’s talent and invited him to England?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Alan Turing', 1, FALSE),
        (v_qid, 'B', 'Bertrand Russell', 2, FALSE),
        (v_qid, 'C', 'G. H. Hardy', 3, TRUE),
        (v_qid, 'D', 'Isaac Newton', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q12 (Answer: C)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (12, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'In which year did Ramanujan travel to England?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', '1910', 1, FALSE),
        (v_qid, 'B', '1912', 2, FALSE),
        (v_qid, 'C', '1914', 3, TRUE),
        (v_qid, 'D', '1916', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q13 (Answer: B)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (13, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'At which famous university and college in England did Ramanujan study and conduct research?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Balliol College, Oxford', 1, FALSE),
        (v_qid, 'B', 'Trinity College, Cambridge', 2, TRUE),
        (v_qid, 'C', 'King''s College, London', 3, FALSE),
        (v_qid, 'D', 'Imperial College, London', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q14 (Answer: C)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (14, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'Which prestigious scientific honor was Ramanujan elected to in 1918, becoming only the second Indian to receive it?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Nobel Prize', 1, FALSE),
        (v_qid, 'B', 'Fields Medal', 2, FALSE),
        (v_qid, 'C', 'Fellow of the Royal Society (FRS)', 3, TRUE),
        (v_qid, 'D', 'Abel Prize', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q15 (Answer: C)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (15, 'SET_A', 'Part 1: Life & Legacy of Srinivasa Ramanujan',
            'At what age did Srinivasa Ramanujan pass away?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', '28', 1, FALSE),
        (v_qid, 'B', '30', 2, FALSE),
        (v_qid, 'C', '32', 3, TRUE),
        (v_qid, 'D', '36', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q16 (Answer: A)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (16, 'SET_A', 'Part 2: Mathematical Discoveries & Legacy',
            'Which number is famously known as the Hardy–Ramanujan number (or Taxicab number)?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, section_title = EXCLUDED.section_title, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', '1729', 1, TRUE),
        (v_qid, 'B', '1927', 2, FALSE),
        (v_qid, 'C', '1279', 3, FALSE),
        (v_qid, 'D', '1792', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q17 (Answer: B)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (17, 'SET_A', 'Part 2: Mathematical Discoveries & Legacy',
            'Why is the number 1729 considered special?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, section_title = EXCLUDED.section_title, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'It is the largest prime number known in the 1900s', 1, FALSE),
        (v_qid, 'B', 'It is the smallest number expressible as the sum of two cubes in two different ways (1³ + 12³ and 9³ + 10³)', 2, TRUE),
        (v_qid, 'C', 'It is the sum of the first 100 prime numbers', 3, FALSE),
        (v_qid, 'D', 'It is the smallest number divisible by 1 through 10', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q18 (Answer: C)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (18, 'SET_A', 'Part 2: Mathematical Discoveries & Legacy',
            'Which major branch of mathematics did Ramanujan contribute to the most?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, section_title = EXCLUDED.section_title, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Geometry', 1, FALSE),
        (v_qid, 'B', 'Probability', 2, FALSE),
        (v_qid, 'C', 'Number Theory', 3, TRUE),
        (v_qid, 'D', 'Topology', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q19 (Answer: B)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (19, 'SET_A', 'Part 2: Mathematical Discoveries & Legacy',
            'Whose mathematics book inspired Ramanujan as a teenager and helped him teach himself advanced math?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, section_title = EXCLUDED.section_title, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Euclid', 1, FALSE),
        (v_qid, 'B', 'G. S. Carr', 2, TRUE),
        (v_qid, 'C', 'Leonhard Euler', 3, FALSE),
        (v_qid, 'D', 'Carl Friedrich Gauss', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q20 (Answer: C)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (20, 'SET_A', 'Part 2: Mathematical Discoveries & Legacy',
            'Ramanujan discovered rapidly converging infinite series to calculate the value of which famous mathematical constant?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, section_title = EXCLUDED.section_title, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Golden Ratio (φ)', 1, FALSE),
        (v_qid, 'B', 'Euler''s Number (e)', 2, FALSE),
        (v_qid, 'C', 'Pi (π)', 3, TRUE),
        (v_qid, 'D', 'Square root of 2 (√2)', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q21 (Answer: B)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (21, 'SET_A', 'Part 2: Mathematical Discoveries & Legacy',
            'What is the name of the famous collection of Ramanujan''s manuscripts discovered decades after his death?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, section_title = EXCLUDED.section_title, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'The Secret Diary', 1, FALSE),
        (v_qid, 'B', 'The Lost Notebook', 2, TRUE),
        (v_qid, 'C', 'The Cambridge Papers', 3, FALSE),
        (v_qid, 'D', 'The Infinity Scrolls', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q22 (Answer: B)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (22, 'SET_A', 'Part 2: Mathematical Discoveries & Legacy',
            'Which special mathematical functions did Ramanujan introduce in the final year of his life?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, section_title = EXCLUDED.section_title, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Hyperbolic functions', 1, FALSE),
        (v_qid, 'B', 'Mock theta functions', 2, TRUE),
        (v_qid, 'C', 'Trigonometric functions', 3, FALSE),
        (v_qid, 'D', 'Logarithmic functions', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q23 (Answer: B)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (23, 'SET_A', 'Part 2: Mathematical Discoveries & Legacy',
            'Ramanujan made groundbreaking discoveries in "partitions." What is a partition of a number?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, section_title = EXCLUDED.section_title, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'Dividing a number by prime factors', 1, FALSE),
        (v_qid, 'B', 'A way of writing a whole number as a sum of other whole numbers', 2, TRUE),
        (v_qid, 'C', 'Splitting a geometric shape into equal parts', 3, FALSE),
        (v_qid, 'D', 'Finding the square root of a number', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q24 (Answer: C)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (24, 'SET_A', 'Part 2: Mathematical Discoveries & Legacy',
            'What is the title of the popular 2015 biographical movie based on Ramanujan’s life (starring Dev Patel)?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, section_title = EXCLUDED.section_title, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'A Beautiful Mind', 1, FALSE),
        (v_qid, 'B', 'The Imitation Game', 2, FALSE),
        (v_qid, 'C', 'The Man Who Knew Infinity', 3, TRUE),
        (v_qid, 'D', 'The Theory of Everything', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;

    -- Q25 (Answer: A)
    INSERT INTO questions (question_number, question_set, section_title, question_text, marks, active)
    VALUES (25, 'SET_A', 'Part 2: Mathematical Discoveries & Legacy',
            'Which mathematician famously remarked that "every positive integer was one of Ramanujan''s personal friends"?', 1, TRUE)
    ON CONFLICT (question_number) DO UPDATE SET question_text = EXCLUDED.question_text, section_title = EXCLUDED.section_title, active = TRUE
    RETURNING id INTO v_qid;
    INSERT INTO options (question_id, option_key, option_text, sort_order, is_correct) VALUES
        (v_qid, 'A', 'J. E. Littlewood', 1, TRUE),
        (v_qid, 'B', 'David Hilbert', 2, FALSE),
        (v_qid, 'C', 'Paul Erdős', 3, FALSE),
        (v_qid, 'D', 'Srinivasa Iyengar', 4, FALSE)
    ON CONFLICT (question_id, option_key) DO NOTHING;
END $$;

COMMIT;
