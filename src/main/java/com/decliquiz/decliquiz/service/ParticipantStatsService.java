package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.entity.ParticipantStats;

import java.util.List;

public interface ParticipantStatsService {
    void updateStatsAfterQuiz(String name, int quizScore,String avatar);

    ParticipantStats getStatsByName(String name);

    void updateAllRanks();

     List<ParticipantStats> getAllStatsOrderedByPoints() ;
}
