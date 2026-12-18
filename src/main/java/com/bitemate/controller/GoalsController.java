package com.bitemate.controller;

import com.bitemate.entity.MealPlan;
import com.bitemate.entity.NutritionGoal;
import com.bitemate.entity.User;
import com.bitemate.service.MealPlanService;
import com.bitemate.service.NutritionGoalService;
import com.bitemate.service.UserService;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class GoalsController {

    private final NutritionGoalService nutritionGoalService;
    private final MealPlanService mealPlanService;
    private final UserService userService;

    public GoalsController(NutritionGoalService nutritionGoalService,
                           MealPlanService mealPlanService,
                           UserService userService) {
        this.nutritionGoalService = nutritionGoalService;
        this.mealPlanService = mealPlanService;
        this.userService = userService;
    }

    @GetMapping("/goals")
    public String goals(@RequestParam(required = false) String month,
                        @RequestParam(required = false) String date,
                        @RequestParam(required = false) String error,
                        @RequestParam(required = false) String saved,
                        Model model,
                        HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";

        YearMonth selectedMonth = parseMonth(month);
        LocalDate selectedDate = parseDate(date, selectedMonth);
        LocalDate monthStart = selectedMonth.atDay(1);
        NutritionGoal goal = nutritionGoalService.getGoal(userId, monthStart).orElse(null);
        List<MealPlan> dailyMeals = mealPlanService.getMealsForUserAndDate(userId, selectedDate);
        boolean hasLegacyMeals = dailyMeals.stream().anyMatch(meal -> meal.getPortionGrams() <= 0);
        List<MealPlan> monthlyMeals = mealPlanService.getMealsForUserAndDateRange(userId, monthStart, selectedMonth.atEndOfMonth());
        long plannedDays = monthlyMeals.stream().map(MealPlan::getPlannedDate).distinct().count();

        List<GoalMetric> dailyMetrics = new ArrayList<>();
        if (goal != null) {
            dailyMetrics.add(metric("Calories", dailyMeals.stream().mapToDouble(MealPlan::getCalories).sum(), goal.getDailyCalories(), "kcal", "calorie"));
            dailyMetrics.add(metric("Protein", dailyMeals.stream().mapToDouble(MealPlan::getProtein).sum(), goal.getDailyProtein(), "g", "protein"));
            dailyMetrics.add(metric("Carbs", dailyMeals.stream().mapToDouble(MealPlan::getCarbohydrates).sum(), goal.getDailyCarbohydrates(), "g", "carbs"));
            dailyMetrics.add(metric("Fat", dailyMeals.stream().mapToDouble(MealPlan::getFat).sum(), goal.getDailyFat(), "g", "fat"));
        }

        double monthlyPercent = goal == null ? 0 : Math.min(100, plannedDays * 100.0 / goal.getMonthlyPlanDays());
        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("selectedMonth", selectedMonth.toString());
        model.addAttribute("daysInMonth", selectedMonth.lengthOfMonth());
        model.addAttribute("monthLabel", selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("selectedDateLabel", selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")));
        model.addAttribute("goal", goal);
        model.addAttribute("hasGoal", goal != null);
        model.addAttribute("dailyMetrics", dailyMetrics);
        model.addAttribute("hasLegacyMeals", hasLegacyMeals);
        model.addAttribute("plannedDays", plannedDays);
        model.addAttribute("monthlyPercent", monthlyPercent);
        model.addAttribute("error", error);
        model.addAttribute("saved", saved != null);
        return "goals";
    }

    @PostMapping("/goals/save")
    public String saveGoal(@RequestParam String month,
                           @RequestParam double dailyCalories,
                           @RequestParam double dailyProtein,
                           @RequestParam double dailyCarbohydrates,
                           @RequestParam double dailyFat,
                           @RequestParam int monthlyPlanDays,
                           HttpSession session) {
        Long userId = signedInUserId(session);
        if (userId == null) return "redirect:/login";
        YearMonth selectedMonth = parseMonth(month);

        if (!validTarget(dailyCalories, 10000) || !validTarget(dailyProtein, 1000)
                || !validTarget(dailyCarbohydrates, 1500) || !validTarget(dailyFat, 1000)
                || monthlyPlanDays < 1 || monthlyPlanDays > selectedMonth.lengthOfMonth()) {
            return "redirect:/goals?month=" + selectedMonth + "&error=invalid";
        }

        User user = userService.findById(userId).orElse(null);
        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }
        nutritionGoalService.saveGoal(user, selectedMonth.atDay(1), dailyCalories, dailyProtein,
                dailyCarbohydrates, dailyFat, monthlyPlanDays);
        return "redirect:/goals?month=" + selectedMonth + "&saved=true";
    }

    private GoalMetric metric(String name, double actual, double target, String unit, String color) {
        double actualPercent = actual * 100.0 / target;
        return new GoalMetric(name, formatValue(actual, unit), formatValue(target, unit),
                Math.min(100, actualPercent), Math.round(actualPercent), color);
    }

    private String formatValue(double value, String unit) {
        String formatted = unit.equals("kcal")
                ? String.format(java.util.Locale.ROOT, "%.0f", value)
                : String.format(java.util.Locale.ROOT, "%.1f", value);
        return formatted + " " + unit;
    }

    private boolean validTarget(double value, double max) {
        return Double.isFinite(value) && value > 0 && value <= max;
    }

    private YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) return YearMonth.now();
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException ignored) {
            return YearMonth.now();
        }
    }

    private LocalDate parseDate(String date, YearMonth month) {
        if (date != null && !date.isBlank()) {
            try {
                LocalDate parsedDate = LocalDate.parse(date);
                if (YearMonth.from(parsedDate).equals(month)) return parsedDate;
            } catch (DateTimeParseException ignored) {
                // Fall back to a date within the selected month.
            }
        }
        LocalDate today = LocalDate.now();
        return YearMonth.from(today).equals(month) ? today : month.atDay(1);
    }

    private Long signedInUserId(HttpSession session) {
        Object userId = session.getAttribute("userId");
        return userId instanceof Long id ? id : null;
    }

    public static class GoalMetric {
        private final String name;
        private final String actualLabel;
        private final String targetLabel;
        private final double progressWidth;
        private final long percent;
        private final String color;

        public GoalMetric(String name, String actualLabel, String targetLabel, double progressWidth, long percent, String color) {
            this.name = name;
            this.actualLabel = actualLabel;
            this.targetLabel = targetLabel;
            this.progressWidth = progressWidth;
            this.percent = percent;
            this.color = color;
        }
        public String getName() { return name; }
        public String getActualLabel() { return actualLabel; }
        public String getTargetLabel() { return targetLabel; }
        public double getProgressWidth() { return progressWidth; }
        public long getPercent() { return percent; }
        public String getColor() { return color; }
    }
}
