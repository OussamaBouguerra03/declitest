package com.decliquiz.decliquiz.repository;

import com.decliquiz.decliquiz.entity.Answer;
import com.decliquiz.decliquiz.entity.Participant;
import com.decliquiz.decliquiz.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {
    List<Answer> findBySessionId(Long sessionId);
    List<Answer> findByParticipantId(Long participantId);
    List<Answer> findByQuestionId(Long questionId);
    List<Answer> findBySession_AccessCodeAndQuestionIndex(String accessCode, Integer questionIndex);
    @Modifying
    @Query("DELETE FROM Answer a WHERE a.question.quiz.id = :quizId")
    void deleteByQuizId(@Param("quizId") Long quizId);
    void deleteBySession(Session session);
    void deleteAllByParticipant(Participant participant);


}
