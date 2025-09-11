package com.decliquiz.decliquiz.controller;

import com.decliquiz.decliquiz.dto.InstructorSignupRequest;
import com.decliquiz.decliquiz.dto.UserDTO;
import com.decliquiz.decliquiz.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<UserDTO> getCurrentUser() {
        // Récupérer l'utilisateur connecté à partir du contexte de sécurité
        // Cette méthode nécessiterait d'ajouter une méthode dans UserService
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")

    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        try {
            UserDTO user = userService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<UserDTO>> getAllInstructors() {
        List<UserDTO> instructors = userService.getAllInstructors();
        return ResponseEntity.ok(instructors);
    }
    // Créer un instructor
    @PostMapping("/create")
    public ResponseEntity<?> registerInstructor(@Valid @RequestBody InstructorSignupRequest signUpRequest) {
        try {
            if (userService.existsByEmail(signUpRequest.getEmail())) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Email déjà utilisé!");
                return ResponseEntity.badRequest().body(error);
            }

            UserDTO user = userService.createInstructor(signUpRequest);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Instructeur créé avec succès!");
            response.put("user", user);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Erreur lors de la création de l'instructeur: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // Modifier un instructor
    @PutMapping("/{id}")
    public ResponseEntity<?> updateInstructor(@PathVariable Long id, @Valid @RequestBody InstructorSignupRequest updateRequest) {
        try {
            UserDTO updated = userService.updateInstructor(id, updateRequest);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Erreur lors de la mise à jour: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    // Supprimer un instructor
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteInstructor(@PathVariable Long id) {
        try {
            userService.deleteInstructor(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Instructeur supprimé avec succès!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Erreur lors de la suppression: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@Valid @RequestBody InstructorSignupRequest updateRequest) {
        try {
            String currentEmail = userService.getCurrentUserEmail();
            UserDTO updatedUser = userService.updateProfile(currentEmail, updateRequest);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Erreur lors de la mise à jour du profil: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
}