//connect our backend to incoming http requests
package com.bitemate.controller;

import com.bitemate.entity.FoodItem;
import com.bitemate.entity.User;
import com.bitemate.service.FoodItemService;
import com.bitemate.service.UserService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

// It handles HTTP requests and returns data directly (usually JSON).
@RestController
// Sets the common URL for all endpoints in this controller.
@RequestMapping("/api/foods")
public class FoodItemController {

    // Stores the FoodItemService dependency.
    private final FoodItemService foodItemService;
    private final UserService userService;

    public FoodItemController(FoodItemService foodItemService, UserService userService) {
        this.foodItemService = foodItemService;
        this.userService = userService;
    }
    // POST is used here to send a new food item to the server.(wants to add data)
    @PostMapping
    public FoodItem addFoodItem(@RequestBody FoodItem foodItem, HttpSession session) {
        User owner = authenticatedUser(session);
        return foodItemService.addFoodItem(foodItem, owner);
    }

    // GET is used to retrieve all saved food items.(show menu)
    @GetMapping
    public List<FoodItem> getAllFoodItems(HttpSession session) {
        User owner = authenticatedUser(session);
        return foodItemService.getFoodsForUser(owner.getId());
    }

    private User authenticatedUser(HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (!(userId instanceof Long id)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in first.");
        }
        return userService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in again."));
    }
}

