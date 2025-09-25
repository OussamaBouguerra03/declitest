package com.decliquiz.decliquiz.config;

import com.decliquiz.decliquiz.entity.Sound;
import com.decliquiz.decliquiz.entity.SoundType;
import com.decliquiz.decliquiz.repository.SoundRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SoundInitializer {

    @Bean
    CommandLineRunner initSounds(SoundRepository soundRepository) {
        return args -> {
            if (soundRepository.findByType(SoundType.START).isEmpty()) {
                soundRepository.save(new Sound(null, SoundType.START, "sounds/start.wav"));
            }
            /*if (soundRepository.findByType(SoundType.WINNER).isEmpty()) {
                soundRepository.save(new Sound(null, SoundType.WINNER, "sounds/winner.wav"));
            }*/
        };
    }
}
