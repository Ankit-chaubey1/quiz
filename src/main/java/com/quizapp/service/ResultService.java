package com.quizapp.service;

import com.quizapp.entity.Question;
import com.quizapp.entity.Quiz;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ResultService {

    public Map<String, Object> calculateResult(Quiz quiz, Map<Long, String> userAnswers) {
        log.info("Calculating results for Quiz: {} with {} submitted answers", quiz.getTitle(), userAnswers.size());

        int correctCount = 0;
        List<Map<String, Object>> review = new ArrayList<>();

        for (Question q : quiz.getQuestions()) {
            String submitted = userAnswers.get(q.getId());
            boolean isCorrect = q.getAnswer().equals(submitted);

            if (isCorrect) correctCount++;

            // Building the review object for the frontend
            Map<String, Object> questionReview = new HashMap<>();
            questionReview.put("question", q.getContent());
            questionReview.put("submittedAnswer", submitted);
            questionReview.put("correctAnswer", q.getAnswer());
            questionReview.put("isCorrect", isCorrect);
            review.add(questionReview);
        }

        log.info("Quiz finished. Score: {}/{}", correctCount, quiz.getQuestions().size());

        Map<String, Object> response = new HashMap<>();
        response.put("score", correctCount);
        response.put("total", quiz.getQuestions().size());
        response.put("review", review);

        return response;
    }
}
