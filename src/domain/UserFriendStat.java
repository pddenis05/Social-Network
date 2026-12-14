package domain;

/**
 * Represents a user along with their total number of friends.
 *
 * @param user        the {@link User} entity
 * @param friendCount the number of friends associated with the user
 */
public record UserFriendStat(User user, long friendCount) {
}