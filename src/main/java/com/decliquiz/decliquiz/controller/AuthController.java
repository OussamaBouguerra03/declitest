package com.decliquiz.decliquiz.controller;

import com.decliquiz.decliquiz.dto.InstructorSignupRequest;
import com.decliquiz.decliquiz.dto.JwtResponse;
import com.decliquiz.decliquiz.dto.LoginRequest;
import com.decliquiz.decliquiz.dto.UserDTO;
import com.decliquiz.decliquiz.entity.RefreshToken;
import com.decliquiz.decliquiz.security.JwtUtils;
import com.decliquiz.decliquiz.security.UserPrincipal;
import com.decliquiz.decliquiz.service.RefreshTokenService;
import com.decliquiz.decliquiz.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            String accessToken = jwtUtils.generateJwtToken(authentication);

            RefreshToken refreshToken = refreshTokenService.createRefreshToken(userPrincipal.getId());

            JwtResponse jwtResponse = new JwtResponse(
                    accessToken,
                    refreshToken.getToken(),
                    userPrincipal.getId(),
                    userPrincipal.getName(),
                    userPrincipal.getEmail(),
                    userPrincipal.getRole().name()
            );

            return ResponseEntity.ok(jwtResponse);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Email ou mot de passe incorrect");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }

    @PostMapping("/signup/instructor")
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

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        String requestRefreshToken = request.get("refreshToken");

        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshToken -> {
                    if (!refreshTokenService.verifyExpiration(refreshToken)) {
                        refreshTokenService.deleteByToken(requestRefreshToken);
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token expiré. Veuillez vous reconnecter.");
                    }

                    String newToken = jwtUtils.generateTokenFromUsername(refreshToken.getUser().getEmail());

                    JwtResponse jwtResponse = new JwtResponse(
                            newToken,
                            requestRefreshToken,
                            refreshToken.getUser().getId(),
                            refreshToken.getUser().getName(),
                            refreshToken.getUser().getEmail(),
                            refreshToken.getUser().getRole().name()
                    );

                    return ResponseEntity.ok(jwtResponse);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token invalide."));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser(@RequestBody Map<String, Long> request) {
        Long userId = request.get("userId");
        if (userId == null) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "UserId is missing");
            return ResponseEntity.badRequest().body(error);
        }
        refreshTokenService.deleteByUserId(userId);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Déconnexion réussie.");
        return ResponseEntity.ok(response);
    }


}
