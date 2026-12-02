package edu.utsa.cs3443.truckflow.model;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
/**
 * Manages expense records in the TruckFlow application.
 * Provides functionality to add, find, update, delete, calculate,
 * and filter expenses.
 *
 * @author Daniel Barboza
 */
public class ExpenseManager {
    private ArrayList<Expense> expense;
    private dataManager dataManager;
    /**
     * Constructs an ExpenseManager with the provided data manager
     * and list of expense records.
     *
     * @param dataManager manager responsible for saving expense data
     * @param expense list of existing expenses
     */
    public ExpenseManager(dataManager dataManager, ArrayList<Expense> expense) {
        this.dataManager = dataManager;
        this.expense = expense;
    }

    /**
     * Adds a new expense to the expense list and saves the updated
     * information to the data file.
     *
     * @param expenses expense record to add
     * @throws IOException if an error occurs while saving the data
     */
    public void addExpense(Expense expenses) throws IOException { // add expenses to the array List
        expense.add(expenses);
        dataManager.saveDataToFile();

    }
    /**
     * Searches for an expense using its unique ID.
     *
     * @param expenseId ID of the expense to find
     * @return matching expense if found, or null if no match exists
     */
    public Expense findExpenseID(int expenseId) { // finds expenseID from the array

        // create for loop to loop and linerarly search the array for the registeration number
        for(Expense Id:expense){
            // if statement to check if found if not return null
            if(Id.getExpenseId()==expenseId) {
                return Id;
            }
        }
        return null;
    }
    /**
     * Deletes an expense from the list using its unique ID.
     * Saves the updated expense information after deletion.
     *
     * @param expense ID of the expense to delete
     * @return true if the expense was successfully deleted,
     *         false if the expense was not found
     * @throws IOException if an error occurs while saving the data
     */
    // delete expense
    public boolean deleteExpense(int expense)throws IOException{
        for(int i = 0; i< this.expense.size();i++){
            // search through array by expenseID number
            if(this.expense.get(i).getExpenseId()== expense){
                this.expense.remove(i); // seraches for a object when found it removes it
                dataManager.saveDataToFile(); // call the save method so that it saves the new information to file
                return true;

            }
        }
        return false;
    }
    /**
     * Updates an existing expense with new information.
     * If saving fails or an illegal argument is provided,
     * the original expense information is restored.
     *
     * @param expense expense record to update
     * @param date new date of the expense
     * @param category new expense category
     * @param description new expense description
     * @param Amount new monetary amount
     * @param payment_Method new payment method
     * @param Notes new additional notes
     * @return true if the expense was successfully updated
     * @throws IOException if an error occurs while saving the data
     * @throws IllegalArgumentException if an invalid argument is provided
     */
    public boolean updateExpense(Expense expense,LocalDate date,String category,String description,double Amount,String payment_Method,
                              String Notes)throws  IOException{


        LocalDate olddata = expense.getDate();
        String oldCategory = expense.getCategory();
        String oldDescription = expense.getDescription();
        double oldAmount = expense.getAmount();
        String oldpaymentMethod = expense.getPayment_Method();
        String oldNotes = expense.getNotes();
        try{
            expense.setDate(date);
            expense.setCategory(category);
            expense.setDescription(description);
            expense.setAmount(Amount);
            expense.setPayment_Method(payment_Method);
            expense.setNotes(Notes);

            dataManager.saveDataToFile();
            return true;
        }catch (IllegalArgumentException | IOException e){
            expense.setDate(olddata);
            expense.setCategory(oldCategory);
            expense.setDescription(oldDescription);
            expense.setAmount(oldAmount);
            expense.setPayment_Method(oldpaymentMethod);
            expense.setNotes(oldNotes);
            throw e;
        }

    }
    /**
     * Calculates the combined monetary amount of all expenses.
     *
     * @return total cost of all expenses
     */
    public double addExpensesCost(){
        double total =0;
        for(Expense expenses: expense){
            total += expenses.getAmount();
        }
        return total;

    }
    /**
     * Filters expenses to find records within the specified date range.
     * Both the starting and ending dates are included in the search.
     *
     * @param datepicker1 starting date of the range
     * @param datepicker2 ending date of the range
     * @return list of expenses occurring within the specified date range
     */
    //filter by date range methods
    public ArrayList<Expense> filterByDateRange(LocalDate datepicker1, LocalDate datepicker2){                                            // look into fixing the type of method it calls because its going to print alot
        // filter by date range
        ArrayList<Expense> foundExpenses = new ArrayList<>();
        for (Expense date : this.expense) {
            if (!date.getDate().isBefore(datepicker1) && !date.getDate().isAfter(datepicker2)) {
                // Print the matching expense here
                foundExpenses.add(date);
            }
        }
        return foundExpenses;
    }
    /**
     * Searches for the first expense matching the specified category.
     * The comparison ignores uppercase and lowercase differences.
     *
     * @param categoryInput category name to search for
     * @return first matching expense, or null if no match exists
     */
    public Expense filterByCategory(String categoryInput)throws IOException{        // look into fixing the type of method it calls because its going to print alot
        for(int i = 0; i< this.expense.size();i++){
            // search through array by expenseID number
            if (this.expense.get(i).getCategory().equalsIgnoreCase(categoryInput)){
                return this.expense.get(i);
            }
        }
        return null;
    }
}
