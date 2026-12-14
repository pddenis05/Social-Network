package controller;

import domain.*;
import exceptions.RepositoryException;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import service.ReportService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Controller for the Reports window, displaying stream-computed reports across four tabs.
 */
public class ReportsController {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    private Label headerUserLabel;

    @FXML
    private DatePicker startDatePicker;
    @FXML
    private DatePicker endDatePicker;
    @FXML
    private TableView<ActivityHistoryItem> historyTable;
    @FXML
    private TableColumn<ActivityHistoryItem, String> historyTypeCol;
    @FXML
    private TableColumn<ActivityHistoryItem, String> historyUserCol;
    @FXML
    private TableColumn<ActivityHistoryItem, String> historyStatusCol;
    @FXML
    private TableColumn<ActivityHistoryItem, String> historyDateCol;

    @FXML
    private Spinner<Integer> topNSpinner;
    @FXML
    private TableView<UserFriendStat> topUsersTable;
    @FXML
    private TableColumn<UserFriendStat, Number> topRankCol;
    @FXML
    private TableColumn<UserFriendStat, String> topUsernameCol;
    @FXML
    private TableColumn<UserFriendStat, String> topFirstNameCol;
    @FXML
    private TableColumn<UserFriendStat, String> topLastNameCol;
    @FXML
    private TableColumn<UserFriendStat, Number> topFriendsCountCol;

    @FXML
    private TableView<FriendSuggestion> suggestionsTable;
    @FXML
    private TableColumn<FriendSuggestion, String> sugUsernameCol;
    @FXML
    private TableColumn<FriendSuggestion, String> sugFirstNameCol;
    @FXML
    private TableColumn<FriendSuggestion, String> sugLastNameCol;
    @FXML
    private TableColumn<FriendSuggestion, Number> sugMutualCountCol;

    @FXML
    private PieChart requestStatusPieChart;
    @FXML
    private BarChart<String, Number> monthlyFriendshipsBarChart;

    private ReportService reportService;
    private Stage dialogStage;
    private User currentUser;

    private final ObservableList<ActivityHistoryItem> historyModel = FXCollections.observableArrayList();
    private final ObservableList<UserFriendStat> topUsersModel = FXCollections.observableArrayList();
    private final ObservableList<FriendSuggestion> suggestionsModel = FXCollections.observableArrayList();

    /**
     * Initializes table cell value factories, date picker formatting, spinner bounds, and chart animation settings.
     */
    @FXML
    public void initialize() {
        configureDatePickerFormat(startDatePicker);
        configureDatePickerFormat(endDatePicker);

        historyTypeCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().type()));
        historyUserCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().otherUser()));
        historyStatusCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().status()));
        historyDateCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().date().format(DATE_TIME_FORMATTER)));
        historyTable.setItems(historyModel);

        topNSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 5));
        topRankCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(topUsersModel.indexOf(cell.getValue()) + 1));
        topUsernameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().user().getUsername()));
        topFirstNameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().user().getFirstName()));
        topLastNameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().user().getLastName()));
        topFriendsCountCol.setCellValueFactory(cell -> new SimpleLongProperty(cell.getValue().friendCount()));
        topUsersTable.setItems(topUsersModel);

        sugUsernameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().suggestedUser().getUsername()));
        sugFirstNameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().suggestedUser().getFirstName()));
        sugLastNameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().suggestedUser().getLastName()));
        sugMutualCountCol.setCellValueFactory(cell -> new SimpleLongProperty(cell.getValue().mutualFriendsCount()));
        suggestionsTable.setItems(suggestionsModel);

        requestStatusPieChart.setAnimated(false);
        monthlyFriendshipsBarChart.setAnimated(false);
    }

    private void configureDatePickerFormat(DatePicker datePicker) {
        datePicker.setPromptText("dd/MM/yyyy");
        datePicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date != null ? DATE_FORMATTER.format(date) : "";
            }

            @Override
            public LocalDate fromString(String string) {
                if (string == null || string.isBlank()) {
                    return null;
                }
                try {
                    return LocalDate.parse(string.trim(), DATE_FORMATTER);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
    }

    /**
     * Injects the report service, modal stage, and currently selected user.
     *
     * @param reportService the service computing analytical reports
     * @param dialogStage   the modal stage displaying this view
     * @param currentUser   the user currently selected in the main window
     */
    public void setService(ReportService reportService, Stage dialogStage, User currentUser) {
        this.reportService = reportService;
        this.dialogStage = dialogStage;
        this.currentUser = currentUser;

        if (currentUser != null) {
            headerUserLabel.setText("Reports for: " + currentUser.getFirstName() + " "
                    + currentUser.getLastName() + " (@" + currentUser.getUsername() + ")");
        } else {
            headerUserLabel.setText("Reports (No user selected — R1 and R3 require a selected user)");
        }
    }

    @FXML
    private void handleGenerateHistory() {
        if (currentUser == null) {
            MessageAlert.showErrorMessage(dialogStage, "Please select a user in the main window before generating R1.");
            return;
        }
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        if (start == null || end == null) {
            MessageAlert.showErrorMessage(dialogStage, "Please select both start and end dates (dd/MM/yyyy).");
            return;
        }
        if (start.isAfter(end)) {
            MessageAlert.showErrorMessage(dialogStage, "Start date cannot be after end date.");
            return;
        }

        try {
            List<ActivityHistoryItem> items = reportService.getActivityHistory(currentUser.getUsername(), start, end);
            historyModel.setAll(items);
            if (items.isEmpty()) {
                MessageAlert.showMessage(dialogStage, Alert.AlertType.INFORMATION, "Empty Report",
                        "No activity found for @" + currentUser.getUsername() + " in the selected date range.");
            }
        } catch (RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(dialogStage, e.getMessage());
        }
    }

    @FXML
    private void handleGenerateTopN() {
        Integer n = topNSpinner.getValue();
        if (n == null || n < 1) {
            MessageAlert.showErrorMessage(dialogStage, "Please enter a valid positive number for N.");
            return;
        }
        try {
            List<UserFriendStat> stats = reportService.getTopNUsersByFriends(n);
            topUsersModel.setAll(stats);
            if (stats.isEmpty()) {
                MessageAlert.showMessage(dialogStage, Alert.AlertType.INFORMATION, "Empty Report",
                        "No users found in the network.");
            }
        } catch (RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(dialogStage, e.getMessage());
        }
    }

    @FXML
    private void handleGenerateSuggestions() {
        if (currentUser == null) {
            MessageAlert.showErrorMessage(dialogStage, "Please select a user in the main window before generating R3.");
            return;
        }
        try {
            List<FriendSuggestion> suggestions = reportService.getFriendSuggestions(currentUser.getUsername());
            suggestionsModel.setAll(suggestions);
            if (suggestions.isEmpty()) {
                MessageAlert.showMessage(dialogStage, Alert.AlertType.INFORMATION, "Empty Report",
                        "No friend suggestions available for @" + currentUser.getUsername() + ".");
            }
        } catch (RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(dialogStage, e.getMessage());
        }
    }

    @FXML
    private void handleGenerateStatistics() {
        try {
            List<RequestStatusStat> statusStats = reportService.getRequestStatusStats();
            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
                    statusStats.stream()
                            .map(stat -> new PieChart.Data(stat.status().name() + " (" + stat.count() + ")", stat.count()))
                            .toList()
            );
            requestStatusPieChart.setData(pieData);

            List<MonthlyFriendshipStat> monthlyStats = reportService.getMonthlyFriendshipStats();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("New Friendships");
            monthlyStats.forEach(stat -> series.getData().add(new XYChart.Data<>(stat.month().toString(), stat.count())));

            monthlyFriendshipsBarChart.getData().setAll(List.of(series));

            boolean noRequests = statusStats.stream().allMatch(s -> s.count() == 0);
            if (noRequests && monthlyStats.isEmpty()) {
                MessageAlert.showMessage(dialogStage, Alert.AlertType.INFORMATION, "Empty Report",
                        "No friend requests or friendships recorded yet.");
            }
        } catch (RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(dialogStage, e.getMessage());
        }
    }
}