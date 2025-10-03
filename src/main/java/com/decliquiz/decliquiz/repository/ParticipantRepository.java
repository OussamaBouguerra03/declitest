package com.decliquiz.decliquiz.repository;

import com.decliquiz.decliquiz.entity.Participant;
import com.decliquiz.decliquiz.entity.Session;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, Long> {
    Optional<Participant> findByNameAndSession_AccessCode(String name, String accessCode);
    void deleteBySession_Quiz_Id(Long quizId);
    List<Participant> findBySession(Session session);
    @Transactional
    void deleteAllBySession(Session session);
    // ✅ Méthode existante


}
