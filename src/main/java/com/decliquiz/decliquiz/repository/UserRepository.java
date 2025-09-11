package com.decliquiz.decliquiz.repository;


import com.decliquiz.decliquiz.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(@NotBlank(message = "Email est requis") @Email(message = "Format email invalide") String email);
    Optional<User> findByEmail(String email);

}
