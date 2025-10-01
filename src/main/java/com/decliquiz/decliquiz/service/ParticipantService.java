package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.dto.ParticipantDTO;
import com.decliquiz.decliquiz.entity.Participant;

public interface ParticipantService {
    Participant addParticipant(String name, Long sessionId);
    ParticipantDTO updateParticipantScore(String sessionCode, String participantName, int pointsToAdd);

}
