package service;

import domain.*;
import exceptions.NetworkException;
import repository.Repository;
import utils.observer.ChangeEventType;
import utils.observer.EntityChangeEvent;
import utils.observer.Observable;
import utils.observer.Observer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

/**
 * Service managing friend request workflows and notifying subscribed observers.
 */
public class FriendshipRequestService implements Observable<EntityChangeEvent<FriendRequest>> {
    private final Repository<String, User> userRepository;
    private final Repository<Tuple<String, String>, Friendship> friendshipRepository;
    private final Repository<Long, FriendRequest> friendRequestRepository;
    private final FriendshipService friendshipService;
    private final List<Observer<EntityChangeEvent<FriendRequest>>> observers = new ArrayList<>();

    /**
     * Constructs a new {@code FriendshipRequestService} with the required repositories and services.
     *
     * @param userRepository          repository for user lookup
     * @param friendshipRepository    repository for checking existing friendships
     * @param friendRequestRepository repository for persisting friend requests
     * @param friendshipService       service used to create friendships upon request approval
     */
    public FriendshipRequestService(Repository<String, User> userRepository,
                                    Repository<Tuple<String, String>, Friendship> friendshipRepository,
                                    Repository<Long, FriendRequest> friendRequestRepository,
                                    FriendshipService friendshipService) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.friendRequestRepository = friendRequestRepository;
        this.friendshipService = friendshipService;
    }

    /**
     * Sends a new friend request from one user to another after validating business rules.
     *
     * @param fromUsername the username of the sender
     * @param toUsername   the username of the recipient
     * @return the newly created {@link FriendRequest}
     * @throws IllegalArgumentException if either username is {@code null}
     * @throws NetworkException         if the sender and recipient are identical, either user does not exist,
     *                                  they are already friends, or a pending request already exists between them
     */
    public FriendRequest sendFriendRequest(String fromUsername, String toUsername) {
        if (fromUsername == null || toUsername == null) {
            throw new IllegalArgumentException("Usernames must not be null.");
        }
        if (fromUsername.equals(toUsername)) {
            throw new NetworkException("You cannot send a friend request to yourself.");
        }

        Optional.ofNullable(userRepository.find(fromUsername))
                .orElseThrow(() -> new NetworkException("User " + fromUsername + " does not exist."));
        Optional.ofNullable(userRepository.find(toUsername))
                .orElseThrow(() -> new NetworkException("User " + toUsername + " does not exist."));

        Friendship potentialFriendship = new Friendship(fromUsername, toUsername);
        if (friendshipRepository.find(potentialFriendship.getId()) != null) {
            throw new NetworkException("You are already friends with " + toUsername + ".");
        }

        boolean pendingExists = StreamSupport.stream(friendRequestRepository.findAll().spliterator(), false)
                .anyMatch(req -> req.getStatus() == FriendRequestsStatus.PENDING &&
                        ((req.getFrom().equals(fromUsername) && req.getTo().equals(toUsername)) ||
                                (req.getFrom().equals(toUsername) && req.getTo().equals(fromUsername))));

        if (pendingExists) {
            throw new NetworkException("A pending friend request already exists between " + fromUsername + " and " + toUsername + ".");
        }

        FriendRequest request = new FriendRequest(fromUsername, toUsername, FriendRequestsStatus.PENDING, LocalDateTime.now());
        friendRequestRepository.save(request);
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.ADD, request));
        return request;
    }

    /**
     * Approves a pending friend request, updates its status to {@code APPROVED}, and creates the friendship.
     *
     * @param requestId the identifier of the friend request to accept
     * @throws NetworkException if the request does not exist or is not in {@code PENDING} status
     */
    public void acceptFriendRequest(Long requestId) {
        FriendRequest request = Optional.ofNullable(friendRequestRepository.find(requestId))
                .orElseThrow(() -> new NetworkException("Friend request does not exist."));

        if (request.getStatus() != FriendRequestsStatus.PENDING) {
            throw new NetworkException("Only pending friend requests can be accepted.");
        }

        request.setStatus(FriendRequestsStatus.APPROVED);
        friendRequestRepository.update(request);
        friendshipService.addFriendship(request.getFrom(), request.getTo());
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.UPDATE, request));
    }

    /**
     * Declines a pending friend request and updates its status to {@code REJECTED}.
     *
     * @param requestId the identifier of the friend request to reject
     * @throws NetworkException if the request does not exist or is not in {@code PENDING} status
     */
    public void rejectFriendRequest(Long requestId) {
        FriendRequest request = Optional.ofNullable(friendRequestRepository.find(requestId))
                .orElseThrow(() -> new NetworkException("Friend request does not exist."));

        if (request.getStatus() != FriendRequestsStatus.PENDING) {
            throw new NetworkException("Only pending friend requests can be rejected.");
        }

        request.setStatus(FriendRequestsStatus.REJECTED);
        friendRequestRepository.update(request);
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.UPDATE, request));
    }

    /**
     * Deletes an existing friend request by its identifier.
     *
     * @param requestId the identifier of the friend request to cancel
     * @throws NetworkException if no friend request with the given identifier exists
     */
    public void cancelFriendRequest(Long requestId) {
        FriendRequest deleted = Optional.ofNullable(friendRequestRepository.delete(requestId))
                .orElseThrow(() -> new NetworkException("Friend request does not exist."));
        notifyObservers(new EntityChangeEvent<>(ChangeEventType.DELETE, deleted));
    }

    /**
     * Retrieves all friend requests received by the specified user.
     *
     * @param username the recipient's username
     * @return a list of {@link FriendRequest} objects addressed to {@code username}
     */
    public List<FriendRequest> getReceivedRequests(String username) {
        return StreamSupport.stream(friendRequestRepository.findAll().spliterator(), false)
                .filter(req -> req.getTo().equals(username))
                .toList();
    }

    /**
     * Retrieves all friend requests sent by the specified user.
     *
     * @param username the sender's username
     * @return a list of {@link FriendRequest} objects sent by {@code username}
     */
    public List<FriendRequest> getSentRequests(String username) {
        return StreamSupport.stream(friendRequestRepository.findAll().spliterator(), false)
                .filter(req -> req.getFrom().equals(username))
                .toList();
    }

    /**
     * Retrieves all stored friend requests.
     *
     * @return an {@link Iterable} containing all friend requests
     */
    public Iterable<FriendRequest> getAllRequests() {
        return friendRequestRepository.findAll();
    }

    /**
     * Registers an observer to be notified of friend request changes.
     *
     * @param e the observer to add
     */
    @Override
    public void addObserver(Observer<EntityChangeEvent<FriendRequest>> e) {
        observers.add(e);
    }

    /**
     * Unregisters a previously registered observer.
     *
     * @param e the observer to remove
     */
    @Override
    public void removeObserver(Observer<EntityChangeEvent<FriendRequest>> e) {
        observers.remove(e);
    }

    /**
     * Notifies all registered observers of a change event.
     *
     * @param t the change event to broadcast
     */
    @Override
    public void notifyObservers(EntityChangeEvent<FriendRequest> t) {
        observers.forEach(observer -> observer.update(t));
    }
}