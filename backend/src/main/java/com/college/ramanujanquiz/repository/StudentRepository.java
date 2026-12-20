package com.college.ramanujanquiz.repository;

import com.college.ramanujanquiz.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByRegisterNumber(String registerNumber);
    boolean existsByRegisterNumber(String registerNumber);

    @Query("SELECT DISTINCT s.department FROM Student s ORDER BY s.department")
    List<String> findDistinctDepartments();

    @Query("SELECT DISTINCT s.yearOfStudy FROM Student s ORDER BY s.yearOfStudy")
    List<String> findDistinctYears();
}
