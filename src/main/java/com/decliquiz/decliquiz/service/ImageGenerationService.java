package com.decliquiz.decliquiz.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.Base64;
import java.util.List;
import java.util.Map;
@Service
public class ImageGenerationService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String SD_API_URL = "http://127.0.0.1:7860/sdapi/v1/txt2img";

    public String generateImage(String prompt) {
        // Corps de la requête (JSON)
        Map<String, Object> request = Map.of(
                "prompt", prompt,
                "steps", 20,
                "width", 512,
                "height", 512
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

        // Appel API
        ResponseEntity<Map> response = restTemplate.exchange(
                SD_API_URL,
                HttpMethod.POST,
                entity,
                Map.class
        );

        // Récupérer l’image en base64
        List<String> images = (List<String>) response.getBody().get("images");
        String base64Image = images.get(0);

        // Retourner l’image encodée en Data URL pour l’affichage direct
        return "data:image/png;base64," + base64Image;
    }
}