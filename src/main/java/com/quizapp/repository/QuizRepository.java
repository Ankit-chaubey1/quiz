package com.quizapp.repository;

import com.quizapp.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {

    // 🔥 JPQL Query: Ye query Board, Subject aur Quiz ko join karegi
    // aur questions ko fetch karne mein help karegi
    @Query("SELECT q FROM Quiz q JOIN q.subject s JOIN s.board b " +
            "WHERE b.id = :boardId " +
            "AND s.classLevel = :classLevel " +
            "AND s.name = :subjectName")
    List<Quiz> findQuizzesByCriteria(
            @Param("boardId") Long boardId,
            @Param("classLevel") String classLevel,
            @Param("subjectName") String subjectName
    );
}