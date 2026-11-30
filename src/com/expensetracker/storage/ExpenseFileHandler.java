
package com.expensetracker.storage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.expensetracker.model.Expense;
import com.expensetracker.model.Category;

public class ExpenseFileHandler {

    private final String FILE_NAME = "expenses.csv";

    // Method 1: Create CSV file
    public void createFileIfNotExists() {

        File file = new File(FILE_NAME);

        try {

            if (file.createNewFile()) {

                System.out.println("CSV file created successfully.");

                FileWriter writer = new FileWriter(file);
                writer.write("ID,Date,Category,Amount,Description\n");
                writer.close();

            } else {

                System.out.println("CSV file already exists.");

            }

        } catch (IOException e) {

            System.out.println("Error creating CSV file: " + e.getMessage());

        }
    }

    // Method 2: Load expenses from CSV
    public ArrayList<Expense> loadExpenses() {

        ArrayList<Expense> expenses = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {

            String line;

            // Skip CSV header
            reader.readLine();

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",", -1);

                int id = Integer.parseInt(data[0]);
                LocalDate date = LocalDate.parse(data[1]);
                Category category = Category.valueOf(data[2]);
                BigDecimal amount = new BigDecimal(data[3]);
                String description = data[4];

                Expense expense = new Expense(
                        id, date, category, amount, description
                );

                expenses.add(expense);
            }

        } catch (IOException e) {

            System.out.println("Error loading expenses: " + e.getMessage());

        }

        return expenses;
    }


    public void saveExpenses(ArrayList<Expense> expenses) {

        try (FileWriter writer = new FileWriter(FILE_NAME)) {

            // Write CSV header
            writer.write("ID,Date,Category,Amount,Description\n");

            // Write each expense
            for (Expense expense : expenses) {

                writer.write(
                        expense.getId() + "," +
                                expense.getDate() + "," +
                                expense.getCategory() + "," +
                                expense.getAmount() + "," +
                                expense.getDescription() + "\n"
                );
            }

            System.out.println("Expenses saved successfully.");

        } catch (IOException e) {

            System.out.println("Error saving expenses: " + e.getMessage());

        }
    }


    public void exportExpenses(ArrayList<Expense> expenses,
                               String fileName) {

        try (FileWriter writer = new FileWriter(fileName)) {

            writer.write("ID,Date,Category,Amount,Description\n");

            for (Expense expense : expenses) {

                writer.write(
                        expense.getId() + "," +
                                expense.getDate() + "," +
                                expense.getCategory() + "," +
                                expense.getAmount() + "," +
                                expense.getDescription() + "\n"
                );
            }

            System.out.println("Expenses exported successfully to " + fileName);

        } catch (IOException e) {
            System.out.println("Error exporting expenses: " + e.getMessage());
        }
    }
}
