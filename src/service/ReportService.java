package service;

import domain.*;
import repository.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Service responsible for generating analytical reports using Java Streams.
 */
public class ReportService {
    private final Repository<String, User> userRepository;
    private final Repository<Tuple<String, String>, Friendship> friendshipRepository;
    private final Repository<Long, FriendRequest> friendRequestRepository;

    /**
     * Constructs a new {@code ReportService} with the required repositories.
     *
     * @param userRepository          repository providing user data
     * @param friendshipRepository    repository providing friendship data
     * @param friendRequestRepository repository providing friend request data
     */
    public ReportService(Repository<String, User> userRepository,
                         Repository<Tuple<String, String>, Friendship> friendshipRepository,
                         Repository<Long, FriendRequest> friendRequestRepository) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
        this.friendRequestRepository = friendRequestRepository;
    }

    /**
     * R1: Retrieves chronological activity (created friendships and sent/received friend requests)
     * for a given user within the inclusive date interval [{@code startDate}, {@code endDate}].
     *
     * @param username  the username of the target user
     * @param startDate the start date of the interval (inclusive)
     * @param endDate   the end date of the interval (inclusive)
     * @return a chronologically sorted list of {@link ActivityHistoryItem} records
     * @throws IllegalArgumentException if {@code username}, {@code startDate}, or {@code endDate} is {@code null},
     *                                  or if {@code startDate} is after {@code endDate}
     */
    public List<ActivityHistoryItem> getActivityHistory(String username, LocalDate startDate, LocalDate endDate) {
        if (username == null || startDate == null || endDate == null) {
            throw new IllegalArgumentException("Username and date interval bounds must not be null.");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date must not be after end date.");
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        Stream<ActivityHistoryItem> friendshipStream = StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .filter(f -> f.getUsername1().equals(username) || f.getUsername2().equals(username))
                .filter(f -> f.getDate() != null && !f.getDate().isBefore(startDateTime) && !f.getDate().isAfter(endDateTime))
                .map(f -> {
                    String other = f.getUsername1().equals(username) ? f.getUsername2() : f.getUsername1();
                    return new ActivityHistoryItem("FRIENDSHIP", other, "ACTIVE", f.getDate());
                });

        Stream<ActivityHistoryItem> requestStream = StreamSupport.stream(friendRequestRepository.findAll().spliterator(), false)
                .filter(req -> req.getFrom().equals(username) || req.getTo().equals(username))
                .filter(req -> req.getDate() != null && !req.getDate().isBefore(startDateTime) && !req.getDate().isAfter(endDateTime))
                .map(req -> req.getFrom().equals(username)
                        ? new ActivityHistoryItem("SENT_REQUEST", req.getTo(), req.getStatus().name(), req.getDate())
                        : new ActivityHistoryItem("RECEIVED_REQUEST", req.getFrom(), req.getStatus().name(), req.getDate()));

        return Stream.concat(friendshipStream, requestStream)
                .sorted(Comparator.comparing(ActivityHistoryItem::date))
                .collect(Collectors.toList());
    }

    /**
     * R2: Retrieves the top {@code n} users ranked descending by friend count,
     * breaking ties ascending by last name, first name, and username.
     *
     * @param n the maximum number of top users to return
     * @return a sorted list of up to {@code n} {@link UserFriendStat} records
     * @throws IllegalArgumentException if {@code n} is less than 1
     */
    public List<UserFriendStat> getTopNUsersByFriends(int n) {
        if (n < 1) {
            throw new IllegalArgumentException("Top N limit must be at least 1.");
        }

        Map<String, Set<String>> adjacencyMap = buildFriendshipAdjacencyMap();

        return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .map(user -> new UserFriendStat(
                        user,
                        adjacencyMap.getOrDefault(user.getUsername(), Collections.emptySet()).size()
                ))
                .sorted(Comparator.comparingLong(UserFriendStat::friendCount).reversed()
                        .thenComparing(stat -> stat.user().getLastName(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(stat -> stat.user().getFirstName(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(stat -> stat.user().getUsername()))
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * R3: Computes friend suggestions (friends of friends who are not already friends with {@code username}),
     * ordered descending by the number of mutual friends.
     *
     * @param username the username for whom suggestions are generated
     * @return a list of {@link FriendSuggestion} records sorted by mutual friend count descending
     * @throws IllegalArgumentException if {@code username} is {@code null}
     */
    public List<FriendSuggestion> getFriendSuggestions(String username) {
        if (username == null) {
            throw new IllegalArgumentException("Username must not be null.");
        }

        Map<String, Set<String>> adjacencyMap = buildFriendshipAdjacencyMap();
        Set<String> directFriends = adjacencyMap.getOrDefault(username, Collections.emptySet());

        if (directFriends.isEmpty()) {
            return Collections.emptyList();
        }

        Map<String, User> usersByUsername = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .collect(Collectors.toMap(User::getUsername, Function.identity(), (u1, u2) -> u1));

        Map<String, Long> mutualFriendCounts = directFriends.stream()
                .flatMap(friend -> adjacencyMap.getOrDefault(friend, Collections.emptySet()).stream())
                .filter(candidate -> !candidate.equals(username) && !directFriends.contains(candidate))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        return mutualFriendCounts.entrySet().stream()
                .filter(entry -> usersByUsername.containsKey(entry.getKey()))
                .map(entry -> new FriendSuggestion(usersByUsername.get(entry.getKey()), entry.getValue()))
                .sorted(Comparator.comparingLong(FriendSuggestion::mutualFriendsCount).reversed()
                        .thenComparing(s -> s.suggestedUser().getLastName(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(s -> s.suggestedUser().getFirstName(), String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    /**
     * R4 (part 1): Aggregates the total number of friend requests grouped by their {@link FriendRequestsStatus}.
     *
     * @return a list of {@link RequestStatusStat} records covering all defined statuses
     */
    public List<RequestStatusStat> getRequestStatusStats() {
        Map<FriendRequestsStatus, Long> countsByStatus = StreamSupport.stream(friendRequestRepository.findAll().spliterator(), false)
                .collect(Collectors.groupingBy(FriendRequest::getStatus, Collectors.counting()));

        return Arrays.stream(FriendRequestsStatus.values())
                .map(status -> new RequestStatusStat(status, countsByStatus.getOrDefault(status, 0L)))
                .collect(Collectors.toList());
    }

    /**
     * R4 (part 2): Aggregates the number of newly created friendships grouped chronologically by month.
     *
     * @return a chronologically sorted list of {@link MonthlyFriendshipStat} records
     */
    public List<MonthlyFriendshipStat> getMonthlyFriendshipStats() {
        Map<YearMonth, Long> countsByMonth = StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .filter(f -> f.getDate() != null)
                .collect(Collectors.groupingBy(f -> YearMonth.from(f.getDate()), Collectors.counting()));

        return countsByMonth.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new MonthlyFriendshipStat(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    private Map<String, Set<String>> buildFriendshipAdjacencyMap() {
        return StreamSupport.stream(friendshipRepository.findAll().spliterator(), false)
                .flatMap(f -> Stream.of(
                        Map.entry(f.getUsername1(), f.getUsername2()),
                        Map.entry(f.getUsername2(), f.getUsername1())
                ))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toSet())
                ));
    }
}