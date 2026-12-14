package service;

import domain.*;
import exceptions.NetworkException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.Repository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link FriendshipRequestService} using Mockito mocks.
 */
@ExtendWith(MockitoExtension.class)
class FriendshipRequestServiceTest {

    @Mock
    private Repository<String, User> userRepository;

    @Mock
    private Repository<Tuple<String, String>, Friendship> friendshipRepository;

    @Mock
    private Repository<Long, FriendRequest> friendRequestRepository;

    @Mock
    private FriendshipService friendshipService;

    private FriendshipRequestService requestService;

    @BeforeEach
    void setUp() {
        requestService = new FriendshipRequestService(
                userRepository,
                friendshipRepository,
                friendRequestRepository,
                friendshipService
        );
    }

    @Test
    void sendFriendRequest_toSelf_throwsNetworkException() {
        assertThrows(NetworkException.class, () ->
                requestService.sendFriendRequest("alice", "alice")
        );

        verify(friendRequestRepository, never()).save(any());
        verifyNoInteractions(friendshipService);
    }

    @Test
    void sendFriendRequest_duplicatePendingRequest_throwsNetworkException() {
        User alice = new User("alice", "Alice", "Pop");
        User bob = new User("bob", "Bob", "Ionescu");
        FriendRequest existingPending = new FriendRequest(1L, "alice", "bob", FriendRequestsStatus.PENDING, LocalDateTime.now());

        when(userRepository.find("alice")).thenReturn(alice);
        when(userRepository.find("bob")).thenReturn(bob);
        when(friendshipRepository.find(new Tuple<>("alice", "bob"))).thenReturn(null);
        when(friendRequestRepository.findAll()).thenReturn(List.of(existingPending));

        assertThrows(NetworkException.class, () ->
                requestService.sendFriendRequest("alice", "bob")
        );

        assertThrows(NetworkException.class, () ->
                requestService.sendFriendRequest("bob", "alice")
        );

        verify(friendRequestRepository, never()).save(any());
    }

    @Test
    void acceptFriendRequest_validPendingRequest_updatesStatusToApprovedAndCreatesFriendship() {
        FriendRequest pendingRequest = new FriendRequest(10L, "alice", "bob", FriendRequestsStatus.PENDING, LocalDateTime.now());
        when(friendRequestRepository.find(10L)).thenReturn(pendingRequest);

        requestService.acceptFriendRequest(10L);

        assertEquals(FriendRequestsStatus.APPROVED, pendingRequest.getStatus());
        verify(friendRequestRepository).update(pendingRequest);
        verify(friendshipService).addFriendship("alice", "bob");
    }

    @Test
    void rejectFriendRequest_validPendingRequest_updatesStatusToRejectedAndDoesNotCreateFriendship() {
        FriendRequest pendingRequest = new FriendRequest(20L, "alice", "bob", FriendRequestsStatus.PENDING, LocalDateTime.now());
        when(friendRequestRepository.find(20L)).thenReturn(pendingRequest);

        requestService.rejectFriendRequest(20L);

        assertEquals(FriendRequestsStatus.REJECTED, pendingRequest.getStatus());
        verify(friendRequestRepository).update(pendingRequest);
        verify(friendshipService, never()).addFriendship(any(), any());
        verify(friendshipRepository, never()).save(any());
    }

    @Test
    void sendFriendRequest_validUsers_savesPendingRequest() {
        User alice = new User("alice", "Alice", "Pop");
        User bob = new User("bob", "Bob", "Ionescu");

        when(userRepository.find("alice")).thenReturn(alice);
        when(userRepository.find("bob")).thenReturn(bob);
        when(friendshipRepository.find(new Tuple<>("alice", "bob"))).thenReturn(null);
        when(friendRequestRepository.findAll()).thenReturn(List.of());

        FriendRequest created = requestService.sendFriendRequest("alice", "bob");

        assertNotNull(created);
        assertEquals("alice", created.getFrom());
        assertEquals("bob", created.getTo());
        assertEquals(FriendRequestsStatus.PENDING, created.getStatus());
        verify(friendRequestRepository).save(created);
    }

    @Test
    void sendFriendRequest_alreadyFriends_throwsNetworkException() {
        User alice = new User("alice", "Alice", "Pop");
        User bob = new User("bob", "Bob", "Ionescu");
        Friendship existingFriendship = new Friendship("alice", "bob");

        when(userRepository.find("alice")).thenReturn(alice);
        when(userRepository.find("bob")).thenReturn(bob);
        when(friendshipRepository.find(new Tuple<>("alice", "bob"))).thenReturn(existingFriendship);

        assertThrows(NetworkException.class, () ->
                requestService.sendFriendRequest("alice", "bob")
        );

        verify(friendRequestRepository, never()).save(any());
    }
}