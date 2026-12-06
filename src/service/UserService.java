package service;

import domain.Entity;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import exceptions.NetworkException;
import repository.PagingRepository;
import repository.Repository;
import utils.observer.ChangeEventType;
import utils.observer.EntityChangeEvent;
import utils.observer.Observable;
import utils.observer.Observer;
import utils.paging.Page;
import utils.paging.Pageable;
import validation.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

/**
 * Service managing user-related business operations
 */
public class UserService implements Observable<EntityChangeEvent<User>> {
    private final Repository<String, User> userRepository;
    private final Repository<Tuple<String, String>, Friendship> friendshipRepository;
    private final Validator<User> userValidator;
    private final List<Observer<EntityChangeEvent<User>>> observers = new ArrayList<>();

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
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.ADD,user));
        return user;
    }

    /**
     - Updates an existing user's first and last name.
     *
     - @param username  the unique username of the user to update
     - @param firstName the new first name
     - @param lastName  the new last name
     - @return the updated {@link User}
     - @throws exceptions.ValidateException if the updated user attributes violate validation constraints
     - @throws NetworkException if no user with the given username exists
     - @throws IllegalArgumentException if any argument is null
     */
    public User updateUser(String username, String firstName, String lastName) {
        User existing = Optional.ofNullable(userRepository.find(username))
                .orElseThrow(() -> new NetworkException("User with username: " + username + " does not exist."));
        User updated = new User(username, firstName, lastName);
        updated.setIdDb(existing.getIdDb());
        userValidator.validate(updated);
        userRepository.update(updated);
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.UPDATE, updated, existing));
        return updated;
    }

    /**
     * Removes an existing user and any associated friendships from the network.
     *
     * @param username the username of the user to be removed
     * @throws NetworkException if the user does not exist
     * @throws IllegalArgumentException if username is null
     */
    public void removeUser(String username) {
        User user = Optional.ofNullable(userRepository.find(username))
                .orElseThrow(() -> new NetworkException("User: " + username + " does not exist."));

        StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .filter(f -> f.getUsername1().equals(username) || f.getUsername2().equals(username))
                .map(Friendship::getId)
                .toList()
                .forEach(friendshipRepository::delete);
        userRepository.delete(username);
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.DELETE, user));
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
    @Override
    public void addObserver(Observer<EntityChangeEvent<User>> e)
    {
        observers.add(e);
    }

    @Override
    public void removeObserver(Observer<EntityChangeEvent<User>> e) {
        observers.remove(e);
    }

    @Override
    public void notifyObservers(EntityChangeEvent<User> t)
    {
        observers.forEach(observer -> observer.update(t));
    }
}