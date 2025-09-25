package com.decliquiz.decliquiz.config;

import com.decliquiz.decliquiz.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Override
    public void run(String... args) throws Exception {
        // Créer l'utilisateur admin au démarrage de l'application
        userService.createAdminUser();
    }
}