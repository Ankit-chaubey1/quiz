package com.quizapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.quizapp.entity.Subject;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    // Find all subjects for a specific board (e.g., all CBSE subjects)
    List<Subject> findByBoardId(Long boardId);

    // Find subjects by class level (e.g., "Class 10")
    List<Subject> findByClassLevel(String classLevel);
}
