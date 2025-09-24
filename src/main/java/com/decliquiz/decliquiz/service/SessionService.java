package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.entity.Participant;
import com.decliquiz.decliquiz.entity.Session;

public interface SessionService {
    Session startSession(String accessCode, Long instructorId);
    Session getSessionByAccessCode(String accessCode);
    Session saveSession(Session session);
    Participant addParticipantToSession(String accessCode, String name, String avatar);
}
