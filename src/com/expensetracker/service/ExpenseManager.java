package com.expensetracker.service;

import com.expensetracker.model.Expense;
import com.expensetracker.model.Category;
import com.expensetracker.storage.ExpenseFileHandler;
import com.expensetracker.exception.InvalidExpenseException;

import java.util.ArrayList;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

public class ExpenseManager {
    private ArrayList<Expense> expenses;
    private ExpenseFileHandler fileHandler;

    public ExpenseManager() {

        expenses = new ArrayList<>();

        fileHandler = new ExpenseFileHandler();

        fileHandler.createFileIfNotExists();

        expenses = fileHandler.loadExpenses();

    }

    public void addExpense(LocalDate date, Category category,
                           BigDecimal amount, String description)
            throws InvalidExpenseException {

        // Validate amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidExpenseException(
                    "Amount must be greater than zero."
            );
        }

        // Validate description
        if (description == null || description.trim().isEmpty()) {
            throw new InvalidExpenseException(
                    "Description cannot be empty."
            );
        }

        // Validate date and category
        if (date == null || category == null) {
            throw new InvalidExpenseException(
                    "Date and category are required."
            );
        }

        // Generate next ID
        int id = 1;

        for (Expense expense : expenses) {
            if (expense.getId() >= id) {
                id = expense.getId() + 1;
            }
        }

        // Create Expense object
        Expense expense = new Expense(
                id,
                date,
                category,
                amount,
                description.trim()
        );

        // Add expense to ArrayList
        expenses.add(expense);

        // Save updated list to CSV
        fileHandler.saveExpenses(expenses);

        System.out.println("Expense added successfully. ID: " + id);
    }

    public void viewAllExpenses() {

        // Check whether expenses are available
        if (expenses.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }

        // Sort expenses by date (newest first)
        expenses.sort(
                Comparator.comparing(Expense::getDate).reversed()
        );

        // Display expenses
        System.out.println("\n========== ALL EXPENSES ==========");

        System.out.printf(
                "%-5s %-12s %-15s %-12s %-20s%n",
                "ID", "DATE", "CATEGORY", "AMOUNT", "DESCRIPTION"
        );

        System.out.println(
                "---------------------------------------------------------------------"
        );

        for (Expense expense : expenses) {

            System.out.printf(
                    "%-5d %-12s %-15s %-12s %-20s%n",
                    expense.getId(),
                    expense.getDate(),
                    expense.getCategory(),
                    expense.getAmount(),
                    expense.getDescription()
            );
        }

        System.out.println(
                "---------------------------------------------------------------------"
        );
    }


    public void searchExpenseById(int id) {

        boolean found = false;

        for (Expense expense : expenses) {

            if (expense.getId() == id) {

                System.out.println("\n========== EXPENSE FOUND ==========");

                System.out.println("ID          : " + expense.getId());
                System.out.println("Date        : " + expense.getDate());
                System.out.println("Category    : " + expense.getCategory());
                System.out.println("Amount      : " + expense.getAmount());
                System.out.println("Description : " + expense.getDescription());

                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println("No expense found with ID: " + id);
        }
    }


    public void filterByCategory(Category category) {

        BigDecimal total = BigDecimal.ZERO;

        boolean found = false;

        System.out.println("\n========== " + category + " EXPENSES ==========");

        for (Expense expense : expenses) {

            if (expense.getCategory() == category) {

                System.out.println(
                        "ID: " + expense.getId() +
                                " | Date: " + expense.getDate() +
                                " | Amount: " + expense.getAmount() +
                                " | Description: " + expense.getDescription()
                );

                total = total.add(expense.getAmount());

                found = true;
            }
        }

        if (!found) {
            System.out.println("No expenses found for category: " + category);
            return;
        }

        System.out.println("------------------------------------");
        System.out.println("Total " + category + " Expenses: " + total);
    }


    public void filterByMonth(int month, int year) {

        BigDecimal total = BigDecimal.ZERO;

        boolean found = false;

        for (Expense expense : expenses) {

            if (expense.getDate().getMonthValue() == month &&
                    expense.getDate().getYear() == year) {

                System.out.println(
                        "ID: " + expense.getId() +
                                " | Date: " + expense.getDate() +
                                " | Category: " + expense.getCategory() +
                                " | Amount: " + expense.getAmount() +
                                " | Description: " + expense.getDescription()
                );

                total = total.add(expense.getAmount());

                found = true;
            }
        }

        if (!found) {
            System.out.println(
                    "No expenses found for " + month + "/" + year
            );
            return;
        }

        System.out.println("------------------------------------");
        System.out.println("Total Monthly Expenses: " + total);
    }


    public void updateExpense(int id, LocalDate date, Category category,
                              BigDecimal amount, String description)
            throws InvalidExpenseException {

        // Validate updated details
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidExpenseException(
                    "Amount must be greater than zero."
            );
        }

        if (description == null || description.trim().isEmpty()) {
            throw new InvalidExpenseException(
                    "Description cannot be empty."
            );
        }

        if (date == null || category == null) {
            throw new InvalidExpenseException(
                    "Date and category are required."
            );
        }

        boolean found = false;

        for (Expense expense : expenses) {

            if (expense.getId() == id) {

                expense.setDate(date);
                expense.setCategory(category);
                expense.setAmount(amount);
                expense.setDescription(description.trim());

                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println("No expense found with ID: " + id);
            return;
        }

        // Save updated expenses
        fileHandler.saveExpenses(expenses);

        System.out.println("Expense updated successfully.");
    }


    public void deleteExpense(int id) {

        boolean removed = false;

        for (Expense expense : expenses) {

            if (expense.getId() == id) {

                expenses.remove(expense);

                removed = true;
                break;
            }
        }

        if (!removed) {
            System.out.println("No expense found with ID: " + id);
            return;
        }

        // Save updated expenses
        fileHandler.saveExpenses(expenses);

        System.out.println("Expense deleted successfully.");
    }

    //java8

    public BigDecimal getTotalExpenses() {

        return expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    public Map<Category, BigDecimal> getCategoryWiseExpenses() {

        return expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Expense::getAmount,
                                BigDecimal::add
                        )
                ));
    }


    public void displayCategoryWisePercentage() {

        BigDecimal total = getTotalExpenses();

        if (total.compareTo(BigDecimal.ZERO) == 0) {
            System.out.println("No expenses available.");
            return;
        }

        Map<Category, BigDecimal> categoryTotals =
                getCategoryWiseExpenses();

        System.out.println("\n========== CATEGORY-WISE PERCENTAGE ==========");

        for (Map.Entry<Category, BigDecimal> entry :
                categoryTotals.entrySet()) {

            BigDecimal percentage = entry.getValue()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(total, 2, java.math.RoundingMode.HALF_UP);

            System.out.println(entry.getKey() + " : "
                    + percentage + "%");
        }
    }


    public Expense getHighestExpense() {

        return expenses.stream()
                .max(Comparator.comparing(Expense::getAmount))
                .orElse(null);
    }


    public Category getHighestSpendingCategory() {

        Map<Category, BigDecimal> categoryTotals =
                getCategoryWiseExpenses();

        return categoryTotals.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }


    public void exportExpenses(String fileName) {

        if (fileName == null || fileName.trim().isEmpty()) {
            System.out.println("Filename cannot be empty.");
            return;
        }

        fileHandler.exportExpenses(expenses, fileName.trim());
    }

}