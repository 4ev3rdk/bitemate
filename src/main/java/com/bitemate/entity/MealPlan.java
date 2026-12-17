package com.bitemate.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "meal_plans")
public class MealPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String mealType;

    @Column(nullable = false)
    private String mealName;

    @Column(nullable = false)
    private LocalDate plannedDate;

    @Column(nullable = false)
    private double calories;

    @Column(nullable = false)
    private BigDecimal estimatedCost;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    protected MealPlan() {
    }

    public MealPlan(String mealType, String mealName, LocalDate plannedDate, double calories, BigDecimal estimatedCost, User user) {
        this.mealType = mealType;
        this.mealName = mealName;
        this.plannedDate = plannedDate;
        this.calories = calories;
        this.estimatedCost = estimatedCost;
        this.user = user;
    }

    public Long getId() { return id; }
    public String getMealType() { return mealType; }
    public String getMealName() { return mealName; }
    public LocalDate getPlannedDate() { return plannedDate; }
    public double getCalories() { return calories; }
    public BigDecimal getEstimatedCost() { return estimatedCost; }
    public User getUser() { return user; }
}
