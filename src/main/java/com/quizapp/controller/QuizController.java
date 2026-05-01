package com.quizapp.controller;

import com.quizapp.entity.Quiz;
import com.quizapp.service.QuizService;
import com.quizapp.service.ResultService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/quizzes")
@Slf4j
@CrossOrigin(origins = "*") // Allows React/Angular to connect
public class QuizController {

    private final QuizService quizService;
    private final ResultService resultService;

    public QuizController(QuizService quizService, ResultService resultService) {
        this.quizService = quizService;
        this.resultService = resultService;
    }

    @GetMapping("/filter")
    public ResponseEntity<List<Quiz>> getFilteredQuizzes(
            @RequestParam Long boardId,
            @RequestParam String classLevel,
            @RequestParam String subjectName) {

        log.info("API Request: Fetching quizzes for Board {}, Class {}, Subject {}", boardId, classLevel, subjectName);
        List<Quiz> quizzes = quizService.getQuizzesByFilters(boardId, classLevel, subjectName);
        return ResponseEntity.ok(quizzes);
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<Map<String, Object>> submitQuiz(
            @PathVariable Long id,
            @RequestBody Map<Long, String> userAnswers) {

        log.info("API Request: Submitting attempt for Quiz ID: {}", id);
        Quiz quiz = quizService.getQuizById(id);
        Map<String, Object> result = resultService.calculateResult(quiz, userAnswers);
        return ResponseEntity.ok(result);
    }
}
