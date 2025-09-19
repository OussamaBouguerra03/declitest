package com.decliquiz.decliquiz.repository;

import com.decliquiz.decliquiz.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {
    Optional<Session> findByQuizIdAndActiveTrue(Long quizId);
}
