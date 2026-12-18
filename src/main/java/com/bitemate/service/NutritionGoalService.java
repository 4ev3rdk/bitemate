package com.bitemate.service;

import com.bitemate.entity.NutritionGoal;
import com.bitemate.entity.User;
import com.bitemate.repository.NutritionGoalRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class NutritionGoalService {

    private final NutritionGoalRepository nutritionGoalRepository;

    public NutritionGoalService(NutritionGoalRepository nutritionGoalRepository) {
        this.nutritionGoalRepository = nutritionGoalRepository;
    }

    public Optional<NutritionGoal> getGoal(Long userId, LocalDate monthStart) {
        return nutritionGoalRepository.findByUser_IdAndGoalMonth(userId, monthStart);
    }

    public NutritionGoal saveGoal(User user, LocalDate monthStart, double calories,
                                  double protein, double carbohydrates, double fat, int planDays) {
        NutritionGoal goal = nutritionGoalRepository.findByUser_IdAndGoalMonth(user.getId(), monthStart)
                .orElseGet(() -> new NutritionGoal(monthStart, calories, protein, carbohydrates, fat, planDays, user));
        goal.setDailyCalories(calories);
        goal.setDailyProtein(protein);
        goal.setDailyCarbohydrates(carbohydrates);
        goal.setDailyFat(fat);
        goal.setMonthlyPlanDays(planDays);
        return nutritionGoalRepository.save(goal);
    }
}
