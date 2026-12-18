package com.bitemate.controller;

import com.bitemate.entity.User;
import com.bitemate.entity.FoodItem;
import com.bitemate.service.FoodItemService;
import com.bitemate.service.MealPlanService;
import com.bitemate.service.UserService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MealPlanController {

    private static final Set<String> MEAL_TYPES = Set.of("Breakfast", "Lunch", "Dinner", "Snack");

    private final MealPlanService mealPlanService;
    private final UserService userService;
    private final FoodItemService foodItemService;

    public MealPlanController(MealPlanService mealPlanService, UserService userService, FoodItemService foodItemService) {
        this.mealPlanService = mealPlanService;
        this.userService = userService;
        this.foodItemService = foodItemService;
    }

    @GetMapping("/meal-planner")
    public String mealPlanner(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                              Model model, HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";

        LocalDate selectedDate = date == null ? LocalDate.now() : date;
        var meals = mealPlanService.getMealsForUserAndDate(userId, selectedDate);
        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("selectedDateLabel", selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")));
        model.addAttribute("meals", meals);
        model.addAttribute("foods", foodItemService.getFoodsForUser(userId));
        model.addAttribute("totalCalories", meals.stream().mapToDouble(meal -> meal.getCalories()).sum());
        model.addAttribute("totalProtein", meals.stream().mapToDouble(meal -> meal.getProtein()).sum());
        model.addAttribute("totalCarbohydrates", meals.stream().mapToDouble(meal -> meal.getCarbohydrates()).sum());
        model.addAttribute("totalFat", meals.stream().mapToDouble(meal -> meal.getFat()).sum());
        model.addAttribute("totalCost", meals.stream().map(meal -> meal.getEstimatedCost()).reduce(BigDecimal.ZERO, BigDecimal::add));
        return "meal-planner";
    }

    @PostMapping("/meal-planner/add")
    public String addMeal(@RequestParam String mealType,
                          @RequestParam Long foodItemId,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                          @RequestParam double portionGrams,
                          @RequestParam BigDecimal estimatedCost,
                          HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";

        if (!MEAL_TYPES.contains(mealType) || !Double.isFinite(portionGrams) || portionGrams <= 0 || portionGrams > 3000 || estimatedCost.signum() < 0) {
            return "redirect:/meal-planner?date=" + date + "&error=invalid";
        }

        FoodItem food = foodItemService.getFoodForUser(foodItemId, userId).orElse(null);
        if (food == null) return "redirect:/meal-planner?date=" + date + "&error=food";

        User owner = userService.findById(userId).orElse(null);
        if (owner == null) {
            session.invalidate();
            return "redirect:/login";
        }
        mealPlanService.addFoodServing(mealType, date, portionGrams, estimatedCost, food, owner);
        return "redirect:/meal-planner?date=" + date;
    }

    @PostMapping("/meal-planner/delete/{id}")
    public String deleteMeal(@PathVariable Long id,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                             HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";
        mealPlanService.deleteMeal(id, userId);
        return "redirect:/meal-planner?date=" + date;
    }

    private Long signedInUserId(HttpSession session) {
        Object userId = session.getAttribute("userId");
        return userId instanceof Long id ? id : null;
    }
}
