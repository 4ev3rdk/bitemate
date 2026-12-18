package com.bitemate.service;

import com.bitemate.entity.Expense;
import com.bitemate.entity.User;
import com.bitemate.repository.ExpenseRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public List<Expense> getExpenses(Long userId, LocalDate monthStart, LocalDate monthEnd) {
        return expenseRepository.findAllByUser_IdAndSpentOnBetweenOrderBySpentOnDescIdDesc(userId, monthStart, monthEnd);
    }

    public Expense addExpense(String category, String description, BigDecimal amount, LocalDate spentOn, User user) {
        return expenseRepository.save(new Expense(category, description.trim(), amount, spentOn, user));
    }

    @Transactional
    public void deleteExpense(Long id, Long userId) {
        expenseRepository.deleteByIdAndUser_Id(id, userId);
    }
}
