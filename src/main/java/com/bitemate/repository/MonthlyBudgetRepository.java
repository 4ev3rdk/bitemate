package com.bitemate.repository;

import com.bitemate.entity.MonthlyBudget;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonthlyBudgetRepository extends JpaRepository<MonthlyBudget, Long> {
    Optional<MonthlyBudget> findByUser_IdAndBudgetMonth(Long userId, LocalDate budgetMonth);
}
