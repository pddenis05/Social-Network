package domain;

/**
 * Represents the count of friend requests for a given status.
 *
 * @param status the {@link FriendRequestsStatus} category
 * @param count  the total number of requests with this status
 */
public record RequestStatusStat(FriendRequestsStatus status, long count) {
}