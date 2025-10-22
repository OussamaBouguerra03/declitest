package com.decliquiz.decliquiz.controller;

import com.decliquiz.decliquiz.dto.PlayerDto;
import com.decliquiz.decliquiz.entity.ParticipantStats;
import com.decliquiz.decliquiz.service.ParticipantStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/participants")
public class ParticipantStatsController {
    @Autowired
    private ParticipantStatsService statsService;

    @PostMapping("/update")
    public List<ParticipantStats> updateParticipants(@RequestBody List<PlayerDto> players) {
        // met à jour chaque joueur via le service
        for (PlayerDto player : players) {
            statsService.updateStatsAfterQuiz(player.name, player.score,player.avatar);
        }

        // retourne la liste complète triée par points (leaderboard)
        return statsService.getAllStatsOrderedByPoints();
    }
    @GetMapping("/check")
    public ResponseEntity<ParticipantStats> checkParticipant(@RequestParam String name) {
        try {
            ParticipantStats stats = statsService.getStatsByName(name);
            return ResponseEntity.ok(stats);
        } catch (RuntimeException e) {
            // Si pas trouvé, retourne 404 ou un objet vide selon ton choix
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }
}
