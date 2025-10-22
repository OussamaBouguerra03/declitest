package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.entity.ParticipantStats;
import com.decliquiz.decliquiz.repository.ParticipantStatsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.List;
@Service
public class ParticipantStatsServiceImpl implements ParticipantStatsService{
    @Autowired
    private ParticipantStatsRepository statsRepository;

    @Override
    public void updateStatsAfterQuiz(String name, int quizScore,String avatar ) {
        ParticipantStats stats = statsRepository.findByName(name).orElse(null);

        if (stats == null) {
            stats = new ParticipantStats();
            stats.setName(name);
            stats.setPoints(quizScore);
            stats.setNumberQuiz(1);
            stats.setAvatar(avatar);
        } else {
            stats.setPoints(stats.getPoints() + quizScore);
            stats.setNumberQuiz(stats.getNumberQuiz() + 1);
        }

        statsRepository.save(stats);
        updateAllRanks();
    }

    @Override
    public ParticipantStats getStatsByName(String name) {
        return statsRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Aucune statistique trouvée pour " + name));
    }

    @Override
    public void updateAllRanks() {
        List<ParticipantStats> all = statsRepository.findAllByOrderByPointsDesc();
        int rank = 1;
        for (ParticipantStats s : all) {
            s.setPosition(rank++);
        }
        statsRepository.saveAll(all);
    }
    @Override
    public List<ParticipantStats> getAllStatsOrderedByPoints() {
        return statsRepository.findAllByOrderByPointsDesc();
    }
}
