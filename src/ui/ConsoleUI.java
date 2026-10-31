package ui;

import domain.Friendship;
import domain.User;
import exceptions.NetworkException;
import exceptions.RepositoryException;
import exceptions.ValidateException;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;

import java.util.List;
import java.util.Scanner;

/**
 * Class that handles the menu and the interaction between user and the app.
 */
public class ConsoleUI {
    private final UserService userService;
    private final FriendshipService friendshipService;
    private final CommunityService communityService;
    private final Scanner scanner;

    public ConsoleUI(UserService userService, FriendshipService friendshipService, CommunityService communityService) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.communityService = communityService;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        while (true) {
            System.out.println("\n1. Add user");
            System.out.println("2. Delete user");
            System.out.println("3. Add friendship");
            System.out.println("4. Delete friendship");
            System.out.println("5. Number of communities");
            System.out.println("6. Most sociable community");
            System.out.println("7. Show all users");
            System.out.println("8. Show all friendships");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String option = scanner.nextLine().trim();
            try {
                switch (option) {
                    case "1":
                        System.out.print("Username: ");
                        String us = scanner.nextLine().trim();
                        System.out.print("First name: ");
                        String firstName = scanner.nextLine().trim();
                        System.out.print("Last name: ");
                        String lastName = scanner.nextLine().trim();
                        userService.addUser(us, firstName, lastName);
                        System.out.println("User added.");
                        break;
                    case "2":
                        System.out.print("Username of the user to be deleted: ");
                        String username = scanner.nextLine().trim();
                        userService.removeUser(username);
                        System.out.println("User deleted.");
                        break;
                    case "3":
                        System.out.print("Username 1: ");
                        String userAdd1 = scanner.nextLine().trim();
                        System.out.print("Username 2: ");
                        String userAdd2 = scanner.nextLine().trim();
                        friendshipService.addFriendship(userAdd1, userAdd2);
                        System.out.println("Friendship added.");
                        break;
                    case "4":
                        System.out.print("Username 1: ");
                        String userDelete1 = scanner.nextLine().trim();
                        System.out.print("Username 2: ");
                        String userDelete2 = scanner.nextLine().trim();
                        friendshipService.removeFriendship(userDelete1, userDelete2);
                        System.out.println("Friendship deleted.");
                        break;
                    case "5":
                        System.out.println("The number of communities is: " + communityService.getNumberOfCommunities());
                        break;
                    case "6":
                        List<String> community = communityService.getMostSociableCommunity();
                        System.out.println("The most sociable community has the users: " + community);
                        break;
                    case "7":
                        for (User u : userService.getAllUsers()) {
                            System.out.println(u);
                        }
                        break;
                    case "8":
                        for (Friendship f : friendshipService.getAllFriendships()) {
                            System.out.println(f);
                        }
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (ValidateException e) {
                System.out.println("Validation error: " + e.getMessage());
            } catch (NetworkException e) {
                System.out.println("Network error: " + e.getMessage());
            } catch (RepositoryException e) {
                System.out.println("Persistence error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }
}