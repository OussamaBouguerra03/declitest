package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.dto.ParticipantDTO;
import com.decliquiz.decliquiz.entity.Participant;
import com.decliquiz.decliquiz.entity.Session;
import com.decliquiz.decliquiz.repository.ParticipantRepository;
import com.decliquiz.decliquiz.repository.SessionRepository;
import org.springframework.stereotype.Service;

@Service
public class ParticipantServiceImpl implements ParticipantService {

    private final ParticipantRepository participantRepository;
    private final SessionRepository sessionRepository;

    public ParticipantServiceImpl(ParticipantRepository participantRepository,
                                  SessionRepository sessionRepository) {
        this.participantRepository = participantRepository;
        this.sessionRepository = sessionRepository;
    }
@Override
    public Participant addParticipant(String name, Long sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        Participant participant = new Participant();
        participant.setName(name);
        participant.setScore(0);
        participant.setSession(session);

        return participantRepository.save(participant);
    }
    @Override
    public ParticipantDTO updateParticipantScore(String sessionCode, String participantName, int pointsToAdd) {
        Participant participant = participantRepository
                .findByNameAndSession_AccessCode(participantName, sessionCode)
                .orElseThrow(() -> new RuntimeException("Participant introuvable"));

        participant.setScore(participant.getScore() + pointsToAdd);
        participantRepository.save(participant);

        return new ParticipantDTO(participant);
    }

}
