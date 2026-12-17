package com.bitemate.controller;

import com.bitemate.entity.Expense;
import com.bitemate.entity.GroceryItem;
import com.bitemate.entity.MealPlan;
import com.bitemate.entity.MonthlyBudget;
import com.bitemate.service.ExpenseService;
import com.bitemate.service.GroceryItemService;
import com.bitemate.service.MealPlanService;
import com.bitemate.service.MonthlyBudgetService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ReportsController {

    private static final List<String> CATEGORIES = List.of("Groceries", "Mess", "Eating Out", "Snacks", "Other");

    private final ExpenseService expenseService;
    private final MonthlyBudgetService monthlyBudgetService;
    private final MealPlanService mealPlanService;
    private final GroceryItemService groceryItemService;

    public ReportsController(ExpenseService expenseService,
                             MonthlyBudgetService monthlyBudgetService,
                             MealPlanService mealPlanService,
                             GroceryItemService groceryItemService) {
        this.expenseService = expenseService;
        this.monthlyBudgetService = monthlyBudgetService;
        this.mealPlanService = mealPlanService;
        this.groceryItemService = groceryItemService;
    }

    @GetMapping("/reports")
    public String reports(@RequestParam(required = false) String month, Model model, HttpSession session) {
        Object sessionUserId = session.getAttribute("userId");
        if (!(sessionUserId instanceof Long userId)) return "redirect:/login";

        YearMonth selectedMonth = parseMonth(month);
        LocalDate start = selectedMonth.atDay(1);
        LocalDate end = selectedMonth.atEndOfMonth();
        List<Expense> expenses = expenseService.getExpenses(userId, start, end);
        List<MealPlan> meals = mealPlanService.getMealsForUserAndDateRange(userId, start, end);
        BigDecimal totalSpent = expenses.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal estimatedMealCost = meals.stream().map(MealPlan::getEstimatedCost).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal budgetAmount = monthlyBudgetService.getBudget(userId, start).map(MonthlyBudget::getAmount).orElse(BigDecimal.ZERO);
        BigDecimal remaining = budgetAmount.subtract(totalSpent);
        double plannedCalories = meals.stream().mapToDouble(MealPlan::getCalories).sum();

        Map<String, BigDecimal> spendByCategory = new LinkedHashMap<>();
        CATEGORIES.forEach(category -> spendByCategory.put(category, BigDecimal.ZERO));
        expenses.forEach(expense -> spendByCategory.merge(expense.getCategory(), expense.getAmount(), BigDecimal::add));
        List<CategoryReport> categoryReports = new ArrayList<>();
        int colorIndex = 0;
        for (Map.Entry<String, BigDecimal> entry : spendByCategory.entrySet()) {
            if (entry.getValue().signum() > 0) {
                double percent = totalSpent.signum() == 0 ? 0 : entry.getValue().multiply(BigDecimal.valueOf(100)).divide(totalSpent, 1, RoundingMode.HALF_UP).doubleValue();
                categoryReports.add(new CategoryReport(entry.getKey(), entry.getValue(), percent, colorIndex));
            }
            colorIndex++;
        }

        Map<LocalDate, BigDecimal> spendByDate = new LinkedHashMap<>();
        for (int day = 1; day <= selectedMonth.lengthOfMonth(); day++) {
            spendByDate.put(selectedMonth.atDay(day), BigDecimal.ZERO);
        }
        expenses.forEach(expense -> spendByDate.merge(expense.getSpentOn(), expense.getAmount(), BigDecimal::add));
        BigDecimal maxDailySpend = spendByDate.values().stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        List<DailyReport> dailyReports = new ArrayList<>();
        spendByDate.forEach((date, amount) -> {
            double height = maxDailySpend.signum() == 0 ? 0 : amount.multiply(BigDecimal.valueOf(100)).divide(maxDailySpend, 1, RoundingMode.HALF_UP).doubleValue();
            dailyReports.add(new DailyReport(date.getDayOfMonth(), amount, height));
        });

        LocalDate today = LocalDate.now();
        long expiringCount = groceryItemService.getItemsForUser(userId).stream()
                .filter(item -> !item.getExpiryDate().isAfter(today.plusDays(3)))
                .count();

        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("selectedMonth", selectedMonth.toString());
        model.addAttribute("monthLabel", selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        model.addAttribute("totalSpent", totalSpent);
        model.addAttribute("budget", budgetAmount);
        model.addAttribute("budgetSet", monthlyBudgetService.getBudget(userId, start).isPresent());
        model.addAttribute("remaining", remaining);
        model.addAttribute("expenseCount", expenses.size());
        model.addAttribute("categoryReports", categoryReports);
        model.addAttribute("dailyReports", dailyReports);
        model.addAttribute("mealCount", meals.size());
        model.addAttribute("plannedCalories", plannedCalories);
        model.addAttribute("estimatedMealCost", estimatedMealCost);
        model.addAttribute("expiringCount", expiringCount);
        return "reports";
    }

    private YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) return YearMonth.now();
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException ignored) {
            return YearMonth.now();
        }
    }

    public static class CategoryReport {
        private final String name;
        private final BigDecimal amount;
        private final double percent;
        private final int colorIndex;

        public CategoryReport(String name, BigDecimal amount, double percent, int colorIndex) {
            this.name = name;
            this.amount = amount;
            this.percent = percent;
            this.colorIndex = colorIndex;
        }
        public String getName() { return name; }
        public BigDecimal getAmount() { return amount; }
        public double getPercent() { return percent; }
        public int getColorIndex() { return colorIndex; }
    }

    public static class DailyReport {
        private final int day;
        private final BigDecimal amount;
        private final double height;

        public DailyReport(int day, BigDecimal amount, double height) {
            this.day = day;
            this.amount = amount;
            this.height = height;
        }
        public int getDay() { return day; }
        public BigDecimal getAmount() { return amount; }
        public double getHeight() { return height; }
    }
}
