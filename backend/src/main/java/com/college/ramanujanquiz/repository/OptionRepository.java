package com.college.ramanujanquiz.repository;

import com.college.ramanujanquiz.entity.Option;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OptionRepository extends JpaRepository<Option, Long> {
    List<Option> findByQuestionIdOrderBySortOrderAsc(Long questionId);
}
