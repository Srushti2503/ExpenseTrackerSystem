package com.expensetracker.model;
import java.time.LocalDate;
import java.math.BigDecimal;

public class Expense {

    // 1. Instance Variables
    private int id;
    private LocalDate date;
    private Category category;
    private BigDecimal amount;
    private String description;


    // 2. Parameterized Constructor
    public Expense(int id, LocalDate date, Category category,
                   BigDecimal amount, String description) {

        this.id = id;
        this.date = date;
        this.category = category;
        this.amount = amount;
        this.description = description;
    }


    // 3. Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }


    // 4. toString() Method
    @Override
    public String toString() {
        return "Expense{" +
                "id=" + id +
                ", date=" + date +
                ", category=" + category +
                ", amount=" + amount +
                ", description='" + description + '\'' +
                '}';
    }
}
