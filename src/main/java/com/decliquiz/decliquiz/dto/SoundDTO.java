package com.decliquiz.decliquiz.dto;

import com.decliquiz.decliquiz.entity.SoundType;
import lombok.Data;

@Data
public class SoundDTO {
    private Long id;
    private SoundType type;
    private String audioPath;
}
