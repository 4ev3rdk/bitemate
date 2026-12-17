package com.bitemate.controller;

import com.bitemate.entity.User;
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

    public MealPlanController(MealPlanService mealPlanService, UserService userService) {
        this.mealPlanService = mealPlanService;
        this.userService = userService;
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
        model.addAttribute("totalCalories", meals.stream().mapToDouble(meal -> meal.getCalories()).sum());
        model.addAttribute("totalCost", meals.stream().map(meal -> meal.getEstimatedCost()).reduce(BigDecimal.ZERO, BigDecimal::add));
        return "meal-planner";
    }

    @PostMapping("/meal-planner/add")
    public String addMeal(@RequestParam String mealType,
                          @RequestParam String mealName,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                          @RequestParam double calories,
                          @RequestParam BigDecimal estimatedCost,
                          HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";

        String trimmedName = mealName.trim();
        if (!MEAL_TYPES.contains(mealType) || trimmedName.isEmpty() || trimmedName.length() > 120 || !Double.isFinite(calories) || calories < 0 || estimatedCost.signum() < 0) {
            return "redirect:/meal-planner?date=" + date + "&error=invalid";
        }

        User owner = userService.findById(userId).orElse(null);
        if (owner == null) {
            session.invalidate();
            return "redirect:/login";
        }
        mealPlanService.addMeal(mealType, trimmedName, date, calories, estimatedCost, owner);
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
