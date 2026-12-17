package com.bitemate.repository;

import com.bitemate.entity.MealPlan;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MealPlanRepository extends JpaRepository<MealPlan, Long> {
    List<MealPlan> findAllByUser_IdAndPlannedDateOrderByMealTypeAscIdAsc(Long userId, LocalDate plannedDate);
    List<MealPlan> findAllByUser_IdAndPlannedDateBetweenOrderByPlannedDateAscMealTypeAsc(Long userId, LocalDate start, LocalDate end);
    long deleteByIdAndUser_Id(Long id, Long userId);
}
