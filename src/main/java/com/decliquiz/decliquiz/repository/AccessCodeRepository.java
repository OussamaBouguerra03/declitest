package com.decliquiz.decliquiz.repository;

import com.decliquiz.decliquiz.entity.AccessCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccessCodeRepository extends JpaRepository<AccessCode, Long> {
    Optional<AccessCode> findByQuizId(Long quizId);
    Optional<AccessCode> findByCode(String code);

}