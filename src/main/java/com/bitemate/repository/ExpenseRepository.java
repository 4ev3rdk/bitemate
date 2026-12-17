package com.bitemate.repository;

import com.bitemate.entity.Expense;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findAllByUser_IdAndSpentOnBetweenOrderBySpentOnDescIdDesc(Long userId, LocalDate start, LocalDate end);
    long deleteByIdAndUser_Id(Long id, Long userId);
}
