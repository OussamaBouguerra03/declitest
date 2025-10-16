package com.decliquiz.decliquiz.repository;

import com.decliquiz.decliquiz.entity.Quiz;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Repository

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findAllByLastAccessedAtIsNotNullOrderByLastAccessedAtDesc();
    // Rechercher un quiz par code d'accès
    @Query("SELECT q FROM Quiz q JOIN q.accessCode ac WHERE ac.code = :code")
    Optional<Quiz> findByAccessCode(@Param("code") String code);

    // Récupérer les quizzes avec leur accessCode et session pour nettoyage
    @Query("SELECT q.id FROM Quiz q WHERE q.createdAt < :cutoff")
    List<Long> findOldQuizIds(@Param("cutoff") LocalDateTime cutoff);
}
