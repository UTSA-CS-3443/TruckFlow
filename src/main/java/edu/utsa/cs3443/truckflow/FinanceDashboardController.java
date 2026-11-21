package edu.utsa.cs3443.truckflow;

import edu.utsa.cs3443.truckflow.model.Expense;
import edu.utsa.cs3443.truckflow.model.ExpenseManager;
import edu.utsa.cs3443.truckflow.model.FinanceSummary;
import edu.utsa.cs3443.truckflow.model.FinanceSummary.MonthRow;
import edu.utsa.cs3443.truckflow.model.Fuel;
import edu.utsa.cs3443.truckflow.model.FuelManager;
import edu.utsa.cs3443.truckflow.model.Revenue;
import edu.utsa.cs3443.truckflow.model.RevenueManager;
import edu.utsa.cs3443.truckflow.model.dataManager;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

/**
 * Controller for the single TruckFlow screen (layout/FinanceDashboard.fxml).
 * <p>
 * It replaces the separate revenue, expense and fuel dashboards with one page:
 * four cards (Gross Revenue - Expenses - Fuel = Net Revenue), two bar charts,
 * a "net revenue by month" table whose Gross / Expenses / Fuel amounts can be
 * clicked to open the records behind them, and a Revenue / Expenses / Fuel
 * tabbed panel with search, add, edit and delete.
 * <p>
 * All colors are set here in Java (no style sheet). The arithmetic lives in
 * {@link FinanceSummary}; saving and loading still go through the existing
 * managers and {@link dataManager}.
 */
public class FinanceDashboardController {

    /** The three kinds of record the user can drill into. */
    private enum Kind { REVENUE, EXPENSES, FUEL }

    private static final String IMAGES = "/edu/utsa/cs3443/truckflow/images/";
    private static final NumberFormat MONEY = NumberFormat.getCurrencyInstance(Locale.US);
    private static final DateTimeFormatter MONTH_LONG = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US);
    private static final DateTimeFormatter MONTH_SHORT = DateTimeFormatter.ofPattern("MMM yyyy", Locale.US);
    private static final String[] PERIODS = {"All time", "This month", "Last 30 days", "Last 90 days", "This year"};

    private static final Color GREEN = Color.web("#2e9e5b");
    private static final Color RED = Color.web("#d64550");
    private static final Color AMBER = Color.web("#f0a030");
    private static final Color BLUE = Color.web("#1f6fd0");
    private static final Color TEXT_GREEN = Color.web("#17803d");
    private static final Color TEXT_RED = Color.web("#b3202e");
    private static final Color GRAY = Color.web("#6b7280");

    // ---- data (same managers the old screens used) ----
    private Stage stage;
    private final dataManager data = new dataManager();
    private final ExpenseManager expenseManager = new ExpenseManager(data, data.getExpense());
    private final RevenueManager revenueManager =
            new RevenueManager(data, data.getRevenue(), data.getExpense(), data.getFuel());
    private final FuelManager fuelManager = new FuelManager(data, data.getFuel());
    private FinanceSummary summary;
    private boolean ready = false;

    // ---- filters ----
    private LocalDate periodFrom;
    private YearMonth monthFilter;
    private final String[] searchText = {"", "", ""};

    // ---- widgets from FinanceDashboard.fxml ----
    @FXML private BorderPane root;
    @FXML private HBox topBar;
    @FXML private HBox statusBar;
    @FXML private Label subtitle;
    @FXML private ComboBox<String> periodBox;
    @FXML private VBox grossCard;
    @FXML private VBox expenseCard;
    @FXML private VBox fuelCard;
    @FXML private VBox netCard;
    @FXML private Label grossValue;
    @FXML private Label expenseValue;
    @FXML private Label fuelValue;
    @FXML private Label netValue;
    @FXML private Label grossSub;
    @FXML private Label expenseSub;
    @FXML private Label fuelSub;
    @FXML private Label netSub;
    @FXML private VBox barPanel;
    @FXML private VBox netPanel;
    @FXML private VBox summaryPanel;
    @FXML private VBox detailPanel;
    @FXML private BarChart<String, Number> barChart;
    @FXML private BarChart<String, Number> netChart;
    @FXML private HBox barLegend;
    @FXML private TableView<MonthRow> summaryTable;
    @FXML private Label filterLabel;
    @FXML private Button clearFilterButton;
    @FXML private TabPane tabs;
    @FXML private TextField revenueSearch;
    @FXML private TextField expenseSearch;
    @FXML private TextField fuelSearch;
    @FXML private TableView<Revenue> revenueTable;
    @FXML private TableView<Expense> expenseTable;
    @FXML private TableView<Fuel> fuelTable;
    @FXML private Label revenueFooter;
    @FXML private Label expenseFooter;
    @FXML private Label fuelFooter;
    @FXML private Label statusLabel;
    @FXML private Label dataPathLabel;

    private Counter grossCounter;
    private Counter expenseCounter;
    private Counter fuelCounter;
    private Counter netCounter;

    private final ObservableList<Revenue> revenueItems = FXCollections.observableArrayList();
    private final ObservableList<Expense> expenseItems = FXCollections.observableArrayList();
    private final ObservableList<Fuel> fuelItems = FXCollections.observableArrayList();
    private final FilteredList<Revenue> revenueFiltered = new FilteredList<>(revenueItems);
    private final FilteredList<Expense> expenseFiltered = new FilteredList<>(expenseItems);
    private final FilteredList<Fuel> fuelFiltered = new FilteredList<>(fuelItems);

    /**
     * Loads the dashboard screen into the given window.
     *
     * @param stage the application window
     * @throws IOException if the FXML file cannot be loaded
     */
    public static void show(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                FinanceDashboardController.class.getResource("/edu/utsa/cs3443/truckflow/layout/FinanceDashboard.fxml"));
        Scene scene = new Scene(loader.load(), 1600, 914);
        FinanceDashboardController controller = loader.getController();
        controller.start(stage);
        stage.setScene(scene);
        stage.setTitle("TruckFlow - Finance Dashboard");
    }

    private void start(Stage stage) {
        this.stage = stage;
        reloadFromDisk();
        ready = true;
        refreshAll();
    }

    /** Called by the FXML loader. Sets up colors, columns and listeners. */
    @FXML
    public void initialize() {
        root.setBackground(fill(Color.web("#eef1f6"), 0));
        topBar.setBackground(fill(Color.WHITE, 0));
        statusBar.setBackground(fill(Color.WHITE, 0));
        card(grossCard, Color.web("#e7f6ed"), GREEN);
        card(expenseCard, Color.web("#fdecee"), RED);
        card(fuelCard, Color.web("#fff4e0"), AMBER);
        card(netCard, Color.web("#e6f0fc"), BLUE);
        for (VBox c : new VBox[]{grossCard, expenseCard, fuelCard, netCard}) c.setCursor(Cursor.HAND);
        for (VBox p : new VBox[]{barPanel, netPanel, summaryPanel, detailPanel}) card(p, Color.WHITE, Color.web("#d5dbe6"));
        grossValue.setTextFill(TEXT_GREEN);
        expenseValue.setTextFill(TEXT_RED);
        fuelValue.setTextFill(Color.web("#b06a00"));
        grossCounter = new Counter(grossValue);
        expenseCounter = new Counter(expenseValue);
        fuelCounter = new Counter(fuelValue);
        netCounter = new Counter(netValue);
        subtitle.setTextFill(GRAY);
        dataPathLabel.setText("Data folder: " + new File("Data").getAbsolutePath());
        dataPathLabel.setTextFill(GRAY);

        periodBox.getItems().addAll(PERIODS);
        periodBox.setValue(PERIODS[0]);

        setupBarChart(barChart);
        setupBarChart(netChart);
        barLegend.getChildren().addAll(legendItem("Revenue", GREEN), legendItem("Expenses", RED), legendItem("Fuel", AMBER));

        configureSummaryTable();
        configureRevenueTable();
        configureExpenseTable();
        configureFuelTable();
        revenueSearch.textProperty().addListener((obs, old, now) -> searchChanged(Kind.REVENUE, now));
        expenseSearch.textProperty().addListener((obs, old, now) -> searchChanged(Kind.EXPENSES, now));
        fuelSearch.textProperty().addListener((obs, old, now) -> searchChanged(Kind.FUEL, now));
        updateFilterLabel();
    }

    // =====================================================================
    //  Small look-and-feel helpers (plain JavaFX, no CSS)
    // =====================================================================

    private static Background fill(Color color, double radius) {
        return new Background(new BackgroundFill(color, new CornerRadii(radius), Insets.EMPTY));
    }

    private static void card(Region region, Color fillColor, Color edge) {
        region.setBackground(fill(fillColor, 12));
        region.setBorder(new Border(new BorderStroke(edge, BorderStrokeStyle.SOLID, new CornerRadii(12), new BorderWidths(2))));
    }

    private static HBox legendItem(String name, Color color) {
        HBox box = new HBox(6, new Rectangle(14, 14, color), new Label(name));
        box.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        return box;
    }

    private static ImageView icon(String file, double height) {
        ImageView view = new ImageView(new Image(FinanceDashboardController.class.getResource(IMAGES + file).toExternalForm()));
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        return view;
    }

    private void setupBarChart(BarChart<String, Number> chart) {
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        ((NumberAxis) chart.getYAxis()).setTickLabelFormatter(new StringConverter<Number>() {
            @Override
            public String toString(Number n) {
                return compact(n.doubleValue());
            }

            @Override
            public Number fromString(String s) {
                return null;
            }
        });
    }

    // =====================================================================
    //  Tables
    // =====================================================================

    private void configureSummaryTable() {
        summaryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        summaryTable.setPlaceholder(new Label("No records in this period."));

        TableColumn<MonthRow, String> monthCol = new TableColumn<>("Month");
        monthCol.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<String>(
                cd.getValue().isTotal() ? "TOTAL" : cd.getValue().getMonth().format(MONTH_LONG)));
        monthCol.setSortable(false);
        monthCol.setCellFactory(c -> new TableCell<MonthRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                MonthRow row = getTableRow() == null ? null : getTableRow().getItem();
                setFont(row != null && row.isTotal() ? Font.font(null, FontWeight.BOLD, 13) : Font.getDefault());
            }
        });

        TableColumn<MonthRow, Number> margin = new TableColumn<>("Margin");
        margin.setSortable(false);
        margin.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<Number>(cd.getValue().getMargin()));
        margin.setCellFactory(c -> new TableCell<MonthRow, Number>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    return;
                }
                MonthRow row = getTableRow() == null ? null : getTableRow().getItem();
                boolean none = row != null && row.getGross() <= 0;
                setText(none ? "-" : String.format(Locale.US, "%.1f%%", item.doubleValue()));
                setTextFill(none ? GRAY : (item.doubleValue() >= 0 ? TEXT_GREEN : TEXT_RED));
                setFont(row != null && row.isTotal() ? Font.font(null, FontWeight.BOLD, 13) : Font.getDefault());
            }
        });

        summaryTable.getColumns().add(monthCol);
        summaryTable.getColumns().add(summaryMoneyColumn("Gross revenue", MonthRow::getGross, Kind.REVENUE, false));
        summaryTable.getColumns().add(summaryMoneyColumn("Expenses", MonthRow::getExpenses, Kind.EXPENSES, false));
        summaryTable.getColumns().add(summaryMoneyColumn("Fuel", MonthRow::getFuel, Kind.FUEL, false));
        summaryTable.getColumns().add(summaryMoneyColumn("Net", MonthRow::getNet, null, true));
        summaryTable.getColumns().add(margin);

        summaryTable.setRowFactory(tv -> new TableRow<MonthRow>() {
            @Override
            protected void updateItem(MonthRow item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null && item.isTotal()) {
                    setBackground(fill(Color.web("#dde8f7"), 0));
                } else {
                    setBackground(null);
                }
            }
        });
    }

    private TableColumn<MonthRow, Number> summaryMoneyColumn(String title, ToDoubleFunction<MonthRow> getter,
                                                            Kind drillKind, boolean colorSign) {
        TableColumn<MonthRow, Number> col = new TableColumn<>(title);
        col.setSortable(false);
        col.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<Number>(getter.applyAsDouble(cd.getValue())));
        col.setCellFactory(c -> {
            TableCell<MonthRow, Number> cell = new TableCell<MonthRow, Number>() {
                @Override
                protected void updateItem(Number item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setTooltip(null);
                        return;
                    }
                    double v = item.doubleValue();
                    MonthRow row = getTableRow() == null ? null : getTableRow().getItem();
                    setText(v == 0 && !colorSign ? "-" : money(v));
                    boolean link = drillKind != null && v != 0;
                    setUnderline(link);
                    setCursor(link ? Cursor.HAND : Cursor.DEFAULT);
                    setTooltip(link ? new Tooltip("Open the " + drillKind.name().toLowerCase(Locale.ROOT) + " records") : null);
                    if (colorSign) {
                        setTextFill(v >= 0 ? TEXT_GREEN : TEXT_RED);
                    } else {
                        setTextFill(link ? BLUE : Color.BLACK);
                    }
                    setFont(row != null && row.isTotal() ? Font.font(null, FontWeight.BOLD, 13) : Font.getDefault());
                }
            };
            if (drillKind != null) {
                cell.setOnMouseClicked(e -> {
                    MonthRow row = cell.getTableRow() == null ? null : cell.getTableRow().getItem();
                    if (!cell.isEmpty() && row != null) drill(drillKind, row.getMonth());
                });
            }
            return cell;
        });
        return col;
    }

    private void configureRevenueTable() {
        TableColumn<Revenue, LocalDate> date = column("Date", Revenue::getDate);
        TableColumn<Revenue, String> broker = column("Broker", Revenue::getBroker_name);
        TableColumn<Revenue, Double> amount = column("Amount", Revenue::getAmount_paid);
        amount.setCellFactory(c -> moneyCell());
        TableColumn<Revenue, Integer> miles = column("Deadhead mi", Revenue::getDeadheadMiles);
        TableColumn<Revenue, Double> perMile = column("$ / mile", Revenue::getPrice_per_mile);
        perMile.setCellFactory(c -> moneyCell());
        TableColumn<Revenue, String> status = column("Status",
                r -> Boolean.TRUE.equals(r.getPayment_status()) ? "Paid" : "Unpaid");
        status.setCellFactory(c -> new TableCell<Revenue, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                if (!empty && item != null) setTextFill("Paid".equals(item) ? TEXT_GREEN : TEXT_RED);
            }
        });
        revenueTable.getColumns().add(date);
        revenueTable.getColumns().add(broker);
        revenueTable.getColumns().add(amount);
        revenueTable.getColumns().add(miles);
        revenueTable.getColumns().add(perMile);
        revenueTable.getColumns().add(status);
        wireTable(revenueTable, revenueFiltered, date, "No revenue records for this selection.");
        revenueTable.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) onEditRevenue();
        });
    }

    private void configureExpenseTable() {
        TableColumn<Expense, LocalDate> date = column("Date", Expense::getDate);
        TableColumn<Expense, String> category = column("Category", Expense::getCategory);
        TableColumn<Expense, String> description = column("Description", Expense::getDescription);
        TableColumn<Expense, Double> amount = column("Amount", Expense::getAmount);
        amount.setCellFactory(c -> moneyCell());
        TableColumn<Expense, String> method = column("Paid with", Expense::getPayment_Method);
        TableColumn<Expense, String> notes = column("Notes", Expense::getNotes);
        expenseTable.getColumns().add(date);
        expenseTable.getColumns().add(category);
        expenseTable.getColumns().add(description);
        expenseTable.getColumns().add(amount);
        expenseTable.getColumns().add(method);
        expenseTable.getColumns().add(notes);
        wireTable(expenseTable, expenseFiltered, date, "No expense records for this selection.");
        expenseTable.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) onEditExpense();
        });
    }

    private void configureFuelTable() {
        TableColumn<Fuel, LocalDate> date = column("Date", Fuel::getDate);
        TableColumn<Fuel, String> station = column("Station", Fuel::getFuelStationName);
        TableColumn<Fuel, Double> price = column("$ / gallon", Fuel::getPricePerGallon);
        price.setCellFactory(c -> new TableCell<Fuel, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format(Locale.US, "$%.3f", item));
            }
        });
        TableColumn<Fuel, Double> gallons = column("Gallons", Fuel::getTotalGallons);
        gallons.setCellFactory(c -> new TableCell<Fuel, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format(Locale.US, "%,.1f", item));
            }
        });
        TableColumn<Fuel, Double> total = column("Total", Fuel::getTotalCost);
        total.setCellFactory(c -> moneyCell());
        fuelTable.getColumns().add(date);
        fuelTable.getColumns().add(station);
        fuelTable.getColumns().add(price);
        fuelTable.getColumns().add(gallons);
        fuelTable.getColumns().add(total);
        wireTable(fuelTable, fuelFiltered, date, "No fuel purchases for this selection.");
        fuelTable.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) onEditFuel();
        });
    }

    /** Creates a sortable table column that reads one value from each row object. */
    private <S, T> TableColumn<S, T> column(String title, Function<S, T> getter) {
        TableColumn<S, T> col = new TableColumn<>(title);
        col.setCellValueFactory(cd -> new ReadOnlyObjectWrapper<T>(getter.apply(cd.getValue())));
        return col;
    }

    private <S> TableCell<S, Double> moneyCell() {
        return new TableCell<S, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : money(item));
            }
        };
    }

    private <S> void wireTable(TableView<S> table, FilteredList<S> filtered, TableColumn<S, LocalDate> dateColumn,
                               String placeholder) {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label(placeholder));
        SortedList<S> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);
        dateColumn.setSortType(TableColumn.SortType.DESCENDING);
        table.getSortOrder().add(dateColumn);
    }

    private void searchChanged(Kind kind, String text) {
        searchText[kind.ordinal()] = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        applyFilters();
    }

    // =====================================================================
    //  Button handlers from the FXML
    // =====================================================================

    @FXML
    private void onPeriodChanged() {
        if (!ready) return;
        LocalDate today = LocalDate.now();
        String p = periodBox.getValue() == null ? PERIODS[0] : periodBox.getValue();
        switch (p) {
            case "This month":
                periodFrom = today.withDayOfMonth(1);
                break;
            case "Last 30 days":
                periodFrom = today.minusDays(30);
                break;
            case "Last 90 days":
                periodFrom = today.minusDays(90);
                break;
            case "This year":
                periodFrom = today.withDayOfYear(1);
                break;
            default:
                periodFrom = null;
        }
        monthFilter = null;
        refreshAll();
    }

    @FXML
    private void onGrossClick() {
        drill(Kind.REVENUE, null);
    }

    @FXML
    private void onExpenseClick() {
        drill(Kind.EXPENSES, null);
    }

    @FXML
    private void onFuelClick() {
        drill(Kind.FUEL, null);
    }

    @FXML
    private void onNetClick() {
        onClearFilter();
    }

    @FXML
    private void onClearFilter() {
        monthFilter = null;
        applyFilters();
    }

    @FXML
    private void onLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    FinanceDashboardController.class.getResource("/edu/utsa/cs3443/truckflow/layout/Login screen.fxml"));
            stage.setScene(new Scene(loader.load(), 1600, 914));
            stage.setTitle("TruckFlow");
        } catch (IOException e) {
            setStatus("Could not open the login screen: " + e.getMessage(), true);
        }
    }

    // =====================================================================
    //  Refreshing what is on screen
    // =====================================================================

    /** Re-reads the three CSV files. Problems are shown in the status bar instead of crashing. */
    private void reloadFromDisk() {
        List<String> problems = new ArrayList<>();
        try {
            data.loadRevenue();
        } catch (IOException | RuntimeException e) {
            problems.add("Revenue.csv: " + e.getMessage());
        }
        try {
            data.loadExpenses();
        } catch (IOException | RuntimeException e) {
            problems.add("Expenses.csv: " + e.getMessage());
        }
        try {
            data.loadFuel();
        } catch (IOException | RuntimeException e) {
            problems.add("Fuel.csv: " + e.getMessage());
        }
        if (!problems.isEmpty()) {
            setStatus("Could not read all data - " + String.join(" | ", problems), true);
        } else if (data.getSkippedFuelRows() > 0) {
            setStatus(data.getSkippedFuelRows() + " fuel row(s) in Fuel.csv were skipped because they were invalid.", true);
        }
    }

    /** Recalculates every number, chart and table from the current data. */
    private void refreshAll() {
        summary = new FinanceSummary(data.getRevenue(), data.getExpense(), data.getFuel(), periodFrom, null);
        updateKpis();
        updateCharts();
        List<MonthRow> rows = new ArrayList<>(summary.getMonths());
        if (!rows.isEmpty()) rows.add(summary.getTotal());
        summaryTable.getItems().setAll(rows);
        revenueItems.setAll(data.getRevenue());
        expenseItems.setAll(data.getExpense());
        fuelItems.setAll(data.getFuel());
        applyFilters();

        List<MonthRow> m = summary.getMonths();
        if (m.isEmpty()) {
            subtitle.setText("No records in this period");
        } else {
            subtitle.setText(m.get(0).getMonth().format(MONTH_SHORT) + " to "
                    + m.get(m.size() - 1).getMonth().format(MONTH_SHORT) + " - " + summary.getLoadCount() + " loads");
        }
    }

    private void updateKpis() {
        grossCounter.to(summary.getGrossRevenue());
        expenseCounter.to(summary.getOperatingExpenses());
        fuelCounter.to(summary.getFuelCost());
        netCounter.to(summary.getNetRevenue());

        grossSub.setText(summary.getLoadCount() + " loads - " + money(summary.getUnpaidRevenue()) + " unpaid");
        int categories = 0;
        for (String key : summary.getExpenseByCategory().keySet()) {
            if (!"Fuel".equals(key)) categories++;
        }
        expenseSub.setText(categories + " categories");
        fuelSub.setText(String.format(Locale.US, "%,.0f gal - avg $%.3f / gal",
                summary.getFuelGallons(), summary.getAveragePricePerGallon()));

        boolean loss = summary.getNetRevenue() < 0;
        if (loss) {
            card(netCard, Color.web("#fdecee"), RED);
        } else {
            card(netCard, Color.web("#e6f0fc"), BLUE);
        }
        netValue.setTextFill(loss ? TEXT_RED : TEXT_GREEN);
        netSub.setText(String.format(Locale.US, "%.1f%% profit margin", summary.getMargin()));
    }

    private void updateCharts() {
        XYChart.Series<String, Number> rev = new XYChart.Series<>();
        XYChart.Series<String, Number> exp = new XYChart.Series<>();
        XYChart.Series<String, Number> fuel = new XYChart.Series<>();
        XYChart.Series<String, Number> net = new XYChart.Series<>();
        for (MonthRow m : summary.getMonths()) {
            String label = m.getMonth().format(MONTH_SHORT);
            rev.getData().add(bar(label, m.getGross(), GREEN, "Revenue " + label + ": " + money(m.getGross())));
            exp.getData().add(bar(label, m.getExpenses(), RED, "Expenses " + label + ": " + money(m.getExpenses())));
            fuel.getData().add(bar(label, m.getFuel(), AMBER, "Fuel " + label + ": " + money(m.getFuel())));
            net.getData().add(bar(label, m.getNet(), m.getNet() >= 0 ? GREEN : RED, "Net " + label + ": " + money(m.getNet())));
        }
        barChart.getData().clear();
        barChart.getData().add(rev);
        barChart.getData().add(exp);
        barChart.getData().add(fuel);
        netChart.getData().clear();
        netChart.getData().add(net);
    }

    /** Makes one bar: colors it and gives it a hover tooltip once JavaFX has created its node. */
    private XYChart.Data<String, Number> bar(String category, double value, Color color, String tip) {
        XYChart.Data<String, Number> d = new XYChart.Data<>(category, value);
        d.nodeProperty().addListener((obs, old, node) -> {
            if (node instanceof Region) {
                ((Region) node).setBackground(fill(color, 3));
                Tooltip.install(node, new Tooltip(tip));
            }
        });
        return d;
    }

    // ---------------------------------------------------------------------
    //  Drill-down and filtering
    // ---------------------------------------------------------------------

    /**
     * Opens the records behind a number: switches to that tab and, when a month
     * is given, shows only that month.
     */
    private void drill(Kind kind, YearMonth month) {
        monthFilter = month;
        tabs.getSelectionModel().select(kind.ordinal());
        applyFilters();
        setStatus("Showing " + kind.name().toLowerCase(Locale.ROOT) + " records"
                + (month == null ? "" : " for " + month.format(MONTH_LONG)) + ".", false);
    }

    private boolean dateOk(LocalDate d) {
        if (d == null) return false;
        if (periodFrom != null && d.isBefore(periodFrom)) return false;
        return monthFilter == null || YearMonth.from(d).equals(monthFilter);
    }

    private static boolean matches(String query, String... fields) {
        if (query.isEmpty()) return true;
        for (String f : fields) {
            if (f != null && f.toLowerCase(Locale.ROOT).contains(query)) return true;
        }
        return false;
    }

    private void applyFilters() {
        Predicate<Revenue> rp = r -> dateOk(r.getDate()) && matches(searchText[0], r.getBroker_name(),
                String.valueOf(r.getDate()), Boolean.TRUE.equals(r.getPayment_status()) ? "paid" : "unpaid");
        revenueFiltered.setPredicate(rp);
        Predicate<Expense> ep = e -> dateOk(e.getDate()) && matches(searchText[1], e.getCategory(),
                e.getDescription(), e.getPayment_Method(), e.getNotes(), String.valueOf(e.getDate()));
        expenseFiltered.setPredicate(ep);
        Predicate<Fuel> fp = f -> dateOk(f.getDate()) && matches(searchText[2], f.getFuelStationName(),
                String.valueOf(f.getDate()));
        fuelFiltered.setPredicate(fp);

        double revTotal = 0;
        for (Revenue x : revenueFiltered) revTotal += x.getAmount_paid();
        double expTotal = 0;
        for (Expense x : expenseFiltered) expTotal += x.getAmount();
        double fuelTotal = 0;
        for (Fuel x : fuelFiltered) fuelTotal += x.getTotalCost();
        revenueFooter.setText(revenueFiltered.size() + " records - total " + money(revTotal));
        expenseFooter.setText(expenseFiltered.size() + " records - total " + money(expTotal));
        fuelFooter.setText(fuelFiltered.size() + " purchases - total " + money(fuelTotal));
        updateFilterLabel();
    }

    private void updateFilterLabel() {
        boolean on = monthFilter != null;
        filterLabel.setText(on ? "Showing " + monthFilter.format(MONTH_LONG) : "Showing all months");
        filterLabel.setTextFill(BLUE);
        clearFilterButton.setVisible(on);
        clearFilterButton.setManaged(on);
    }

    // =====================================================================
    //  Add / edit / delete (pop-up forms with a picture)
    // =====================================================================

    /** Saves something to disk; may throw if the input is bad or the file cannot be written. */
    private interface SaveAction {
        void run() throws IOException;
    }

    /** Small helper for building a two-column form. */
    private static final class Form {
        final GridPane grid = new GridPane();
        final Label error = new Label();
        private int row = 0;

        Form() {
            grid.setHgap(12);
            grid.setVgap(10);
            grid.setPadding(new Insets(10, 6, 6, 6));
            error.setTextFill(TEXT_RED);
            error.setWrapText(true);
            error.setMaxWidth(380);
        }

        <N extends Node> N add(String label, N field) {
            grid.add(new Label(label), 0, row);
            grid.add(field, 1, row);
            row++;
            return field;
        }
    }

    /**
     * Shows a form in a pop-up. The save action runs when Save is pressed; if it
     * throws, the message is shown in the form and the pop-up stays open.
     *
     * @return true if the record was saved
     */
    private boolean showForm(String title, String pictureFile, Form form, SaveAction save) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(stage);
        dialog.setTitle(title);
        dialog.setHeaderText(title);
        dialog.setGraphic(icon(pictureFile, 56));
        dialog.getDialogPane().setContent(new VBox(8, form.grid, form.error));
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.setText("Save");
        ok.addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                save.run();
            } catch (IllegalArgumentException ex) {
                form.error.setText(ex.getMessage());
                ev.consume();
            } catch (IOException ex) {
                form.error.setText("Could not save to the data file: " + ex.getMessage());
                ev.consume();
            }
        });
        return dialog.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }

    private boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        alert.initOwner(stage);
        alert.setHeaderText("Please confirm");
        alert.setGraphic(icon("deleteIcon.png", 48));
        return alert.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }

    private void saved(String message) {
        reloadFromDisk();
        refreshAll();
        setStatus(message, false);
    }

    private boolean needSelection(Object selected, String what) {
        if (selected == null) {
            setStatus("Select " + what + " in the table first.", true);
            return true;
        }
        return false;
    }

    // ----- input checks -----

    private static LocalDate requireDate(DatePicker picker) {
        if (picker.getValue() == null) throw new IllegalArgumentException("Please choose a date.");
        return picker.getValue();
    }

    /** Text that goes in the CSV: may not be empty (if required) and may not contain a comma. */
    private static String text(String raw, String field, boolean required) {
        String s = raw == null ? "" : raw.trim();
        if (required && s.isEmpty()) throw new IllegalArgumentException("Please enter the " + field + ".");
        if (s.contains(",")) throw new IllegalArgumentException("The " + field + " cannot contain a comma.");
        return s;
    }

    private static double positive(String raw, String field) {
        double v = FuelInput.parseNumber(raw, field);
        if (v <= 0) throw new IllegalArgumentException("The " + field + " must be greater than 0.");
        return v;
    }

    private static int wholeNumber(String raw, String field) {
        String s = raw == null ? "" : raw.trim();
        if (s.isEmpty()) throw new IllegalArgumentException("Please enter the " + field + ".");
        try {
            int v = Integer.parseInt(s);
            if (v < 0) throw new IllegalArgumentException("The " + field + " cannot be negative.");
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("The " + field + " must be a whole number.");
        }
    }

    private static String fmt(double v) {
        return String.valueOf(v);
    }

    // ----- revenue -----

    @FXML
    private void onAddRevenue() {
        revenueDialog(null);
    }

    @FXML
    private void onEditRevenue() {
        Revenue selected = revenueTable.getSelectionModel().getSelectedItem();
        if (needSelection(selected, "a revenue record")) return;
        revenueDialog(selected);
    }

    private void revenueDialog(Revenue existing) {
        Form f = new Form();
        DatePicker date = f.add("Date", new DatePicker(existing == null ? LocalDate.now() : existing.getDate()));
        TextField broker = f.add("Broker", new TextField(existing == null ? "" : existing.getBroker_name()));
        TextField amount = f.add("Amount paid ($)", new TextField(existing == null ? "" : fmt(existing.getAmount_paid())));
        TextField miles = f.add("Deadhead miles", new TextField(existing == null ? "" : String.valueOf(existing.getDeadheadMiles())));
        TextField perMile = f.add("Price per mile ($)", new TextField(existing == null ? "" : fmt(existing.getPrice_per_mile())));
        CheckBox paid = f.add("Payment received", new CheckBox("Paid"));
        paid.setSelected(existing != null && Boolean.TRUE.equals(existing.getPayment_status()));

        boolean ok = showForm(existing == null ? "Add revenue" : "Edit revenue",
                existing == null ? "RevenueDb.jpg" : "editScreen.png", f, () -> {
            LocalDate d = requireDate(date);
            String b = text(broker.getText(), "broker name", true);
            double a = positive(amount.getText(), "amount paid");
            int m = wholeNumber(miles.getText(), "deadhead miles");
            double p = FuelInput.parseNumber(perMile.getText(), "price per mile");
            if (p < 0) throw new IllegalArgumentException("The price per mile cannot be negative.");
            if (existing == null) {
                revenueManager.addRevenue(new Revenue(d, b, a, m, paid.isSelected(), p));
            } else {
                LocalDate od = existing.getDate();
                String ob = existing.getBroker_name();
                Double oa = existing.getAmount_paid();
                int om = existing.getDeadheadMiles();
                Boolean op = existing.getPayment_status();
                Double opm = existing.getPrice_per_mile();
                existing.setDate(d);
                existing.setBroker_name(b);
                existing.setAmount_paid(a);
                existing.setDeadheadMiles(m);
                existing.setPayment_status(paid.isSelected());
                existing.setPrice_per_mile(p);
                try {
                    revenueManager.saveChanges();
                } catch (IOException ex) {
                    existing.setDate(od);
                    existing.setBroker_name(ob);
                    existing.setAmount_paid(oa);
                    existing.setDeadheadMiles(om);
                    existing.setPayment_status(op);
                    existing.setPrice_per_mile(opm);
                    throw ex;
                }
            }
        });
        if (ok) saved(existing == null ? "Revenue added." : "Revenue updated.");
    }

    @FXML
    private void onTogglePaid() {
        Revenue selected = revenueTable.getSelectionModel().getSelectedItem();
        if (needSelection(selected, "a revenue record")) return;
        boolean before = Boolean.TRUE.equals(selected.getPayment_status());
        selected.setPayment_status(!before);
        try {
            revenueManager.saveChanges();
            saved(before ? "Marked as unpaid." : "Marked as paid.");
        } catch (IOException e) {
            selected.setPayment_status(before);
            setStatus("Could not save Revenue.csv: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onDeleteRevenue() {
        Revenue selected = revenueTable.getSelectionModel().getSelectedItem();
        if (needSelection(selected, "a revenue record")) return;
        if (!confirm("Delete the " + money(selected.getAmount_paid()) + " load from "
                + selected.getBroker_name() + " on " + selected.getDate() + "?")) return;
        try {
            revenueManager.deleteRevenue(selected);
            saved("Revenue deleted.");
        } catch (IOException e) {
            setStatus("Could not save Revenue.csv: " + e.getMessage(), true);
        }
    }

    // ----- expenses -----

    @FXML
    private void onAddExpense() {
        expenseDialog(null);
    }

    @FXML
    private void onEditExpense() {
        Expense selected = expenseTable.getSelectionModel().getSelectedItem();
        if (needSelection(selected, "an expense")) return;
        expenseDialog(selected);
    }

    private void expenseDialog(Expense existing) {
        Form f = new Form();
        DatePicker date = f.add("Date", new DatePicker(existing == null ? LocalDate.now() : existing.getDate()));
        Set<String> names = new LinkedHashSet<>();
        for (String s : new String[]{"Insurance", "Maintenance", "Tolls", "Washout", "Food", "Permits"}) names.add(s);
        for (Expense e : data.getExpense()) {
            if (e.getCategory() != null && !e.getCategory().isBlank()) names.add(e.getCategory().trim());
        }
        ComboBox<String> category = f.add("Category", new ComboBox<String>());
        category.getItems().addAll(names);
        category.setEditable(true);
        category.getEditor().setText(existing == null ? "" : existing.getCategory());
        category.setPrefWidth(220);
        TextField description = f.add("Description", new TextField(existing == null ? "" : existing.getDescription()));
        TextField amount = f.add("Amount ($)", new TextField(existing == null ? "" : fmt(existing.getAmount())));
        TextField method = f.add("Paid with", new TextField(existing == null ? "" : existing.getPayment_Method()));
        TextField notes = f.add("Notes", new TextField(existing == null ? "" : existing.getNotes()));

        boolean ok = showForm(existing == null ? "Add expense" : "Edit expense",
                existing == null ? "ExpenseDashb.png" : "editScreen.png", f, () -> {
            LocalDate d = requireDate(date);
            String c = text(category.getEditor().getText(), "category", true);
            String desc = text(description.getText(), "description", true);
            double a = positive(amount.getText(), "amount");
            String m = text(method.getText(), "payment method", false);
            String n = text(notes.getText(), "notes", false);
            if (existing == null) {
                expenseManager.addExpense(new Expense(0, d, c, desc, a, m, n));
            } else {
                expenseManager.updateExpense(existing, d, c, desc, a, m, n);
            }
        });
        if (ok) saved(existing == null ? "Expense added." : "Expense updated.");
    }

    @FXML
    private void onDeleteExpense() {
        Expense selected = expenseTable.getSelectionModel().getSelectedItem();
        if (needSelection(selected, "an expense")) return;
        if (!confirm("Delete \"" + selected.getDescription() + "\" (" + money(selected.getAmount()) + ")?")) return;
        try {
            expenseManager.deleteExpense(selected.getExpenseId());
            saved("Expense deleted.");
        } catch (IOException e) {
            setStatus("Could not save Expenses.csv: " + e.getMessage(), true);
        }
    }

    // ----- fuel -----

    @FXML
    private void onAddFuel() {
        fuelDialog(null);
    }

    @FXML
    private void onEditFuel() {
        Fuel selected = fuelTable.getSelectionModel().getSelectedItem();
        if (needSelection(selected, "a fuel purchase")) return;
        fuelDialog(selected);
    }

    private void fuelDialog(Fuel existing) {
        Form f = new Form();
        DatePicker date = f.add("Date", new DatePicker(existing == null ? LocalDate.now() : existing.getDate()));
        TextField station = f.add("Station", new TextField(existing == null ? "" : existing.getFuelStationName()));
        TextField price = f.add("Price per gallon ($)", new TextField(existing == null ? "" : fmt(existing.getPricePerGallon())));
        TextField gallons = f.add("Gallons", new TextField(existing == null ? "" : fmt(existing.getTotalGallons())));
        TextField total = f.add("Total cost ($, optional)", new TextField(existing == null ? "" : fmt(existing.getTotalCost())));
        total.setPromptText("price x gallons");

        boolean ok = showForm(existing == null ? "Add fuel purchase" : "Edit fuel purchase",
                existing == null ? "AddFuelScreen.jpg" : "editScreen.png", f, () -> {
            LocalDate d = requireDate(date);
            String s = text(station.getText(), "fuel station name", true);
            double p = FuelInput.parseNumber(price.getText(), "price per gallon");
            double g = FuelInput.parseNumber(gallons.getText(), "total gallons");
            double t = FuelInput.totalCostOrCalculated(total.getText(), p, g);
            if (existing == null) {
                fuelManager.addFuelExpense(new Fuel(d, p, s, g, t));
            } else {
                fuelManager.updateFuelRecord(existing, d, p, s, g, t);
            }
        });
        if (ok) saved(existing == null ? "Fuel purchase added." : "Fuel purchase updated.");
    }

    @FXML
    private void onDeleteFuel() {
        Fuel selected = fuelTable.getSelectionModel().getSelectedItem();
        if (needSelection(selected, "a fuel purchase")) return;
        if (!confirm("Delete the " + money(selected.getTotalCost()) + " purchase at "
                + selected.getFuelStationName() + " on " + selected.getDate() + "?")) return;
        try {
            fuelManager.deleteFuelRecord(selected.getFuelId());
            saved("Fuel purchase deleted.");
        } catch (IOException e) {
            setStatus("Could not save Fuel.csv: " + e.getMessage(), true);
        }
    }

    // =====================================================================
    //  Small helpers
    // =====================================================================

    private void setStatus(String message, boolean error) {
        statusLabel.setTextFill(error ? TEXT_RED : TEXT_GREEN);
        statusLabel.setText(message);
    }

    static String money(double v) {
        return MONEY.format(v);
    }

    private static String compact(double v) {
        double a = Math.abs(v);
        String s = a >= 1000 ? String.format(Locale.US, "$%.1fk", a / 1000.0) : "$" + Math.round(a);
        return v < 0 ? "-" + s : s;
    }

    /** Makes a label's dollar amount count up to its new value. */
    private static final class Counter {
        private final DoubleProperty value = new SimpleDoubleProperty(0);

        Counter(Label label) {
            label.setText(money(0));
            value.addListener((obs, old, now) -> label.setText(money(now.doubleValue())));
        }

        void to(double target) {
            Timeline t = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(value, value.get())),
                    new KeyFrame(Duration.millis(650), new KeyValue(value, target, Interpolator.EASE_OUT)));
            t.play();
        }
    }
}
