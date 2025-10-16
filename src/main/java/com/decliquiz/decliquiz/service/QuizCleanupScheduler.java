package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.entity.Quiz;
import com.decliquiz.decliquiz.repository.QuizRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class QuizCleanupScheduler {

    @Autowired
    private QuizRepository quizRepository;

    @Scheduled(fixedRate = 43_200_000) // 12h en millisecondes
    @Transactional
    public void deleteOldQuizzes() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(24);

        List<Long> oldQuizIds = quizRepository.findOldQuizIds(cutoff);

        for (Long id : oldQuizIds) {
            quizRepository.deleteById(id);
            System.out.println("🧹 Quiz " + id + " supprimé");
        }
    }
}
