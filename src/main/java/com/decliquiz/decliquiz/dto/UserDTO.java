package com.decliquiz.decliquiz.dto;

import com.decliquiz.decliquiz.entity.Role;
import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private String email;
    private String name;
    private String password;
    private Role role;

}
