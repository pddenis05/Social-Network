import domain.Friendship;
import domain.Tuple;
import domain.User;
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

        Validator<User> userValidator = new UserValidator();
        Validator<Friendship> friendshipValidator = new FriendshipValidator();

        Repository<String, User> userRepo = factory.createUtilizatorRepository(userValidator);
        Repository<Tuple<String, String>, Friendship> friendshipRepo = factory.createPrietenieRepository(friendshipValidator);

        UserService userService = new UserService(userRepo, friendshipRepo, userValidator);
        FriendshipService friendshipService = new FriendshipService(userRepo, friendshipRepo, friendshipValidator);
        CommunityService communityService = new CommunityService(userRepo, friendshipRepo);

        ConsoleUI ui = new ConsoleUI(userService, friendshipService, communityService);
        ui.run();
    }
}