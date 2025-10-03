package com.decliquiz.decliquiz.repository;

import com.decliquiz.decliquiz.entity.Answer;
import com.decliquiz.decliquiz.entity.Participant;
import com.decliquiz.decliquiz.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {

    // ✅ Trouver les réponses par code de session et index de question
    List<Answer> findBySession_AccessCodeAndQuestionIndex(String accessCode, Integer questionIndex);

    // ✅ Vérifier si un participant a déjà répondu à une question
    boolean existsByParticipantAndQuestion(Participant participant, Question question);

    // ✅ Alternative avec IDs
    boolean existsByParticipantIdAndQuestionId(Long participantId, Long questionId);

    // ✅ Supprimer toutes les réponses de plusieurs participants
    @Transactional
    @Modifying
    @Query("DELETE FROM Answer a WHERE a.participant IN :participants")
    void deleteAllByParticipantIn(@Param("participants") List<Participant> participants);
}