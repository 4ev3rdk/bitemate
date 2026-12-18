package com.bitemate.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;

@Entity
@Table(name = "nutrition_goals", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "goal_month"}))
public class NutritionGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "goal_month", nullable = false)
    private LocalDate goalMonth;

    @Column(nullable = false)
    private double dailyCalories;

    @Column(nullable = false)
    private double dailyProtein;

    @Column(nullable = false)
    private double dailyCarbohydrates;

    @Column(nullable = false)
    private double dailyFat;

    @Column(nullable = false)
    private int monthlyPlanDays;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    protected NutritionGoal() {
    }

    public NutritionGoal(LocalDate goalMonth, double dailyCalories, double dailyProtein,
                         double dailyCarbohydrates, double dailyFat, int monthlyPlanDays, User user) {
        this.goalMonth = goalMonth;
        this.dailyCalories = dailyCalories;
        this.dailyProtein = dailyProtein;
        this.dailyCarbohydrates = dailyCarbohydrates;
        this.dailyFat = dailyFat;
        this.monthlyPlanDays = monthlyPlanDays;
        this.user = user;
    }

    public Long getId() { return id; }
    public LocalDate getGoalMonth() { return goalMonth; }
    public double getDailyCalories() { return dailyCalories; }
    public double getDailyProtein() { return dailyProtein; }
    public double getDailyCarbohydrates() { return dailyCarbohydrates; }
    public double getDailyFat() { return dailyFat; }
    public int getMonthlyPlanDays() { return monthlyPlanDays; }
    public void setDailyCalories(double value) { dailyCalories = value; }
    public void setDailyProtein(double value) { dailyProtein = value; }
    public void setDailyCarbohydrates(double value) { dailyCarbohydrates = value; }
    public void setDailyFat(double value) { dailyFat = value; }
    public void setMonthlyPlanDays(int value) { monthlyPlanDays = value; }
}
