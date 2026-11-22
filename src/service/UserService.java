package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import exceptions.NetworkException;
import repository.PagingRepository;
import repository.Repository;
import utils.paging.Page;
import utils.paging.Pageable;
import validation.Validator;

import java.util.Optional;
import java.util.stream.StreamSupport;

/**
 * Service managing user-related business operations
 */
public class UserService {
    private final Repository<String, User> userRepository;
    private final Repository<Tuple<String, String>, Friendship> friendshipRepository;
    private final Validator<User> userValidator;

    public UserService(Repository<String, User> userRepository,
                       Repository<Tuple<String, String>, Friendship> friendshipRepository,
                       Validator<User> userValidator) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.userValidator = userValidator;
    }

    /**
     * Adds a new user to the network.
     *
     * @param username the unique username
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @throws exceptions.ValidateException if user attributes violate validation constraints
     * @throws NetworkException if a user with the same username already exists
     * @throws IllegalArgumentException if any argument is null
     */
    public User addUser(String username, String firstName, String lastName) {
        Optional.ofNullable(userRepository.find(username)).ifPresent(existing-> {throw new NetworkException("User with username: " + username + " already exists");
        });
        User user = new User(username, firstName, lastName);
        userValidator.validate(user);
        userRepository.save(user);
        return user;
    }

    /**
     * Removes an existing user and any associated friendships from the network.
     *
     * @param username the username of the user to be removed
     * @throws NetworkException if the user does not exist
     * @throws IllegalArgumentException if username is null
     */
    public void removeUser(String username) {
        Optional.ofNullable(userRepository.find(username)).orElseThrow(()->new NetworkException("User: " + username + "does not exist." ));

        StreamSupport.stream(friendshipRepository.findAll().spliterator(),false).filter(f->f.getUsername1().equals(username) || f.getUsername2().equals(username))
                        .map(Friendship::getId).toList().forEach(friendshipRepository::delete);
        userRepository.delete(username);
    }

    /**
     * Retrieves all users currently in the network.
     *
     * @return an iterable collection of all users
     */
    public Iterable<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Retrieves a paginated slice of users.
     * Supported only when the repository implements {@link PagingRepository} (DATABASE mode).
     *
     * @param pageNumber zero-based page index (must be equal or bigger than 0)
     * @param pageSize   maximum number of users per page (must be bigger than 0)
     * @return a {@link Page} containing the users on the requested page and the total count
     * @throws IllegalArgumentException      if pageNumber smaller than 0 or pageSize equal or smaller than 0
     * @throws UnsupportedOperationException if the configured repository does not support pagination
     */
    public Page<User> getUsersOnPage(int pageNumber, int pageSize) {
        Pageable pageable = new Pageable(pageNumber, pageSize);
        if (userRepository instanceof PagingRepository) {
            return ((PagingRepository<String, User>) userRepository).findAllOnPage(pageable);
        }
        throw new UnsupportedOperationException("Pagination is only supported in DATABASE mode.");
    }
}