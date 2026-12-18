//Provides ready-made database operations for FoodItem entities using Spring Data JPA.
package com.bitemate.repository;
import com.bitemate.entity.FoodItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
//jpaRepository(Spring Data Jpa interface) provide readymade db operations
public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {
    List<FoodItem> findAllByUser_IdOrderByNameAsc(Long userId);
    java.util.Optional<FoodItem> findByIdAndUser_Id(Long id, Long userId);
    long deleteByIdAndUser_Id(Long id, Long userId);
}
