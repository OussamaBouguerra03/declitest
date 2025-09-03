package com.decliquiz.decliquiz.repository;

import com.decliquiz.decliquiz.entity.Quiz;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    @EntityGraph(attributePaths = "questions")
    Optional<Quiz> findWithQuestionsById(Long id);
}
