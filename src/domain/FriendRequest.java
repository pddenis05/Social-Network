package domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a friend request sent from one user to another.
 */
public class FriendRequest extends Entity<Long> {
    private final String from;
    private final String to;
    private FriendRequestsStatus status;
    private final LocalDateTime date;

    public FriendRequest(String from, String to, FriendRequestsStatus status, LocalDateTime date) {
        this.from = from;
        this.to = to;
        this.date = date;
        this.status = status;
    }

    public FriendRequest(Long id, String from, String to, FriendRequestsStatus status, LocalDateTime date)
    {
        this(from, to, status, date);
        setId(id);
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public FriendRequestsStatus getStatus() {
        return status;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setStatus(FriendRequestsStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FriendRequest that)) return false;
        return Objects.equals(getId(), that.getId()) &&
                Objects.equals(from, that.from) &&
                Objects.equals(to, that.to) &&
                status == that.status &&
                Objects.equals(date, that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), from, to, status, date);
    }

    @Override
    public String toString() {
        return "FriendRequest{" +
                "id=" + getId() +
                ", from='" + from + '\'' +
                ", to='" + to + '\'' +
                ", status=" + status +
                ", date=" + date +
                '}';
    }
}
