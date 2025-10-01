package com.decliquiz.decliquiz.repository;

import com.decliquiz.decliquiz.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnswerRepository extends JpaRepository<Answer, Long> {
    List<Answer> findBySessionId(Long sessionId);
    List<Answer> findByParticipantId(Long participantId);
    List<Answer> findByQuestionId(Long questionId);
    List<Answer> findBySession_AccessCodeAndQuestionIndex(String accessCode, Integer questionIndex);

}
