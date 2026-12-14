package ui;

import controller.MainController;
import domain.FriendRequest;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import exceptions.ValidateException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import repository.Repository;
import repository.RepositoryFactory;
import service.FriendshipRequestService;
import service.FriendshipService;
import service.ReportService;
import service.UserService;
import validation.FriendshipValidator;
import validation.UserValidator;
import validation.Validator;

public class StartApplication extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        RepositoryFactory factory = new RepositoryFactory();

        Validator<User> baseUserValidator = new UserValidator();
        Validator<User> usernameLength = user -> {
            if (user.getUsername() != null && user.getUsername().trim().length() < 3) {
                throw new ValidateException("Username must have at least 3 characters.");
            }
        };
        Validator<User> userValidator = baseUserValidator.andThen(usernameLength);
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        Repository<String, User> userRepo = factory.createUserRepository(userValidator);
        Repository<Tuple<String, String>, Friendship> friendshipRepo = factory.createFriendshipRepository(friendshipValidator);
        Repository<Long, FriendRequest> friendRequestRepo = factory.createFriendRequestRepository();

        UserService userService = new UserService(userRepo, friendshipRepo, userValidator);
        FriendshipService friendshipService = new FriendshipService(userRepo, friendshipRepo, friendshipValidator);
        FriendshipRequestService friendRequestService = new FriendshipRequestService(userRepo, friendshipRepo, friendRequestRepo, friendshipService);
        ReportService reportService = new ReportService(userRepo, friendshipRepo, friendRequestRepo);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/main-view.fxml"));
        Scene scene = new Scene(loader.load());

        MainController mainController = loader.getController();
        mainController.setServices(userService, friendshipService, friendRequestService, reportService, primaryStage, factory.getPageSize());

        primaryStage.setTitle("Social Network");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}