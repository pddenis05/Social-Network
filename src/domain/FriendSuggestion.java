package domain;

/**
 * Represents a friend suggestion along with the count of mutual friends.
 *
 * @param suggestedUser      the suggested {@link User}
 * @param mutualFriendsCount the number of mutual friends shared with the target user
 */
public record FriendSuggestion(User suggestedUser, long mutualFriendsCount) {
}