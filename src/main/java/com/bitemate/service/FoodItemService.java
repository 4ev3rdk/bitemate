// Handles food item business logic and coordinates operations between controllers and the repository.
package com.bitemate.service;

import com.bitemate.entity.FoodItem;
import com.bitemate.entity.User;
import com.bitemate.repository.FoodItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// List is used to store and return multiple FoodItem objects.
import java.util.List;
import java.util.Optional;
@Service  //this class contais logic so other part of app can use it
public class FoodItemService {

    // Repository reference used to communicate with the database.
    private final FoodItemRepository foodItemRepository; //FoodItemRepository(data type:interface)

    // Constructor injection: Spring provides the repository automatically.
    public FoodItemService(FoodItemRepository foodItemRepository) {
        this.foodItemRepository = foodItemRepository;
    }

    // Saves a food item with the account that created it.
    public FoodItem addFoodItem(FoodItem foodItem, User owner) {
        foodItem.setUser(owner);
        return foodItemRepository.save(foodItem);
    }

    // Returns only foods belonging to the requested account.
    public List<FoodItem> getFoodsForUser(Long userId) {
        return foodItemRepository.findAllByUser_IdOrderByNameAsc(userId);
    }

    public Optional<FoodItem> getFoodForUser(Long id, Long userId) {
        return foodItemRepository.findByIdAndUser_Id(id, userId);
    }

    // Deletes only when both the food ID and owner match.
    @Transactional
    public void deleteFoodItem(Long id, Long userId) {
        foodItemRepository.deleteByIdAndUser_Id(id, userId);
    }
}
