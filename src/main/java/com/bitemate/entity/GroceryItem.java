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
import java.time.LocalDate;

@Entity
@Table(name = "groceries")
public class GroceryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String quantity;

    @Column(nullable = false)
    private LocalDate expiryDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    protected GroceryItem() {
    }

    public GroceryItem(String name, String quantity, LocalDate expiryDate, User user) {
        this.name = name;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.user = user;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getQuantity() { return quantity; }
    public LocalDate getExpiryDate() { return expiryDate; }
}
