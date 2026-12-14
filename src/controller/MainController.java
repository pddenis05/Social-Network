package controller;

import domain.FriendRequest;
import domain.Friendship;
import domain.User;
import exceptions.NetworkException;
import exceptions.RepositoryException;
import exceptions.ValidateException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import service.FriendshipRequestService;
import service.FriendshipService;
import service.ReportService;
import service.UserService;
import utils.observer.EntityChangeEvent;
import utils.observer.Observer;
import utils.paging.Page;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.StreamSupport;

/**
 * Main application controller managing paginated users, friends, and friend requests.
 */
public class MainController {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    private TableView<User> usersTable;
    @FXML
    private TableColumn<User, String> userUsernameCol;
    @FXML
    private TableColumn<User, String> userFirstNameCol;
    @FXML
    private TableColumn<User, String> userLastNameCol;
    @FXML
    private Button prevUsersBtn;
    @FXML
    private Button nextUsersBtn;
    @FXML
    private Label usersPageLabel;

    @FXML
    private Label selectedUserLabel;
    @FXML
    private ComboBox<String> targetUserCombo;

    @FXML
    private TableView<User> friendsTable;
    @FXML
    private TableColumn<User, String> friendUsernameCol;
    @FXML
    private TableColumn<User, String> friendFirstNameCol;
    @FXML
    private TableColumn<User, String> friendLastNameCol;
    @FXML
    private Button prevFriendsBtn;
    @FXML
    private Button nextFriendsBtn;
    @FXML
    private Label friendsPageLabel;

    @FXML
    private TableView<FriendRequest> receivedRequestsTable;
    @FXML
    private TableColumn<FriendRequest, String> reqFromCol;
    @FXML
    private TableColumn<FriendRequest, String> reqStatusCol;
    @FXML
    private TableColumn<FriendRequest, String> reqDateCol;

    private UserService userService;
    private FriendshipService friendshipService;
    private FriendshipRequestService friendRequestService;
    private ReportService reportService;
    private Stage primaryStage;
    private int pageSize;

    private int usersPageNumber = 0;
    private int friendsPageNumber = 0;
    private User selectedUser;

    private final ObservableList<User> usersModel = FXCollections.observableArrayList();
    private final ObservableList<User> friendsModel = FXCollections.observableArrayList();
    private final ObservableList<FriendRequest> requestsModel = FXCollections.observableArrayList();
    private final ObservableList<String> targetUsernamesModel = FXCollections.observableArrayList();

    private final Observer<EntityChangeEvent<User>> userObserver = event -> {
        loadUsersPage();
        loadTargetUsernames();
        loadSelectedUserDetails();
    };
    private final Observer<EntityChangeEvent<Friendship>> friendshipObserver = event -> loadFriendsPage();
    private final Observer<EntityChangeEvent<FriendRequest>> requestObserver = event -> loadReceivedRequests();

    /**
     * Initializes table column bindings, combo box items, and selection listeners.
     */
    @FXML
    public void initialize() {
        userUsernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        userFirstNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        userLastNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        usersTable.setItems(usersModel);

        friendUsernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        friendFirstNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        friendLastNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        friendsTable.setItems(friendsModel);

        reqFromCol.setCellValueFactory(new PropertyValueFactory<>("from"));
        reqStatusCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus().name()));
        reqDateCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDate().format(DATE_FORMATTER)));
        receivedRequestsTable.setItems(requestsModel);

        targetUserCombo.setItems(targetUsernamesModel);

        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            selectedUser = newSelection;
            friendsPageNumber = 0;
            loadSelectedUserDetails();
        });
    }

    /**
     * Injects the required domain services, primary stage, and page size, and registers observers.
     *
     * @param userService          service managing user CRUD operations
     * @param friendshipService    service managing friendships
     * @param friendRequestService service managing friend requests
     * @param reportService        service generating analytical reports
     * @param primaryStage         the primary application window
     * @param pageSize             the number of records displayed per page
     */
    public void setServices(UserService userService,
                            FriendshipService friendshipService,
                            FriendshipRequestService friendRequestService,
                            ReportService reportService,
                            Stage primaryStage,
                            int pageSize) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.friendRequestService = friendRequestService;
        this.reportService = reportService;
        this.primaryStage = primaryStage;
        this.pageSize = pageSize;

        userService.addObserver(userObserver);
        friendshipService.addObserver(friendshipObserver);
        friendRequestService.addObserver(requestObserver);

        loadUsersPage();
        loadTargetUsernames();
        loadSelectedUserDetails();
    }

    private void loadUsersPage() {
        try {
            Page<User> page = userService.getUsersOnPage(usersPageNumber, pageSize);
            int totalElements = page.getTotalNumberOfElements();
            int totalPages = Math.max(1, (int) Math.ceil((double) totalElements / pageSize));

            if (usersPageNumber >= totalPages) {
                usersPageNumber = totalPages - 1;
                page = userService.getUsersOnPage(usersPageNumber, pageSize);
            }

            List<User> content = StreamSupport.stream(page.getElementsOnPage().spliterator(), false).toList();
            usersModel.setAll(content);
            usersPageLabel.setText("Page " + (usersPageNumber + 1) + " of " + totalPages);
            prevUsersBtn.setDisable(usersPageNumber == 0);
            nextUsersBtn.setDisable(usersPageNumber + 1 >= totalPages);
        } catch (UnsupportedOperationException e) {
            List<User> allUsers = StreamSupport.stream(userService.getAllUsers().spliterator(), false).toList();
            usersModel.setAll(allUsers);
            usersPageLabel.setText("Page 1 of 1");
            prevUsersBtn.setDisable(true);
            nextUsersBtn.setDisable(true);
        } catch (RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(primaryStage, e.getMessage());
        }
    }

    private void loadTargetUsernames() {
        List<String> usernames = StreamSupport.stream(userService.getAllUsers().spliterator(), false)
                .map(User::getUsername)
                .filter(uname -> selectedUser == null || !uname.equals(selectedUser.getUsername()))
                .toList();
        targetUsernamesModel.setAll(usernames);
    }

    private void loadSelectedUserDetails() {
        loadTargetUsernames();
        if (selectedUser == null) {
            selectedUserLabel.setText("Select a user from the table");
            friendsModel.clear();
            requestsModel.clear();
            friendsPageLabel.setText("Page 1 of 1");
            prevFriendsBtn.setDisable(true);
            nextFriendsBtn.setDisable(true);
            return;
        }
        selectedUserLabel.setText("Current User: " + selectedUser.getFirstName() + " " + selectedUser.getLastName() + " (@" + selectedUser.getUsername() + ")");
        loadFriendsPage();
        loadReceivedRequests();
    }

    private void loadFriendsPage() {
        if (selectedUser == null) {
            return;
        }
        try {
            Page<User> page = friendshipService.getFriendsOnPage(selectedUser.getUsername(), friendsPageNumber, pageSize);
            int totalElements = page.getTotalNumberOfElements();
            int totalPages = Math.max(1, (int) Math.ceil((double) totalElements / pageSize));

            if (friendsPageNumber >= totalPages) {
                friendsPageNumber = totalPages - 1;
                page = friendshipService.getFriendsOnPage(selectedUser.getUsername(), friendsPageNumber, pageSize);
            }

            List<User> content = StreamSupport.stream(page.getElementsOnPage().spliterator(), false).toList();
            friendsModel.setAll(content);
            friendsPageLabel.setText("Page " + (friendsPageNumber + 1) + " of " + totalPages);
            prevFriendsBtn.setDisable(friendsPageNumber == 0);
            nextFriendsBtn.setDisable(friendsPageNumber + 1 >= totalPages);
        } catch (UnsupportedOperationException e) {
            List<User> allUsers = StreamSupport.stream(userService.getAllUsers().spliterator(), false).toList();
            List<User> friends = StreamSupport.stream(friendshipService.getAllFriendships().spliterator(), false)
                    .filter(f -> f.getUsername1().equals(selectedUser.getUsername()) || f.getUsername2().equals(selectedUser.getUsername()))
                    .map(f -> f.getUsername1().equals(selectedUser.getUsername()) ? f.getUsername2() : f.getUsername1())
                    .flatMap(uname -> allUsers.stream().filter(u -> u.getUsername().equals(uname)))
                    .toList();
            friendsModel.setAll(friends);
            friendsPageLabel.setText("Page 1 of 1");
            prevFriendsBtn.setDisable(true);
            nextFriendsBtn.setDisable(true);
        } catch (RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(primaryStage, e.getMessage());
        }
    }

    private void loadReceivedRequests() {
        if (selectedUser == null) {
            return;
        }
        try {
            requestsModel.setAll(friendRequestService.getReceivedRequests(selectedUser.getUsername()));
        } catch (RepositoryException e) {
            MessageAlert.showErrorMessage(primaryStage, e.getMessage());
        }
    }

    @FXML
    private void handlePrevUsersPage() {
        if (usersPageNumber > 0) {
            usersPageNumber--;
            loadUsersPage();
        }
    }

    @FXML
    private void handleNextUsersPage() {
        usersPageNumber++;
        loadUsersPage();
    }

    @FXML
    private void handlePrevFriendsPage() {
        if (friendsPageNumber > 0) {
            friendsPageNumber--;
            loadFriendsPage();
        }
    }

    @FXML
    private void handleNextFriendsPage() {
        friendsPageNumber++;
        loadFriendsPage();
    }

    @FXML
    private void handleAddUser() {
        showUserEditDialog(null);
    }

    @FXML
    private void handleUpdateUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showErrorMessage(primaryStage, "Please select a user to update.");
            return;
        }
        showUserEditDialog(selected);
    }

    private void showUserEditDialog(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/edit-user-view.fxml"));
            Scene scene = new Scene(loader.load());

            Stage dialogStage = new Stage();
            dialogStage.setTitle(user == null ? "Add User" : "Update User");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(primaryStage);
            dialogStage.setScene(scene);

            EditUserController controller = loader.getController();
            controller.setService(userService, dialogStage, user);
            dialogStage.showAndWait();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(primaryStage, "Could not open user dialog: " + e.getMessage());
        }
    }

    @FXML
    private void handleDeleteUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showErrorMessage(primaryStage, "Please select a user to delete.");
            return;
        }
        boolean confirmed = MessageAlert.showConfirmationMessage(
                primaryStage,
                "Delete User",
                "Are you sure you want to delete user '" + selected.getUsername() + "'?"
        );
        if (!confirmed) {
            return;
        }
        try {
            userService.removeUser(selected.getUsername());
            MessageAlert.showMessage(primaryStage, Alert.AlertType.INFORMATION, "Deleted", "User deleted successfully.");
        } catch (NetworkException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(primaryStage, e.getMessage());
        }
    }

    @FXML
    private void handleSendFriendRequest() {
        if (selectedUser == null) {
            MessageAlert.showErrorMessage(primaryStage, "Please select a current user from the users table first.");
            return;
        }
        String targetUsername = targetUserCombo.getValue();
        if (targetUsername == null || targetUsername.isBlank()) {
            MessageAlert.showErrorMessage(primaryStage, "Please choose a user to send a friend request to.");
            return;
        }
        try {
            friendRequestService.sendFriendRequest(selectedUser.getUsername(), targetUsername);
            MessageAlert.showMessage(primaryStage, Alert.AlertType.INFORMATION, "Request Sent",
                    "Friend request sent from @" + selectedUser.getUsername() + " to @" + targetUsername + ".");
        } catch (ValidateException | NetworkException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(primaryStage, e.getMessage());
        }
    }

    @FXML
    private void handleRemoveFriend() {
        if (selectedUser == null) {
            MessageAlert.showErrorMessage(primaryStage, "Please select a current user first.");
            return;
        }
        User selectedFriend = friendsTable.getSelectionModel().getSelectedItem();
        if (selectedFriend == null) {
            MessageAlert.showErrorMessage(primaryStage, "Please select a friend to remove.");
            return;
        }
        try {
            friendshipService.removeFriendship(selectedUser.getUsername(), selectedFriend.getUsername());
            MessageAlert.showMessage(primaryStage, Alert.AlertType.INFORMATION, "Removed", "Friendship removed.");
        } catch (NetworkException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(primaryStage, e.getMessage());
        }
    }

    @FXML
    private void handleAcceptRequest() {
        FriendRequest selectedRequest = receivedRequestsTable.getSelectionModel().getSelectedItem();
        if (selectedRequest == null) {
            MessageAlert.showErrorMessage(primaryStage, "Please select a friend request to accept.");
            return;
        }
        try {
            friendRequestService.acceptFriendRequest(selectedRequest.getId());
            MessageAlert.showMessage(primaryStage, Alert.AlertType.INFORMATION, "Accepted", "Friend request approved.");
        } catch (NetworkException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(primaryStage, e.getMessage());
        }
    }

    @FXML
    private void handleRejectRequest() {
        FriendRequest selectedRequest = receivedRequestsTable.getSelectionModel().getSelectedItem();
        if (selectedRequest == null) {
            MessageAlert.showErrorMessage(primaryStage, "Please select a friend request to reject.");
            return;
        }
        try {
            friendRequestService.rejectFriendRequest(selectedRequest.getId());
            MessageAlert.showMessage(primaryStage, Alert.AlertType.INFORMATION, "Rejected", "Friend request rejected.");
        } catch (NetworkException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(primaryStage, e.getMessage());
        }
    }

    @FXML
    private void handleOpenReports() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/reports-view.fxml"));
            Scene scene = new Scene(loader.load());

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Analytical Reports");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(primaryStage);
            dialogStage.setScene(scene);

            ReportsController controller = loader.getController();
            controller.setService(reportService, dialogStage, selectedUser);
            dialogStage.showAndWait();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(primaryStage, "Could not open reports window: " + e.getMessage());
        }
    }
}