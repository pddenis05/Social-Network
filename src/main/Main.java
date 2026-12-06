package main;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import exceptions.ValidateException;
import repository.Repository;
import repository.RepositoryFactory;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;
import ui.ConsoleUI;
import validation.FriendshipValidator;
import validation.UserValidator;
import validation.Validator;

public class Main {
    public static void main(String[] args) {
        RepositoryFactory factory = new RepositoryFactory();

        Validator<User> baseUserValidator = new UserValidator();
        Validator<User> usernameLength = user ->{
            if(user.getUsername()!=null && user.getUsername().trim().length()<3)
                throw new ValidateException("Username must have at least 3 characters.");
        };
        Validator<User> userValidator = baseUserValidator.andThen(usernameLength);
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        Repository<String, User> userRepo = factory.createUserRepository(userValidator);
        Repository<Tuple<String, String>, Friendship> friendshipRepo = factory.createFriendshipRepository(friendshipValidator);

        UserService userService = new UserService(userRepo, friendshipRepo, userValidator);
        FriendshipService friendshipService = new FriendshipService(userRepo, friendshipRepo, friendshipValidator);
        CommunityService communityService = new CommunityService(userRepo, friendshipRepo);

        ConsoleUI ui = new ConsoleUI(userService, friendshipService, communityService, factory.getRepositoryType(), factory.getPageSize());
        ui.run();
    }
}