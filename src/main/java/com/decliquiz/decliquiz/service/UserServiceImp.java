package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.dto.InstructorSignupRequest;
import com.decliquiz.decliquiz.dto.UserDTO;
import com.decliquiz.decliquiz.entity.Role;
import com.decliquiz.decliquiz.entity.User;
import com.decliquiz.decliquiz.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImp implements UserService{
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDTO createInstructor(InstructorSignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email déjà utilisé !");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.INSTRUCTOR);

        User savedUser = userRepository.save(user);
        return convertToDTO(savedUser);
    }

    @Override
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        return convertToDTO(user);
    }

    @Override
    public UserDTO getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        return convertToDTO(user);
    }

    @Override
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public void createAdminUser() {
        if (!userRepository.existsByEmail("admin@decliquiz.com")) {
            User admin = new User();
            admin.setName("Admin");
            admin.setEmail("admin@decliquiz.com");
            String rawPassword = "admin123";
            String encodedPassword = passwordEncoder.encode(rawPassword);
            admin.setPassword(encodedPassword);
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            System.out.println("Admin user created: email=admin@decliquiz.com, password=admin123");
            System.out.println("Raw password: " + rawPassword);
            System.out.println("Encoded password: " + encodedPassword);
            System.out.println("Password encoder class: " + passwordEncoder.getClass().getSimpleName());
        }
    }

    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        return dto;
    }
    @Override
    public UserDTO updateInstructor(Long id, InstructorSignupRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Instructeur non trouvé"));

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        user.setRole(Role.INSTRUCTOR);

        User updated = userRepository.save(user);
        return convertToDTO(updated);
    }

    @Override
    public void deleteInstructor(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Instructeur non trouvé"));
        if (user.getRole() != Role.INSTRUCTOR) {
            throw new RuntimeException("Seul un instructeur peut être supprimé via cette méthode");
        }
        userRepository.delete(user);
    }

    @Override
    public List<UserDTO> getAllInstructors() {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == Role.INSTRUCTOR)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    @Override
    public UserDTO updateProfile(String email, InstructorSignupRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        user.setName(request.getName());

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        User updated = userRepository.save(user);
        return convertToDTO(updated);
    }

    // Exemple pour récupérer l'email depuis le JWT (à adapter selon ton security)
    @Override
    public String getCurrentUserEmail() {
        // SecurityContextHolder.getContext().getAuthentication().getName()
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
