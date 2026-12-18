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

    // Spring automatically injects FoodItemService.
    public HomeController(FoodItemService foodItemService, UserService userService, MealPlanService mealPlanService) {
        this.foodItemService = foodItemService;
        this.userService = userService;
        this.mealPlanService = mealPlanService;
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

    // Opens the food dashboard and loads saved food items.
    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }
        Long userId = (Long) session.getAttribute("userId");
        List<FoodItem> foods = foodItemService.getFoodsForUser(userId);
        model.addAttribute("foods", foods);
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
        return "redirect:/dashboard";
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
        return "redirect:/dashboard";
    }
}
