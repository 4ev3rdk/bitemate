package com.bitemate.repository;

import com.bitemate.entity.GroceryItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroceryItemRepository extends JpaRepository<GroceryItem, Long> {
    List<GroceryItem> findAllByUser_IdOrderByExpiryDateAscNameAsc(Long userId);
    long deleteByIdAndUser_Id(Long id, Long userId);
}
