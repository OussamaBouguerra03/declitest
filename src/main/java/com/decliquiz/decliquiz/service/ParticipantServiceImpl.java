package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.repository.ParticipantRepository;
import com.decliquiz.decliquiz.service.ParticipantService;
import org.springframework.stereotype.Service;

@Service
public class ParticipantServiceImpl implements ParticipantService {

    private final ParticipantRepository participantRepository;

    public ParticipantServiceImpl(ParticipantRepository participantRepository) {
        this.participantRepository = participantRepository;
    }

}