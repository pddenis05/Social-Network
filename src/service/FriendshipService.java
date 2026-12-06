package service;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import exceptions.NetworkException;
import repository.FriendshipDBRepository;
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

/**
 - Service managing friendship relations within the network
 */
public class FriendshipService implements Observable<EntityChangeEvent<Friendship>> {
    private final Repository<String, User> userRepository;
    private final Repository<Tuple<String, String>, Friendship> friendshipRepository;
    private final Validator<Friendship> friendshipValidator;
    private final List<Observer<EntityChangeEvent<Friendship>>> observers = new ArrayList<>();

    public FriendshipService(Repository<String, User> userRepository,
                             Repository<Tuple<String, String>, Friendship> friendshipRepository,
                             Validator<Friendship> friendshipValidator) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.friendshipValidator = friendshipValidator;
    }

    /**
     - Adds a friendship relation between two existing users.
     *
     - @param username1 the username of the first user
     - @param username2 the username of the second user
     - @throws exceptions.ValidateException if the friendship fails entity validation rules
     - @throws NetworkException if either user does not exist or they are already friends
     - @throws IllegalArgumentException if either username is null
     */
    public void addFriendship(String username1, String username2) {
        Optional.ofNullable(userRepository.find(username1))
                .orElseThrow(() -> new NetworkException("User " + username1 + " does not exist."));

        Optional.ofNullable(userRepository.find(username2))
                .orElseThrow(() -> new NetworkException("User " + username2 + " does not exist."));

        Friendship friendship = new Friendship(username1, username2);
        friendshipValidator.validate(friendship);

        Optional.ofNullable(friendshipRepository.find(friendship.getId()))
                .ifPresent(f -> {
                    throw new NetworkException("The friendship already exists.");
                });
        friendshipRepository.save(friendship);
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.ADD, friendship));
    }

    /**
     - Removes an existing friendship relation between two users.
     *
     - @param username1 the username of the first user
     - @param username2 the username of the second user
     - @throws NetworkException if either user does not exist or they are not friends
     - @throws IllegalArgumentException if either username is null
     */
    public void removeFriendship(String username1, String username2) {
        Friendship friendship = new Friendship(username1, username2);
        Optional.ofNullable(friendshipRepository.delete(friendship.getId()))
                .orElseThrow(() -> new NetworkException("The friendship does not exist."));
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.DELETE, friendship));
    }

    /**
     - Retrieves all active friendships in the network.
     *
     - @return an iterable collection of all friendships
     */
    public Iterable<Friendship> getAllFriendships() {
        return friendshipRepository.findAll();
    }


    /**
     - Retrieves a paginated list of friends for a specific user.
     - Supported only when using {@link FriendshipDBRepository} (DATABASE mode).
     *
     - @param username   the unique username of the user whose friends are queried
     - @param pageNumber zero-based page index (must be equal or bigger than 0)
     - @param pageSize   maximum number of friends per page (must be bigger than 0)
     - @return a {@link Page} containing the user's friends on the requested page and the total count
     - @throws IllegalArgumentException      if username is null/blank, user does not exist, pageNumber smaller than 0, or pageSize equal or smaller than 0
     - @throws UnsupportedOperationException if the configured repository does not support pagination
     */
    public Page<User> getFriendsOnPage(String username, int pageNumber, int pageSize) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        Pageable pageable = new Pageable(pageNumber, pageSize);

        User user = userRepository.find(username);
        if (user == null) {
            throw new IllegalArgumentException("User '" + username + "' does not exist.");
        }
        if (user.getIdDb() == null) {
            throw new UnsupportedOperationException("Pagination is only supported in DATABASE mode.");
        }

        if (friendshipRepository instanceof FriendshipDBRepository) {
            return ((FriendshipDBRepository) friendshipRepository).findFriendsOnPage(user.getIdDb(), pageable);
        }
        throw new UnsupportedOperationException("Pagination is only supported in DATABASE mode.");
    }

    @Override
    public void addObserver(Observer<EntityChangeEvent<Friendship>> e) {
        observers.add(e);
    }

    @Override
    public void removeObserver(Observer<EntityChangeEvent<Friendship>> e) {
        observers.remove(e);
    }

    @Override
    public void notifyObservers(EntityChangeEvent<Friendship> t) {
        observers.forEach(observer -> observer.update(t));
    }
}