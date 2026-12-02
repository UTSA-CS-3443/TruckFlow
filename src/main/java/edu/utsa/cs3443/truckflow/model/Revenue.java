package edu.utsa.cs3443.truckflow.model;

import java.time.LocalDate;
/**
 * Represents a revenue record in the TruckFlow application.
 * Stores information about revenue generated from trucking loads,
 * including broker details, payment amount, deadhead miles,
 * payment status, and price per mile.
 *
 * @author Daniel Barboza
 */
public class Revenue {



   private LocalDate date;
    private int RevenueID;
    private String Broker_name;
    private  Double Amount_paid;
    private int DeadheadMiles;
    private  Boolean Payment_status;
    private  Double Price_per_mile;
    private static int nextID = 1; // variable for creating a ID for each expense

    /**
     * Constructs a Revenue object with the specified revenue information.
     * Automatically assigns a unique ID to the new revenue record.
     *
     * @param date date the revenue was recorded
     * @param broker_name name of the broker
     * @param amount_paid amount paid for the load
     * @param deadheadMiles number of deadhead miles traveled
     * @param payment_status indicates whether payment has been received
     * @param price_per_mile revenue earned per mile
     */
    public Revenue(LocalDate date, String broker_name, Double amount_paid, int deadheadMiles, Boolean payment_status, Double price_per_mile) {
        this.date = date;
        RevenueID = nextID++;
        Broker_name = broker_name;
        Amount_paid = amount_paid;
        DeadheadMiles = deadheadMiles;
        Payment_status = payment_status;
        Price_per_mile = price_per_mile;
    }

    /**
     * Returns the date of the revenue record.
     *
     * @return revenue date
     */
    public LocalDate getDate() {
        return date;
    }
    /**
     * Updates the date of the revenue record.
     *
     * @param date new revenue date
     */
    public void setDate(LocalDate date) {
        this.date = date;
    }
    /**
     * Returns the amount paid for the load.
     *
     * @return amount paid
     */

    public Double getAmount_paid() {
        return Amount_paid;
    }
    /**
     * Updates the amount paid for the load.
     *
     * @param amount_paid new amount paid
     */
    public void setAmount_paid(Double amount_paid) {
        Amount_paid = amount_paid;
    }
    /**
     * Returns the name of the broker associated with the revenue.
     *
     * @return broker name
     */
    public String getBroker_name() {
        return Broker_name;
    }
    /**
     * Updates the broker name.
     *
     * @param broker_name new broker name
     */
    public void setBroker_name(String broker_name) {
        Broker_name = broker_name;
    }
    /**
     * Returns the number of deadhead miles traveled.
     *
     * @return deadhead miles
     */
    public int getDeadheadMiles() {
        return DeadheadMiles;
    }
    /**
     * Updates the number of deadhead miles.
     *
     * @param deadheadMiles new deadhead mile count
     */
    public void setDeadheadMiles(int deadheadMiles) {
        DeadheadMiles = deadheadMiles;
    }
    /**
     * Returns the payment status of the revenue record.
     *
     * @return true if payment has been received, false otherwise
     */
    public Boolean getPayment_status() {
        return Payment_status;
    }
    /**
     * Updates the payment status of the revenue record.
     *
     * @param payment_status new payment status
     */
    public void setPayment_status(Boolean payment_status) {
        Payment_status = payment_status;
    }
    /**
     * Returns the revenue earned per mile.
     *
     * @return price per mile
     */
    public Double getPrice_per_mile() {
        return Price_per_mile;
    }
    /**
     * Updates the revenue earned per mile.
     *
     * @param price_per_mile new price per mile
     */
    public void setPrice_per_mile(Double price_per_mile) {
        Price_per_mile = price_per_mile;
    }

    /**
     * Sets the ID the next new Revenue record will receive. The data manager
     * resets this each time the file is loaded so IDs match the file order.
     *
     * @param nextID the next ID
     */
    public static void setNextID(int nextID) {
        Revenue.nextID = nextID;
    }
    /**
     * Converts the revenue information into a comma-separated string
     * suitable for CSV storage.
     *
     * @return comma-separated revenue information
     */
    @Override
    public String toString() {
        return date + "," + Broker_name + "," +
                Amount_paid + "," + DeadheadMiles + "," +
                Payment_status + "," + Price_per_mile;
    }




}
