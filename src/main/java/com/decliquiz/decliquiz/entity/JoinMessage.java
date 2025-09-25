package com.decliquiz.decliquiz.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JoinMessage {
    private String accessCode;
    private String name;
    private String avatar;
}
