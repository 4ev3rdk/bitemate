package com.bitemate.repository;

import com.bitemate.entity.NutritionGoal;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NutritionGoalRepository extends JpaRepository<NutritionGoal, Long> {
    Optional<NutritionGoal> findByUser_IdAndGoalMonth(Long userId, LocalDate goalMonth);
}
