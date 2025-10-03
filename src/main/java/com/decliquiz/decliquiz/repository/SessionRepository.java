package com.decliquiz.decliquiz.repository;

import com.decliquiz.decliquiz.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {

    Optional<Session> findByQuizIdAndActiveTrue(Long quizId);

    @Query("SELECT s FROM Session s LEFT JOIN FETCH s.participants WHERE s.accessCode = :code")
    Session findByAccessCodeWithParticipants(@Param("code") String code);

    void deleteByQuizId(Long quizId);

    @Query("SELECT s FROM Session s " +
            "JOIN s.quiz q " +
            "JOIN q.accessCodes ac " +
            "WHERE ac.code = :code")
    Optional<Session> findByAccessCode(@Param("code") String code);

    // ❌ SUPPRIMER TOUTES CES LIGNES - elles ne vont pas ici
    // List<Answer> findBySession_AccessCodeAndQuestionIndex(String accessCode, Integer questionIndex);
    // boolean existsByParticipantsIdAndQuestionId(Long participantId, Long questionId);
    // void deleteAllByParticipantsIn(List<Participant> participants);
}