package controller;

import domain.User;
import exceptions.NetworkException;
import exceptions.RepositoryException;
import exceptions.ValidateException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import service.UserService;

/**
 * Controller for adding a new user or updating an existing user in a separate dialog window.
 */
public class EditUserController {
    @FXML
    private Label titleLabel;
    @FXML
    private TextField usernameField;
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;

    private UserService userService;
    private Stage dialogStage;
    private User user;

    /**
     * Configures the dialog for adding a new user when {@code user} is {@code null},
     * or for updating an existing user otherwise.
     *
     * @param userService service managing user operations
     * @param stage       the modal dialog stage
     * @param user        the user to update, or {@code null} when creating a new user
     */
    public void setService(UserService userService, Stage stage, User user) {
        this.userService = userService;
        this.dialogStage = stage;
        this.user = user;

        if (user != null) {
            titleLabel.setText("Update User");
            setFields(user);
            usernameField.setEditable(false);
            usernameField.setDisable(true);
        } else {
            titleLabel.setText("Add New User");
        }
    }

    private void setFields(User u) {
        usernameField.setText(u.getUsername());
        firstNameField.setText(u.getFirstName());
        lastNameField.setText(u.getLastName());
    }

    @FXML
    private void handleSave() {
        String username = usernameField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();

        try {
            if (this.user == null) {
                userService.addUser(username, firstName, lastName);
                MessageAlert.showMessage(dialogStage, Alert.AlertType.INFORMATION, "Success", "User added successfully.");
            } else {
                userService.updateUser(username, firstName, lastName);
                MessageAlert.showMessage(dialogStage, Alert.AlertType.INFORMATION, "Success", "User updated successfully.");
            }
            dialogStage.close();
        } catch (ValidateException | NetworkException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(dialogStage, e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }
}