package com.bitemate.service;

import com.bitemate.entity.MealPlan;
import com.bitemate.entity.FoodItem;
import com.bitemate.entity.User;
import com.bitemate.repository.MealPlanRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public MealPlan addFoodServing(String mealType, LocalDate date, double portionGrams,
                                   BigDecimal estimatedCost, FoodItem food, User user) {
        double scale = portionGrams / 100.0;
        MealPlan mealPlan = new MealPlan(
                mealType,
                food.getName(),
                date,
                food.getCalories() * scale,
                food.getProtein() * scale,
                food.getCarbohydrates() * scale,
                food.getFat() * scale,
                portionGrams,
                estimatedCost,
                user,
                food);
        return mealPlanRepository.save(mealPlan);
    }

    @Transactional
    public void deleteMeal(Long id, Long userId) {
        mealPlanRepository.deleteByIdAndUser_Id(id, userId);
    }

    @Transactional
    public void detachFoodItemFromPlans(Long foodItemId, Long userId) {
        mealPlanRepository.detachFoodItemFromPlans(foodItemId, userId);
    }
}
