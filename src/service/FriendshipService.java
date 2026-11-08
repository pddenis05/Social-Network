package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import exceptions.NetworkException;
import repository.Repository;
import validation.Validator;

import java.util.Optional;

/**
 * Service managing friendship relations within the network
 */
public class FriendshipService {
    private final Repository<String, User> userRepository;
    private final Repository<Tuple<String, String>, Friendship> friendshipRepository;
    private final Validator<Friendship> friendshipValidator;

    public FriendshipService(Repository<String, User> userRepository,
                             Repository<Tuple<String, String>, Friendship> friendshipRepository,
                             Validator<Friendship> friendshipValidator) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.friendshipValidator = friendshipValidator;
    }

    /**
     * Adds a friendship relation between two existing users.
     *
     * @param username1 the username of the first user
     * @param username2 the username of the second user
     * @throws exceptions.ValidateException if the friendship fails entity validation rules
     * @throws NetworkException if either user does not exist or they are already friends
     * @throws IllegalArgumentException if either username is null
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
    }

    /**
     * Removes an existing friendship relation between two users.
     *
     * @param username1 the username of the first user
     * @param username2 the username of the second user
     * @throws NetworkException if either user does not exist or they are not friends
     * @throws IllegalArgumentException if either username is null
     */
    public void removeFriendship(String username1, String username2) {
        Friendship friendship = new Friendship(username1, username2);
        Optional.ofNullable(friendshipRepository.delete(friendship.getId()))
                .orElseThrow(() -> new NetworkException("The friendship does not exist."));
    }

    /**
     * Retrieves all active friendships in the network.
     *
     * @return an iterable collection of all friendships
     */
    public Iterable<Friendship> getAllFriendships() {
        return friendshipRepository.findAll();
    }
}