package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.entity.SoundType;
import org.springframework.core.io.Resource;

import java.io.IOException;

public interface SoundService {
    Resource getSoundByType(SoundType type) throws IOException;
}
