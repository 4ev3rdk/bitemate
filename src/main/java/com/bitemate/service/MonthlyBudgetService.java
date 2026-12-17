package com.bitemate.service;

import com.bitemate.entity.MonthlyBudget;
import com.bitemate.entity.User;
import com.bitemate.repository.MonthlyBudgetRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class MonthlyBudgetService {

    private final MonthlyBudgetRepository monthlyBudgetRepository;

    public MonthlyBudgetService(MonthlyBudgetRepository monthlyBudgetRepository) {
        this.monthlyBudgetRepository = monthlyBudgetRepository;
    }

    public Optional<MonthlyBudget> getBudget(Long userId, LocalDate monthStart) {
        return monthlyBudgetRepository.findByUser_IdAndBudgetMonth(userId, monthStart);
    }

    public MonthlyBudget saveBudget(User user, LocalDate monthStart, BigDecimal amount) {
        MonthlyBudget budget = monthlyBudgetRepository.findByUser_IdAndBudgetMonth(user.getId(), monthStart)
                .orElseGet(() -> new MonthlyBudget(monthStart, amount, user));
        budget.setAmount(amount);
        return monthlyBudgetRepository.save(budget);
    }
}
