package com.decliquiz.decliquiz.repository;

import com.decliquiz.decliquiz.entity.ParticipantStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipantStatsRepository extends JpaRepository<ParticipantStats, Long> {
    Optional<ParticipantStats> findByName(String name);
    List<ParticipantStats> findAllByOrderByPointsDesc();
}
