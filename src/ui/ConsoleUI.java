package ui;

import domain.User;
import exceptions.NetworkException;
import exceptions.RepositoryException;
import exceptions.ValidateException;
import repository.RepositoryType;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;
import utils.paging.Page;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final UserService userService;
    private final FriendshipService friendshipService;
    private final CommunityService communityService;
    private final RepositoryType repositoryType;
    private final int pageSize;
    private final Scanner scanner;

    public ConsoleUI(UserService userService, FriendshipService friendshipService, CommunityService communityService, RepositoryType repositoryType, int pageSize) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.communityService = communityService;
        this.repositoryType = repositoryType;
        this.pageSize = pageSize;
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
            if (repositoryType == RepositoryType.DATABASE) {
                System.out.println("9. Show friends of a user");
            }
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
                        User addedUser = userService.addUser(us, firstName, lastName);
                        System.out.println("User added: " + addedUser);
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
                        if (repositoryType == RepositoryType.DATABASE) {
                            showUsersPaginated();
                        } else {
                            userService.getAllUsers().forEach(System.out::println);
                        }
                        break;
                    case "8":
                        friendshipService.getAllFriendships().forEach(System.out::println);
                        break;
                    case "9":
                        if (repositoryType == RepositoryType.DATABASE) {
                            showFriendsPaginated();
                        } else {
                            System.out.println("Invalid option.");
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
            } catch (IllegalArgumentException | UnsupportedOperationException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private void showUsersPaginated() {
        int pageNumber = 0;
        while (true) {
            Page<User> page = userService.getUsersOnPage(pageNumber, pageSize);
            int totalPages = (page.getTotalNumberOfElements() + pageSize - 1) / pageSize;
            int currentDisplay = totalPages == 0 ? 0 : pageNumber + 1;

            System.out.println("Page " + currentDisplay + " from " + totalPages + ":");
            page.getElementsOnPage().forEach(u -> System.out.println("  " + u));

            System.out.print("[n]ext, [p]revious, [q]uit: ");
            switch (scanner.nextLine().trim().toLowerCase()) {
                case "n" -> {
                    if (pageNumber < totalPages - 1) {
                        pageNumber++;
                    } else {
                        System.out.println("Error, already at last page!");
                    }
                }
                case "p" -> {
                    if (pageNumber > 0) {
                        pageNumber--;
                    } else {
                        System.out.println("Error, already at first page!");
                    }
                }
                case "q" -> {
                    return;
                }
                default -> System.out.println("Unknown command");
            }
        }
    }

    private void showFriendsPaginated() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        int pageNumber = 0;
        while (true) {
            Page<User> page = friendshipService.getFriendsOnPage(username, pageNumber, pageSize);
            int totalPages = (page.getTotalNumberOfElements() + pageSize - 1) / pageSize;
            int currentDisplay = totalPages == 0 ? 0 : pageNumber + 1;

            System.out.println("Page " + currentDisplay + " from " + totalPages + ":");
            page.getElementsOnPage().forEach(f -> System.out.println("  " + f));

            System.out.print("[n]ext, [p]revious, [q]uit: ");
            switch (scanner.nextLine().trim().toLowerCase()) {
                case "n" -> {
                    if (pageNumber < totalPages - 1) {
                        pageNumber++;
                    } else {
                        System.out.println("Error, already at last page!");
                    }
                }
                case "p" -> {
                    if (pageNumber > 0) {
                        pageNumber--;
                    } else {
                        System.out.println("Error, already at first page!");
                    }
                }
                case "q" -> {
                    return;
                }
                default -> System.out.println("Unknown command");
            }
        }
    }
}