package com.decliquiz.decliquiz.repository;

import com.decliquiz.decliquiz.entity.Quiz;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;



@Repository

public interface QuizRepository extends JpaRepository<Quiz, Long> {

}
