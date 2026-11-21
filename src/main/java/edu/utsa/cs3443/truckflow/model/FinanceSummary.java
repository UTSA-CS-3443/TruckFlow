package edu.utsa.cs3443.truckflow.model;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * FinanceSummary is a read-only snapshot of the business's money for one date
 * range. It combines the three kinds of records (revenue, expenses and fuel)
 * into the numbers the dashboard needs: overall totals, one row per month and
 * a spending breakdown by category.
 * <p>
 * Net revenue is calculated as: gross revenue - expenses - fuel.
 * Fuel is kept separate from the other expenses so the dashboard can show it
 * on its own, but it is always counted as part of the total money spent.
 * <p>
 * This class contains no JavaFX code, so it can be tested on its own.
 */
public class FinanceSummary {

    /** One line of the "net revenue by month" table. */
    public static class MonthRow {
        private final YearMonth month;
        private double gross;
        private double expenses;
        private double fuel;

        /**
         * Creates a month row.
         *
         * @param month the month this row describes, or null for the TOTAL row
         */
        public MonthRow(YearMonth month) {
            this.month = month;
        }

        /** @return the month, or null if this is the TOTAL row */
        public YearMonth getMonth() { return month; }

        /** @return true if this row is the TOTAL row */
        public boolean isTotal() { return month == null; }

        /** @return gross revenue for the month */
        public double getGross() { return gross; }

        /** @return non-fuel expenses for the month */
        public double getExpenses() { return expenses; }

        /** @return fuel cost for the month */
        public double getFuel() { return fuel; }

        /** @return net revenue: gross - expenses - fuel */
        public double getNet() { return gross - expenses - fuel; }

        /** @return net revenue as a percentage of gross (0 when there is no revenue) */
        public double getMargin() { return gross <= 0 ? 0 : getNet() / gross * 100.0; }
    }

    private final LocalDate from;
    private final LocalDate to;
    private double grossRevenue;
    private double unpaidRevenue;
    private double operatingExpenses;
    private double fuelCost;
    private double fuelGallons;
    private int loadCount;
    private int deadheadMiles;
    private final List<MonthRow> months = new ArrayList<>();
    private final MonthRow total = new MonthRow(null);
    private final Map<String, Double> expenseByCategory = new LinkedHashMap<>();

    /**
     * Builds a summary of the given records for a date range.
     *
     * @param revenue  all revenue records
     * @param expenses all (non-fuel) expense records
     * @param fuel     all fuel purchases
     * @param from     first day to include, or null for no start limit
     * @param to       last day to include, or null for no end limit
     */
    public FinanceSummary(List<Revenue> revenue, List<Expense> expenses, List<Fuel> fuel,
                          LocalDate from, LocalDate to) {
        this.from = from;
        this.to = to;
        TreeMap<YearMonth, MonthRow> byMonth = new TreeMap<>();
        Map<String, Double> categoryTotals = new TreeMap<>();
        Map<String, String> categoryNames = new TreeMap<>();

        for (Revenue r : revenue) {
            if (!inRange(r.getDate())) continue;
            double amount = r.getAmount_paid();
            row(byMonth, r.getDate()).gross += amount;
            grossRevenue += amount;
            loadCount++;
            deadheadMiles += r.getDeadheadMiles();
            if (!Boolean.TRUE.equals(r.getPayment_status())) unpaidRevenue += amount;
        }
        for (Expense e : expenses) {
            if (!inRange(e.getDate())) continue;
            double amount = e.getAmount();
            row(byMonth, e.getDate()).expenses += amount;
            operatingExpenses += amount;
            String name = categoryLabel(e.getCategory());
            String key = name.toLowerCase(Locale.ROOT);
            categoryNames.putIfAbsent(key, name);
            categoryTotals.merge(key, amount, Double::sum);
        }
        for (Fuel f : fuel) {
            if (!inRange(f.getDate())) continue;
            row(byMonth, f.getDate()).fuel += f.getTotalCost();
            fuelCost += f.getTotalCost();
            fuelGallons += f.getTotalGallons();
        }

        months.addAll(byMonth.values());
        total.gross = grossRevenue;
        total.expenses = operatingExpenses;
        total.fuel = fuelCost;

        // Fuel always comes first in the breakdown, then categories from largest to smallest.
        if (fuelCost > 0) expenseByCategory.put("Fuel", fuelCost);
        categoryTotals.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .forEach(en -> expenseByCategory.merge(categoryNames.get(en.getKey()), en.getValue(), Double::sum));
    }

    private MonthRow row(TreeMap<YearMonth, MonthRow> byMonth, LocalDate date) {
        return byMonth.computeIfAbsent(YearMonth.from(date), MonthRow::new);
    }

    private boolean inRange(LocalDate date) {
        if (date == null) return false;
        if (from != null && date.isBefore(from)) return false;
        return to == null || !date.isAfter(to);
    }

    /** Cleans up a category name so "washout", "Washout " and "WASHOUT" are one category. */
    static String categoryLabel(String raw) {
        String s = raw == null ? "" : raw.trim();
        if (s.isEmpty()) return "Uncategorized";
        return s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1).toLowerCase(Locale.ROOT);
    }

    /** @return the first day included, or null */
    public LocalDate getFrom() { return from; }

    /** @return the last day included, or null */
    public LocalDate getTo() { return to; }

    /** @return gross revenue (every load paid or not) */
    public double getGrossRevenue() { return grossRevenue; }

    /** @return the part of gross revenue that is not marked paid yet */
    public double getUnpaidRevenue() { return unpaidRevenue; }

    /** @return expenses other than fuel */
    public double getOperatingExpenses() { return operatingExpenses; }

    /** @return total fuel cost */
    public double getFuelCost() { return fuelCost; }

    /** @return operating expenses + fuel */
    public double getTotalExpenses() { return operatingExpenses + fuelCost; }

    /** @return gross revenue minus all expenses and fuel */
    public double getNetRevenue() { return grossRevenue - getTotalExpenses(); }

    /** @return net revenue as a percentage of gross revenue */
    public double getMargin() { return grossRevenue <= 0 ? 0 : getNetRevenue() / grossRevenue * 100.0; }

    /** @return total gallons of fuel bought */
    public double getFuelGallons() { return fuelGallons; }

    /** @return average price paid per gallon (0 if there is no fuel) */
    public double getAveragePricePerGallon() { return fuelGallons <= 0 ? 0 : fuelCost / fuelGallons; }

    /** @return number of revenue records (loads) */
    public int getLoadCount() { return loadCount; }

    /** @return total deadhead miles */
    public int getDeadheadMiles() { return deadheadMiles; }

    /** @return the monthly rows, oldest month first (no TOTAL row) */
    public List<MonthRow> getMonths() { return months; }

    /** @return the TOTAL row */
    public MonthRow getTotal() { return total; }

    /** @return spending by category: Fuel first, then the rest largest to smallest */
    public Map<String, Double> getExpenseByCategory() { return expenseByCategory; }
}
