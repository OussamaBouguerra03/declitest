package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.dto.InstructorSignupRequest;
import com.decliquiz.decliquiz.dto.UserDTO;

import java.util.List;

public interface UserService {
    UserDTO createInstructor(InstructorSignupRequest request);
    UserDTO getUserById(Long id);
    UserDTO getUserByEmail(String email);
    List<UserDTO> getAllUsers();
    boolean existsByEmail(String email);
    void createAdminUser();
}
