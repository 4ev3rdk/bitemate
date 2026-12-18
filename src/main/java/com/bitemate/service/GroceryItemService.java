package com.bitemate.service;

import com.bitemate.entity.GroceryItem;
import com.bitemate.entity.User;
import com.bitemate.repository.GroceryItemRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GroceryItemService {

    private final GroceryItemRepository groceryItemRepository;

    public GroceryItemService(GroceryItemRepository groceryItemRepository) {
        this.groceryItemRepository = groceryItemRepository;
    }

    public List<GroceryItem> getItemsForUser(Long userId) {
        return groceryItemRepository.findAllByUser_IdOrderByExpiryDateAscNameAsc(userId);
    }

    public GroceryItem addItem(String name, String quantity, LocalDate expiryDate, User owner) {
        return groceryItemRepository.save(new GroceryItem(name.trim(), quantity.trim(), expiryDate, owner));
    }

    @Transactional
    public void deleteItem(Long id, Long userId) {
        groceryItemRepository.deleteByIdAndUser_Id(id, userId);
    }
}
