package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.entity.Sound;
import com.decliquiz.decliquiz.entity.SoundType;
import com.decliquiz.decliquiz.repository.SoundRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class SoundServiceImpl implements SoundService {

    private final SoundRepository soundRepository;

    public Resource getSoundByType(SoundType type) throws IOException {
        Sound sound = soundRepository.findByType(type)
                .orElseThrow(() -> new RuntimeException("Sound not found for type: " + type));

        return new ClassPathResource(sound.getAudioPath()); // Example: "/sounds/start.wav"
    }
}