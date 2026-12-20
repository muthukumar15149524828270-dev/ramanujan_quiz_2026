package com.college.ramanujanquiz.repository;

import com.college.ramanujanquiz.entity.QuizSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizSettingsRepository extends JpaRepository<QuizSettings, Integer> {
}
