package edu.utsa.cs3443.truckflow.model;
/**
 * Defines the methods required to calculate and generate
 * a profit and loss report for the TruckFlow application.
 * Provides calculations for total revenue, total expenses,
 * and net profit.
 *
 * @author Daniel Barboza
 */
public interface ProfitLossReport {


    /**
     * Calculates the total revenue generated.
     *
     * @return total revenue amount
     */
    double CalculateTotalRevenue();
    /**
     * Calculates the total expenses incurred.
     *
     * @return total expenses amount
     */
    double calculateTotalExpenses();
    /**
     * Calculates the net profit by comparing total revenue
     * against total expenses.
     *
     * @return net profit amount
     */
    double calculateNetProfit();
    /**
     * Generates a profit and loss report containing
     * financial information.
     *
     * @return formatted profit and loss report
     */
    String generateProfitLossReport();

}
