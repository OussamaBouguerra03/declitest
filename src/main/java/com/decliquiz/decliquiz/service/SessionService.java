package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.entity.Session;

public interface SessionService {
    Session startSession(String accessCode, Long instructorId);
    Session getSessionByAccessCode(String accessCode);
}
