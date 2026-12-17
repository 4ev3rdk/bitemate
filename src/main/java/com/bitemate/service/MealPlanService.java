package com.bitemate.service;

import com.bitemate.entity.MealPlan;
import com.bitemate.entity.User;
import com.bitemate.repository.MealPlanRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MealPlanService {

    private final MealPlanRepository mealPlanRepository;

    public MealPlanService(MealPlanRepository mealPlanRepository) {
        this.mealPlanRepository = mealPlanRepository;
    }

    public List<MealPlan> getMealsForUserAndDate(Long userId, LocalDate date) {
        return mealPlanRepository.findAllByUser_IdAndPlannedDateOrderByMealTypeAscIdAsc(userId, date);
    }

    public List<MealPlan> getMealsForUserAndDateRange(Long userId, LocalDate start, LocalDate end) {
        return mealPlanRepository.findAllByUser_IdAndPlannedDateBetweenOrderByPlannedDateAscMealTypeAsc(userId, start, end);
    }

    public MealPlan addMeal(String mealType, String mealName, LocalDate date, double calories, BigDecimal estimatedCost, User user) {
        MealPlan mealPlan = new MealPlan(mealType, mealName.trim(), date, calories, estimatedCost, user);
        return mealPlanRepository.save(mealPlan);
    }

    public void deleteMeal(Long id, Long userId) {
        mealPlanRepository.deleteByIdAndUser_Id(id, userId);
    }
}
