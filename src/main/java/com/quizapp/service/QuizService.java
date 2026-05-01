//package com.quizapp.service;
//
//import com.quizapp.entity.Quiz;
//import com.quizapp.exception.ResourceNotFoundException;
//import com.quizapp.repository.QuizRepository;
//import com.quizapp.repository.SubjectRepository;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//@Slf4j // This provides the 'log' object
//public class QuizService {
//
//    private final QuizRepository quizRepository;
//    private final SubjectRepository subjectRepository;
//
//    public QuizService(QuizRepository quizRepository, SubjectRepository subjectRepository) {
//        this.quizRepository = quizRepository;
//        this.subjectRepository = subjectRepository;
//    }
//
//    public List<Quiz> getQuizzesByFilters(Long boardId, String classLevel, String subjectName) {
//        log.info("Attempting to fetch quizzes for Board ID: {}, Class: {}, Subject: {}", boardId, classLevel, subjectName);
//
//        // Logical flow: Find subjects that match board + class + name
//        // This is a simplified version; in a real app, you'd use a custom query
//        return quizRepository.findAll().stream()
//                .filter(q -> q.getSubject().getBoard().getId().equals(boardId))
//                .filter(q -> q.getSubject().getClassLevel().equalsIgnoreCase(classLevel))
//                .filter(q -> q.getSubject().getName().equalsIgnoreCase(subjectName))
//                .peek(q -> log.debug("Found quiz: {}", q.getTitle()))
//                .toList();
//    }
//
//    public Quiz getQuizById(Long id) {
//        log.info("Fetching quiz details for ID: {}", id);
//        return quizRepository.findById(id).orElseThrow(() -> {
//            log.error("Quiz with ID {} not found in database", id);
//            return new ResourceNotFoundException("Quiz not found");
//        });
//    }
//}

package com.quizapp.service;

import com.quizapp.entity.Quiz;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.repository.QuizRepository;
import com.quizapp.repository.SubjectRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class QuizService {

    private final QuizRepository quizRepository;
    private final SubjectRepository subjectRepository;

    public QuizService(QuizRepository quizRepository, SubjectRepository subjectRepository) {
        this.quizRepository = quizRepository;
        this.subjectRepository = subjectRepository;
    }

    // ✅ Naya Save Logic: Questions ke andar Quiz ID set karne ke liye
    @Transactional
    public Quiz saveQuiz(Quiz quiz) {
        log.info("Saving new quiz and linking questions: {}", quiz.getTitle());

        if (quiz.getQuestions() != null && !quiz.getQuestions().isEmpty()) {
            // Har question ko batana padega ki wo is Quiz ka hissa hai
            quiz.getQuestions().forEach(question -> question.setQuiz(quiz));
        }

        return quizRepository.save(quiz);
    }

    // ✅ Optimized Filter Logic: Seedha DB se data laane ke liye
    public List<Quiz> getQuizzesByFilters(Long boardId, String classLevel, String subjectName) {
        log.info("Fetching quizzes for Board: {}, Class: {}, Subject: {}", boardId, classLevel, subjectName);

        List<Quiz> quizzes = quizRepository.findQuizzesByCriteria(boardId, classLevel, subjectName);

        log.info("Found {} quizzes matching criteria", quizzes.size());
        return quizzes;
    }

    public Quiz getQuizById(Long id) {
        log.info("Fetching quiz details for ID: {}", id);
        return quizRepository.findById(id).orElseThrow(() -> {
            log.error("Quiz with ID {} not found", id);
            return new ResourceNotFoundException("Quiz not found");
        });
    }
    public List<Quiz> getAllQuizzes() {
        return quizRepository.findAll();
    }
}