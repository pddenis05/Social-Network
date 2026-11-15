package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import exceptions.NetworkException;
import repository.Repository;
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
}