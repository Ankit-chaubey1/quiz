//package com.quizapp.controller;
//
//import com.quizapp.entity.Board;
//import com.quizapp.entity.Question;
//import com.quizapp.entity.Quiz;
//import com.quizapp.entity.Subject;
//import com.quizapp.repository.BoardRepository;
//import com.quizapp.repository.QuestionRepository;
//import com.quizapp.repository.SubjectRepository;
//import com.quizapp.service.QuizService; // Service import karo
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/admin")
//@Slf4j
//public class AdminController {
//
//    private final QuizService quizService; // Repo ki jagah Service use karenge
//    private final BoardRepository boardRepository;
//    private final SubjectRepository subjectRepository;
//    private final QuestionRepository questionRepository;
//
//    // Constructor mein QuizService inject karo
//    public AdminController(QuizService quizService, BoardRepository boardRepository, SubjectRepository subjectRepository, QuestionRepository questionRepository) {
//        this.quizService = quizService;
//        this.boardRepository = boardRepository;
//        this.subjectRepository = subjectRepository;
//        this.questionRepository = questionRepository;
//    }
//
//
//    @PostMapping("/add-questions-bulk")
//    public ResponseEntity<?> addQuestionsBulk(@RequestBody List<Question> questions) {
//        log.info("Admin Action: Bulk adding {} questions", questions.size());
//        try {
//            // saveAll() ek saath saare questions DB mein insert kar dega
//            List<com.quizapp.entity.Question> savedQuestions = questionRepository.saveAll(questions);
//            return ResponseEntity.ok(savedQuestions);
//        } catch (Exception e) {
//            log.error("Bulk upload failed: {}", e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error saving bulk questions: " + e.getMessage());
//        }
//    }
//    @PostMapping("/add-board")
//    public ResponseEntity<?> addBoard(@RequestBody Board board) {
//        log.info("Admin adding new board: {}", board.getName());
//        return ResponseEntity.ok(boardRepository.save(board));
//    }
//
//    @PostMapping("/add-subject")
//    public ResponseEntity<?> addSubject(@RequestBody Subject subject) {
//        log.info("Admin adding new subject: {}", subject.getName());
//        return ResponseEntity.ok(subjectRepository.save(subject));
//    }
//
//    @PostMapping("/add-quiz")
//    public ResponseEntity<Quiz> createQuiz(@RequestBody Quiz quiz) {
//        log.info("Admin Action: Creating new quiz titled: '{}'", quiz.getTitle());
//
//        // 🚀 AB YAHAN SERVICE CALL HOGI
//        // Jo humne QuizService mein question.setQuiz(quiz) wala logic likha hai wo ab chalega
//        Quiz savedQuiz = quizService.saveQuiz(quiz);
//
//        log.info("Successfully saved Quiz with ID: {}", savedQuiz.getId());
//        return ResponseEntity.status(HttpStatus.CREATED).body(savedQuiz);
//    }
//    // AdminController.java mein ye do GET methods add karo
//
//    @GetMapping("/boards")
//    public ResponseEntity<?> getAllBoards() {
//        log.info("Fetching all boards for dropdown");
//        return ResponseEntity.ok(boardRepository.findAll());
//    }
//
//    @GetMapping("/subjects")
//    public ResponseEntity<?> getAllSubjects() {
//        log.info("Fetching all subjects");
//        return ResponseEntity.ok(subjectRepository.findAll());
//    }
//}
package com.quizapp.controller;

import com.quizapp.entity.Board;
import com.quizapp.entity.Question;
import com.quizapp.entity.Quiz;
import com.quizapp.entity.Subject;
import com.quizapp.repository.BoardRepository;
import com.quizapp.repository.QuestionRepository;
import com.quizapp.repository.SubjectRepository;
import com.quizapp.repository.UserRepository; // User Repo add karo
import com.quizapp.service.QuizService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@Slf4j
public class AdminController {

    private final QuizService quizService;
    private final BoardRepository boardRepository;
    private final SubjectRepository subjectRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository; // List users ke liye

    public AdminController(QuizService quizService,
                           BoardRepository boardRepository,
                           SubjectRepository subjectRepository,
                           QuestionRepository questionRepository,
                           UserRepository userRepository) {
        this.quizService = quizService;
        this.boardRepository = boardRepository;
        this.subjectRepository = subjectRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
    }

    // --- CREATE METHODS ---

    @PostMapping("/add-board")
    public ResponseEntity<?> addBoard(@RequestBody Board board) {
        log.info("Admin adding new board: {}", board.getName());
        return ResponseEntity.ok(boardRepository.save(board));
    }

    @PostMapping("/add-subject")
    public ResponseEntity<?> addSubject(@RequestBody Subject subject) {
        log.info("Admin adding new subject: {}", subject.getName());
        return ResponseEntity.ok(subjectRepository.save(subject));
    }

    @PostMapping("/add-quiz")
    public ResponseEntity<Quiz> createQuiz(@RequestBody Quiz quiz) {
        log.info("Admin Action: Creating new quiz titled: '{}'", quiz.getTitle());
        Quiz savedQuiz = quizService.saveQuiz(quiz);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedQuiz);
    }

    @PostMapping("/add-questions-bulk")
    public ResponseEntity<?> addQuestionsBulk(@RequestBody List<Question> questions) {
        log.info("Admin Action: Bulk adding {} questions", questions.size());
        try {
            List<Question> savedQuestions = questionRepository.saveAll(questions);
            return ResponseEntity.ok(savedQuestions);
        } catch (Exception e) {
            log.error("Bulk upload failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving bulk questions: " + e.getMessage());
        }
    }

    // --- GET METHODS (For Dashboard UI) ---


        @GetMapping("/boards")
        public ResponseEntity<List<Board>> getAllBoards() {
            log.info("Fetching boards...");
            List<Board> boards = boardRepository.findAll();
            return ResponseEntity.ok(boards);
        }

        @GetMapping("/subjects")
        public ResponseEntity<List<Subject>> getAllSubjects() {
            log.info("Fetching subjects...");
            List<Subject> subjects = subjectRepository.findAll();
            return ResponseEntity.ok(subjects);
        }

        @GetMapping("/quizzes")
        public ResponseEntity<List<Quiz>> getAllQuizzes() {
            log.info("Fetching quizzes...");
            // Agar QuizService me method nahi hai, toh direct repo use kar lo test ke liye
            return ResponseEntity.ok(quizService.getAllQuizzes());
        }

        @GetMapping("/users")
        public ResponseEntity<?> getAllUsers() {
            return ResponseEntity.ok(userRepository.findAll());
        }



}