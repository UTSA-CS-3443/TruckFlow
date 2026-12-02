package edu.utsa.cs3443.truckflow.model;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Manages the list of revenue records and produces profit/loss numbers.
 * Expenses can be supplied so that the net profit and the report include them.
 * @Author: Daniel Barboza and Elijah Jones
 */
public class RevenueManager implements ProfitLossReport {

    private dataManager dataManager;
    private ArrayList<Revenue> revenue = new ArrayList<>();
    private ArrayList<Expense> expense = new ArrayList<>();
    private ArrayList<Fuel> fuel = new ArrayList<>();

    /**
     * Creates a manager for revenue only (expenses count as 0).
     *
     * @param dataManager loads and saves the data files
     * @param revenue     the revenue list, normally {@code dataManager.getRevenue()}
     */
    public RevenueManager(dataManager dataManager, ArrayList<Revenue> revenue) {
        this.dataManager = dataManager;
        this.revenue = revenue;
    }

    /**
     * Creates a manager that can also calculate profit and loss.
     *
     * @param dataManager loads and saves the data files
     * @param revenue     the revenue list
     * @param expense     the expense list
     * @param fuel        the fuel list
     */
    public RevenueManager(dataManager dataManager, ArrayList<Revenue> revenue,
                          ArrayList<Expense> expense, ArrayList<Fuel> fuel) {
        this(dataManager, revenue);
        this.expense = expense;
        this.fuel = fuel;
    }

    /**
     * Adds a revenue record and saves the file.
     *
     * @param revenues the record to add
     * @throws IOException if the file cannot be written
     */
    public void addRevenue(Revenue revenues) throws IOException {
        revenue.add(revenues);
        try {
            dataManager.saveRevenueData();
        } catch (IOException e) {
            revenue.remove(revenues);
            throw e;
        }
    }

    /**
     * Deletes a revenue record and saves the file. The record is put back if saving fails.
     *
     * @param record the record to delete
     * @return true if it was in the list and was deleted
     * @throws IOException if the file cannot be written
     */
    public boolean deleteRevenue(Revenue record) throws IOException {
        int index = revenue.indexOf(record);
        if (index < 0) return false;
        revenue.remove(index);
        try {
            dataManager.saveRevenueData();
        } catch (IOException e) {
            revenue.add(index, record);
            throw e;
        }
        return true;
    }

    /**
     * Saves the revenue list after a record was edited. Call this after the
     * record's setters have been used.
     *
     * @throws IOException if the file cannot be written
     */
    public void saveChanges() throws IOException {
        dataManager.saveRevenueData();
    }
    /**
     * Calculates the total revenue by adding the payment amounts
     * from all revenue records.
     *
     * @return total revenue generated
     */
    @Override
    public double CalculateTotalRevenue() {
        double totalRevenue = 0;
        for (Revenue total : revenue) {
            totalRevenue += total.getAmount_paid();
        }
        return totalRevenue;
    }
    /**
     * Calculates the total expenses by adding all recorded expenses
     * and fuel costs.
     *
     * @return combined total of expenses and fuel costs
     */
    @Override
    public double calculateTotalExpenses() {
        double totalExpenses = 0;
        for (Expense expenses : expense) {
            totalExpenses += expenses.getAmount();
        }
        for (Fuel f : fuel) {
            totalExpenses += f.getTotalCost();
        }
        return totalExpenses;
    }
    /**
     * Calculates net profit by subtracting total expenses
     * and fuel costs from total revenue.
     *
     * @return net profit amount
     */
    @Override
    public double calculateNetProfit() {
        return CalculateTotalRevenue() - calculateTotalExpenses();
    }
    /**
     * Generates a formatted profit and loss report displaying
     * gross revenue, combined expenses and fuel costs, and net profit.
     *
     * @return formatted profit and loss report
     */
    @Override
    public String generateProfitLossReport() {
        return String.format(Locale.US,
                "PROFIT & LOSS%nGross revenue: $%,.2f%nExpenses + fuel: $%,.2f%nNet profit: $%,.2f%n",
                CalculateTotalRevenue(), calculateTotalExpenses(), calculateNetProfit());
    }
}
