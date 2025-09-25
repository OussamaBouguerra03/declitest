package com.decliquiz.decliquiz.repository;

import com.decliquiz.decliquiz.entity.Quiz;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findAllByLastAccessedAtIsNotNullOrderByLastAccessedAtDesc();
     @Query("SELECT q FROM Quiz q JOIN q.accessCodes ac WHERE ac.code = :code")
    Optional<Quiz> findByAccessCode(@Param("code") String code);
}
