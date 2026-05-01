package com.quizapp.repository;

import com.quizapp.entity.Board;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BoardRepository extends JpaRepository<Board, Long> {
    // Custom query to find a board by name (useful for the selection screen)
    Optional<Board> findByName(String name);
}
