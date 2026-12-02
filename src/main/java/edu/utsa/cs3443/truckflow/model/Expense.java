package edu.utsa.cs3443.truckflow.model;

import java.io.IOException;
import java.time.LocalDate;
/**
 * Represents an expense record in the TruckFlow application.
 * Stores expense information including the date, category, description,
 * amount, payment method, and additional notes.
 *
 * @author Daniel Barboza
 */
public class Expense {

// attributes
    private int expenseId;
    private LocalDate date;
    private String Category;
    private  String Description;
    private Double Amount;
    private  String Payment_Method;
    private String Notes;

    private static int nextID = 1; // variable for creating a ID for each expense

    // constructor

    /**
     * Constructs an Expense object with the specified expense information.
     *
     * @param expenseId unique identifier for the expense
     * @param date date the expense occurred
     * @param category category of the expense
     * @param description description of the expense
     * @param amount monetary amount of the expense
     * @param payment_Method method used to pay for the expense
     * @param notes additional notes about the expense
     */
    public Expense(int expenseId,LocalDate date, String category, String description, Double amount, String payment_Method, String notes) {
        this.expenseId = expenseId;
        this.date = date;
        this.Category = category;
        this.Description = description;
        this.Amount = amount;
        this.Payment_Method = payment_Method;
        this.Notes = notes;
    }

    // getters and setters
    /**
     * Returns the unique identifier of the expense.
     *
     * @return expense ID
     */
    public int getExpenseId() {
        return expenseId;
    }
    /**
     * Updates the expense ID.
     *
     * @param expenseId new expense ID
     */
    public void setExpenseId(int expenseId) {
        this.expenseId = expenseId;
    }
    /**
     * Returns the date of the expense.
     *
     * @return expense date
     */
    public LocalDate getDate() {
        return date;
    }
    /**
     * Updates the date of the expense.
     *
     * @param date new expense date
     */
    public void setDate(LocalDate date) {
        this.date = date;
    }
    /**
     * Returns the category of the expense.
     *
     * @return expense category
     */
    public String getCategory() {
        return Category;
    }
    /**
     * Updates the expense category.
     *
     * @param category new expense category
     */
    public void setCategory(String category) {
        Category = category;
    }
    /**
     * Returns the description of the expense.
     *
     * @return expense description
     */
    public String getDescription() {
        return Description;
    }
    /**
     * Updates the expense description.
     *
     * @param description new expense description
     */
    public void setDescription(String description) {
        Description = description;
    }
    /**
     * Returns the monetary amount of the expense.
     *
     * @return expense amount
     */
    public Double getAmount() {
        return Amount;
    }
    /**
     * Updates the monetary amount of the expense.
     *
     * @param amount new expense amount
     */
    public void setAmount(Double amount) {
        Amount = amount;
    }
    /**
     * Returns the payment method used for the expense.
     *
     * @return payment method
     */
    public String getPayment_Method() {
        return Payment_Method;
    }
    /**
     * Updates the payment method of the expense.
     *
     * @param payment_Method new payment method
     */
    public void setPayment_Method(String payment_Method) {
        Payment_Method = payment_Method;
    }
    /**
     * Returns the additional notes associated with the expense.
     *
     * @return expense notes
     */
    public String getNotes() {
        return Notes;
    }
    /**
     * Returns the next available expense ID.
     *
     * @return next expense ID
     */
    public static int getNextID() {
        return nextID;
    }
    /**
     * Updates the next available expense ID.
     *
     * @param nextID new next expense ID
     */
    public static void setNextID(int nextID) {
        Expense.nextID = nextID;
    }
    /**
     * Updates the additional notes associated with the expense.
     *
     * @param notes new expense notes
     */
    public void setNotes(String notes) {
        Notes = notes;
    }

    /**
     * Converts the expense information into a comma-separated string
     * suitable for CSV storage.
     *
     * @return comma-separated expense information
     */
// a toString following csv
    @Override
    public String toString() {
        return getDate() + "," + getCategory() + "," + getDescription() + "," +
                getAmount() + "," + getPayment_Method() + "," + getNotes();
    }












}
