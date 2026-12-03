package edu.utsa.cs3443.truckflow.model;



import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;
/**
 * Manages the application's financial data, including expenses,
 * revenue, and fuel records.
 * Provides methods to load records from CSV files, store them
 * in ArrayLists, and save updated information back to the files.
 *
 * @author Daniel Barboza, Tyler Johnson and Elijah Jones
 */
public class dataManager {
    // attribute an arrayList
    private ArrayList<Expense> expense = new ArrayList<>();
    private ArrayList<Revenue> revenue = new ArrayList<>();
    private ArrayList<Fuel> fuel = new ArrayList<>();
    private int skippedFuelRows = 0;

    /**
     * Constructs a dataManager with empty lists for expenses,
     * revenue, and fuel records.
     */
    // defauly constructor
    public dataManager() {
        this.expense = new ArrayList<Expense>();
        this.revenue = new ArrayList<Revenue>();
        this.fuel = new ArrayList<Fuel>();
    }
    /**
     * Returns the list of expense records.
     *
     * @return ArrayList containing expense records
     */
    // getters and setters
    public ArrayList<Expense> getExpense() {
        return expense;
    }
    /**
     * Replaces the current expense list.
     *
     * @param expense new list of expense records
     */
    public void setExpense(ArrayList<Expense> expense) {
        this.expense = expense;
    }


    /**
     * Returns the list of revenue records.
     *
     * @return ArrayList containing revenue records
     */
    // generate getters and setters for the arraylist
    public ArrayList<Revenue> getRevenue() {
        return revenue;
    }
    /**
     * Replaces the current revenue list.
     *
     * @param revenue new list of revenue records
     */
    public void setRevenue(ArrayList<Revenue> revenue) {
        this.revenue = revenue;
    }
    /**
     * Returns the list of fuel records.
     *
     * @return ArrayList containing fuel records
     */
    public ArrayList<Fuel> getFuel() {
        return fuel;
    }
    /**
     * Loads expense records from Data/Expenses.csv.
     * Reads the CSV file, skips the header and invalid rows,
     * creates Expense objects, and adds them to the expense list.
     * Resets expense IDs based on the loaded records.
     *
     * @throws IOException if the expense file cannot be accessed
     */
    public  void loadExpenses() throws IOException {

        // // reads data from text files and adds a new expense object for each aid ship found in the file must throw a expection related to I/o
        // create a while loop that reads text files and adds an AidShip object for eacj ship found in the file
        // 1. make a file reader
        // 2. adds an expense object to array and then throws an error exception
      expense.clear(); // clear the expense arraylist everytime it is called to prevent duplicates in the view table
        File file = new File("Data/Expenses.csv");
        Scanner scan = new Scanner(file);
        if (scan.hasNextLine()) {
            scan.nextLine(); // Skip header
        }
        int expenseid =0;
        Expense.setNextID(1);
        while (scan.hasNextLine()) {
            String line = scan.nextLine();
            String[] expenseData = line.split(",", -1);
            if (line.trim().isEmpty()) {
                continue;
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            // add a if statement to check if no column is empty
            if (expenseData.length < 6 || expenseData[0].trim().isEmpty()) {
                continue;
            }
            Expense newExpense = new Expense(
                    ++expenseid,
                    LocalDate.parse(expenseData[0], formatter), // Date
                    expenseData[1],                             // Category
                    expenseData[2],                             // Description
                    Double.parseDouble(expenseData[3]),         // Amount
                    expenseData[4],                             // Payment Method
                    expenseData[5]                              // Notes
            );

            expense.add(newExpense);
        }

        scan.close();
        Expense.setNextID(expenseid + 1);
    }
    /**
     * Loads revenue records from Data/Revenue.csv.
     * Reads the CSV file, skips the header and invalid rows,
     * creates Revenue objects, and adds them to the revenue list.
     * Resets the revenue ID counter before loading records.
     *
     * @throws IOException if the revenue file cannot be accessed
     */
    public  void loadRevenue() throws IOException {

        // // reads data from text files and adds a new expense object for each aid ship found in the file must throw a expection related to I/o
        // create a while loop that reads text files and adds an AidShip object for eacj ship found in the file
        // 1. make a file reader
        // 2. adds an expense object to array and then throws an error exception
        revenue.clear(); // clear the expense arraylist everytime it is called to prevent duplicates in the view table
        Revenue.setNextID(1);
        File file = new File("Data/Revenue.csv");
        Scanner scan = new Scanner(file);
        if (scan.hasNextLine()) {
            scan.nextLine(); // Skip header
        }
        while (scan.hasNextLine()) {
            String line = scan.nextLine();
            String[] revenueData = line.split(",", -1);
            if (line.trim().isEmpty()) {
                continue;
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            // add a if statement to check if no column is empty
            if (revenueData.length < 6 || revenueData[0].trim().isEmpty()) {
                continue;
            }
            Revenue newRevenue = new Revenue(
                    LocalDate.parse(revenueData[0], formatter), // Date
                    revenueData[1],                             // Broker_name
                    Double.parseDouble(revenueData[2]),         // Amount_paid
                    Integer.parseInt(revenueData[3]),           // DeadheadMiles
                    Boolean.parseBoolean(revenueData[4]),       // Payment_status
                    Double.parseDouble(revenueData[5])          // Price_per_mile
            );

            revenue.add(newRevenue);
        }

        scan.close();
    }
    /**
     * Loads fuel purchase records from Data/Fuel.csv.
     * Skips the CSV header and malformed records while keeping
     * track of the number of skipped rows.
     * Assigns IDs to successfully loaded fuel records.
     *
     * @throws IOException if the fuel file cannot be found or accessed
     */
    /** Loads fuel purchases from Data/Fuel.csv. Invalid rows are skipped. */
    public void loadFuel() throws IOException {
        fuel.clear();
        skippedFuelRows = 0;
        File file = new File("Data/Fuel.csv");
        if (!file.exists()) {
            throw new IOException("Data/Fuel.csv was not found.");
        }
        try (Scanner scan = new Scanner(file)) {
            if (scan.hasNextLine()) scan.nextLine(); // Skip CSV header.
            int nextId = 1;
            while (scan.hasNextLine()) {
                String line = scan.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] fields = line.split(",", -1);
                if (fields.length < 5) {
                    skippedFuelRows++;
                    continue;
                }
                try {
                    Fuel record = new Fuel(
                            LocalDate.parse(fields[0].trim()),
                            Double.parseDouble(fields[1].trim()),
                            fields[2].trim(),
                            Double.parseDouble(fields[3].trim()),
                            Double.parseDouble(fields[4].trim()));
                    record.setFuelId(nextId++);
                    fuel.add(record);
                } catch (RuntimeException ex) {
                    skippedFuelRows++;
                }
            }
            Fuel.setNextID(nextId);
        }
    }
    /**
     * Returns the number of malformed fuel records skipped
     * during the most recent fuel data loading operation.
     *
     * @return number of skipped fuel rows
     */
    /** Returns the number of malformed fuel rows skipped by the last load. */
    public int getSkippedFuelRows() {
        return skippedFuelRows;
    }
    /**
     * Saves all current fuel records to Data/Fuel.csv.
     * Creates the Data directory if it does not already exist,
     * writes the CSV header, and saves each fuel record.
     *
     * @throws IOException if the directory or fuel file
     *                     cannot be created or written
     */
    /** Saves all current fuel records to Data/Fuel.csv. */
    public void saveFuelData() throws IOException {
        File file = new File("Data/Fuel.csv");
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Could not create the Data folder.");
        }
        try (FileWriter out = new FileWriter(file)) {
            out.write("Date,PricePerGallon,FuelStationName,TotalGallons,TotalCost\n");
            for (Fuel record : fuel) {
                out.write(record.toString());
                out.write("\n");
            }
        }
    }


    /**
     * Saves all current expense records to Data/Expenses.csv.
     * Writes the CSV header followed by each expense record
     * currently stored in the expense list.
     *
     * @throws IOException if an error occurs while writing
     *                     the expense data file
     */
    public void saveDataToFile() throws IOException {
        // first make method retreive aidship object information by looping through the array
        // create instance of fileWriter
        FileWriter out = new FileWriter("Data/Expenses.csv");
        out.write("Date,Category,Description,Amount,Payment Method,Notes\n");
        for(int i = 0; i<expense.size();i++){
            Expense currentExpense  = expense.get(i);
            // outfile
            out.write(currentExpense .toString() +"\n");
        }
        out.close();
    }

    /**
     * Saves all current revenue records to Data/Revenue.csv.
     * Writes the CSV header followed by each revenue record
     * currently stored in the revenue list.
     *
     * @throws IOException if an error occurs while writing
     *                     the revenue data file
     */
    public void saveRevenueData() throws IOException {
        // first make method retreive aidship object information by looping through the array
        // create instance of fileWriter
        FileWriter out = new FileWriter("Data/Revenue.csv");
        out.write("Date,BrokerName,AmountPaid,DeadheadMiles,PaymentStatus,PricePerMile\n");
        for(int i = 0; i<revenue.size();i++){
            Revenue currentRevenue  = revenue.get(i);
            // outfile
            out.write(currentRevenue.toString() +"\n");
        }
        out.close();
    }

}
