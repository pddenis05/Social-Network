package domain;

import java.time.LocalDateTime;

/**
 * Represents a chronological activity entry (friendship creation or friend request) for a user.
 *
 * @param type        the type of activity (e.g., {@code FRIENDSHIP}, {@code SENT_REQUEST}, {@code RECEIVED_REQUEST})
 * @param otherUser   the username of the other participant
 * @param status      the status of the activity (e.g., {@code ACTIVE}, {@code PENDING}, {@code APPROVED}, {@code REJECTED})
 * @param date        the timestamp when the activity occurred
 */
public record ActivityHistoryItem(String type, String otherUser, String status, LocalDateTime date) {
}