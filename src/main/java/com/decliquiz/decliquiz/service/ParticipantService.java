package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.entity.Participant;

public interface ParticipantService {
    Participant addParticipant(String name, Long sessionId);
}
