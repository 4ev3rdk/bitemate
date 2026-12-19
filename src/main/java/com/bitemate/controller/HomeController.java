//      HomeController.java handles requests for the BiteMate home page.
//        It retrieves food items from the database through the Service,
//        sends that data to the Thymeleaf HTML template, and displays the food dashboard
//        in the browser.
package com.bitemate.controller;

import com.bitemate.entity.FoodItem;
import com.bitemate.entity.User;
import com.bitemate.service.FoodItemService;
import com.bitemate.service.UserService;
import com.bitemate.service.MealPlanService;
import com.bitemate.service.ExpenseService;
import com.bitemate.service.MonthlyBudgetService;
import com.bitemate.entity.MonthlyBudget;
import java.time.LocalDate;
import java.time.YearMonth;
import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import jakarta.servlet.http.HttpSession;

import java.util.List;

// Handles browser page requests and returns Thymeleaf templates.
@Controller
public class  HomeController {

    private final FoodItemService foodItemService;
    private final UserService userService;
    private final MealPlanService mealPlanService;
    private final ExpenseService expenseService;
    private final MonthlyBudgetService monthlyBudgetService;

    // Spring automatically injects FoodItemService.
    public HomeController(FoodItemService foodItemService, UserService userService, MealPlanService mealPlanService, ExpenseService expenseService, MonthlyBudgetService monthlyBudgetService) {
        this.foodItemService = foodItemService;
        this.userService = userService;
        this.mealPlanService = mealPlanService;
        this.expenseService = expenseService;
        this.monthlyBudgetService = monthlyBudgetService;
    }


    // Opens the public landing page.
    @GetMapping("/")
    public String home() {
        return "home";
    }
    // Opens the login page
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Opens the signed-in overview dashboard.
    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }
        Long userId = (Long) session.getAttribute("userId");
        var today = LocalDate.now();
        var meals = mealPlanService.getMealsForUserAndDate(userId, today);
        var month = YearMonth.now();
        var expenses = expenseService.getExpenses(userId, month.atDay(1), month.atEndOfMonth());
        var spent = expenses.stream().map(e -> e.getAmount()).reduce(BigDecimal.ZERO, BigDecimal::add);
        var budget = monthlyBudgetService.getBudget(userId, month.atDay(1)).map(MonthlyBudget::getAmount).orElse(BigDecimal.ZERO);
        model.addAttribute("todayMeals", meals);
        double todayCalories = meals.stream().mapToDouble(meal -> meal.getCalories()).sum();
        double todayProtein = meals.stream().mapToDouble(meal -> meal.getProtein()).sum();
        double todayCarbs = meals.stream().mapToDouble(meal -> meal.getCarbohydrates()).sum();
        double todayFat = meals.stream().mapToDouble(meal -> meal.getFat()).sum();
        model.addAttribute("todayCalories", todayCalories);
        model.addAttribute("todayProtein", todayProtein);
        model.addAttribute("todayCarbs", todayCarbs);
        model.addAttribute("todayFat", todayFat);
        model.addAttribute("proteinProgress", Math.min(todayProtein, 100));
        model.addAttribute("carbsProgress", Math.min(todayCarbs / 3, 100));
        model.addAttribute("fatProgress", Math.min(todayFat, 100));
        model.addAttribute("monthlySpent", spent);
        model.addAttribute("monthlyBudget", budget);
        model.addAttribute("remainingBudget", budget.subtract(spent));
        model.addAttribute("userName", session.getAttribute("userName"));
        return "dashboard";
    }

    @GetMapping("/foods")
    public String foods(Model model, HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        model.addAttribute("foods", foodItemService.getFoodsForUser((Long) session.getAttribute("userId")));
        model.addAttribute("userName", session.getAttribute("userName"));
        return "foods";
    }

    // Handles the Add Food form.
    @PostMapping("/add-food")
    public String addFood(@ModelAttribute FoodItem foodItem, HttpSession session) {
        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }
        Long userId = (Long) session.getAttribute("userId");
        User owner = userService.findById(userId).orElse(null);
        if (owner == null) {
            session.invalidate();
            return "redirect:/login";
        }
        foodItemService.addFoodItem(foodItem, owner);
        return "redirect:/foods";
    }

    // Handles the Delete Food form.
    @PostMapping("/delete-food/{id}")
    public String deleteFood(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }
        Long userId = (Long) session.getAttribute("userId");
        mealPlanService.detachFoodItemFromPlans(id, userId);
        foodItemService.deleteFoodItem(id, userId);
        return "redirect:/foods";
    }
}
