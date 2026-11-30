package com.expensetracker.app;

import com.expensetracker.model.Category;
import com.expensetracker.exception.InvalidExpenseException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.expensetracker.service.ExpenseManager;
import java.util.Scanner;

import com.expensetracker.model.Expense;
import com.expensetracker.model.Category;

public class ExpenseTrackerApp {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        ExpenseManager manager = new ExpenseManager();

        int choice;

        do {
            System.out.println("\n========== EXPENSE TRACKER ==========");
            System.out.println("1. Add Expense");
            System.out.println("2. View All Expenses");
            System.out.println("3. Search Expense by ID");
            System.out.println("4. Filter Expenses by Category");
            System.out.println("5. Filter Expenses by Month");
            System.out.println("6. Update Expense");
            System.out.println("7. Delete Expense");
            System.out.println("8. Expense Analytics");
            System.out.println("9. Export Expenses");
            System.out.println("0. Exit");

            System.out.print("\nEnter your choice: ");

            choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {

                case 1:
                    addExpense(scanner, manager);
                    break;

                case 2:
                    manager.viewAllExpenses();
                    break;

                case 3:
                    searchExpense(scanner, manager);
                    break;

                case 4:
                    filterByCategory(scanner, manager);
                    break;

                case 5:
                    filterByMonth(scanner, manager);
                    break;

                case 6:
                    updateExpense(scanner, manager);
                    break;

                case 7:
                    deleteExpense(scanner, manager);
                    break;

                case 8:
                    displayAnalytics(manager);
                    break;

                case 9:
                    exportExpenses(scanner, manager);
                    break;

                case 0:
                    System.out.println("Thank you for using Expense Tracker!");
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 0);

        scanner.close();
    }


    public static void addExpense(Scanner scanner, ExpenseManager manager) {

        try {
            System.out.print("Enter expense date (YYYY-MM-DD, press Enter for today): ");
            String dateInput = scanner.nextLine();

            LocalDate date;

            if (dateInput.trim().isEmpty()) {
                date = LocalDate.now();
            } else {
                date = LocalDate.parse(dateInput);
            }

            System.out.println("\nAvailable Categories:");

            Category[] categories = Category.values();

            for (int i = 0; i < categories.length; i++) {
                System.out.println((i + 1) + ". " + categories[i]);
            }

            System.out.print("Select category number: ");
            int categoryChoice = Integer.parseInt(scanner.nextLine());

            if (categoryChoice < 1 || categoryChoice > categories.length) {
                System.out.println("Invalid category selection.");
                return;
            }

            Category category = categories[categoryChoice - 1];

            System.out.print("Enter amount: ");
            BigDecimal amount = new BigDecimal(scanner.nextLine());

            System.out.print("Enter description: ");
            String description = scanner.nextLine();

            manager.addExpense(date, category, amount, description);

        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use YYYY-MM-DD.");

        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered.");

        } catch (InvalidExpenseException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    public static void searchExpense(Scanner scanner, ExpenseManager manager) {

        System.out.print("Enter Expense ID: ");
        int id = Integer.parseInt(scanner.nextLine());

        manager.searchExpenseById(id);
    }


    public static void filterByCategory(Scanner scanner, ExpenseManager manager) {

        System.out.println("\nAvailable Categories:");

        Category[] categories = Category.values();

        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + ". " + categories[i]);
        }

        System.out.print("Select category number: ");
        int choice = Integer.parseInt(scanner.nextLine());

        if (choice < 1 || choice > categories.length) {
            System.out.println("Invalid category selection.");
            return;
        }

        Category category = categories[choice - 1];

        manager.filterByCategory(category);
    }


    public static void filterByMonth(Scanner scanner, ExpenseManager manager) {

        System.out.print("Enter month (1-12): ");
        int month = Integer.parseInt(scanner.nextLine());

        if (month < 1 || month > 12) {
            System.out.println("Invalid month. Enter a value between 1 and 12.");
            return;
        }

        System.out.print("Enter year: ");
        int year = Integer.parseInt(scanner.nextLine());

        if (year < 1) {
            System.out.println("Invalid year.");
            return;
        }

        manager.filterByMonth(month, year);
    }

    public static void updateExpense(Scanner scanner, ExpenseManager manager) {

        try {
            System.out.print("Enter Expense ID to update: ");
            int id = Integer.parseInt(scanner.nextLine());

            System.out.print("Enter new date (YYYY-MM-DD): ");
            LocalDate date = LocalDate.parse(scanner.nextLine());

            System.out.println("\nAvailable Categories:");

            Category[] categories = Category.values();

            for (int i = 0; i < categories.length; i++) {
                System.out.println((i + 1) + ". " + categories[i]);
            }

            System.out.print("Select new category number: ");
            int choice = Integer.parseInt(scanner.nextLine());

            if (choice < 1 || choice > categories.length) {
                System.out.println("Invalid category selection.");
                return;
            }

            Category category = categories[choice - 1];

            System.out.print("Enter new amount: ");
            BigDecimal amount = new BigDecimal(scanner.nextLine());

            System.out.print("Enter new description: ");
            String description = scanner.nextLine();

            manager.updateExpense(id, date, category, amount, description);

        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use YYYY-MM-DD.");

        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered.");

        } catch (InvalidExpenseException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    public static void deleteExpense(Scanner scanner, ExpenseManager manager) {

        System.out.print("Enter Expense ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine());

        manager.deleteExpense(id);
    }


    public static void displayAnalytics(ExpenseManager manager) {

        System.out.println("\n========== EXPENSE ANALYTICS ==========");

        // 1. Overall Expenses
        System.out.println("\nTotal Expenses: "
                + manager.getTotalExpenses());

        // 2. Category-wise Expenses
        System.out.println("\nCategory-wise Expenses:");

        manager.getCategoryWiseExpenses()
                .forEach((category, total) ->
                        System.out.println(category + " : " + total));

        // 3. Category-wise Percentage
        manager.displayCategoryWisePercentage();

        // 4. Highest Individual Expense
        Expense highestExpense = manager.getHighestExpense();

        if (highestExpense != null) {
            System.out.println("\nHighest Individual Expense:");
            System.out.println("ID       : " + highestExpense.getId());
            System.out.println("Category : " + highestExpense.getCategory());
            System.out.println("Amount   : " + highestExpense.getAmount());
        } else {
            System.out.println("\nNo expenses available.");
        }

        // 5. Highest Spending Category
        Category highestCategory = manager.getHighestSpendingCategory();

        if (highestCategory != null) {
            System.out.println("\nHighest Spending Category: "
                    + highestCategory);
        }
    }


    public static void exportExpenses(Scanner scanner, ExpenseManager manager) {

        System.out.print("Enter export filename (e.g. MyExpenses.csv): ");

        String fileName = scanner.nextLine();

        if (!fileName.toLowerCase().endsWith(".csv")) {
            fileName = fileName + ".csv";
        }

        manager.exportExpenses(fileName);
    }

}
