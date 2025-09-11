package com.decliquiz.decliquiz.repository;

import com.decliquiz.decliquiz.entity.Sound;
import com.decliquiz.decliquiz.entity.SoundType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SoundRepository extends JpaRepository<Sound, Long> {
  Optional<Sound> findByType(SoundType type);
 }
