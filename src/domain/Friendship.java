package domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a symmetric friendship relation between two users.
 */
public class Friendship extends Entity<Tuple<String, String>> {
    private LocalDateTime date;

    public Friendship(String user1, String user2) {
        this(user1, user2, LocalDateTime.now());
    }

    public Friendship(String user1, String user2, LocalDateTime date) {
        if (user1.compareTo(user2) <= 0) {
            this.setId(new Tuple<>(user1, user2));
        } else {
            this.setId(new Tuple<>(user2, user1));
        }
        this.date = date;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getUsername1() {
        return getId().getLeft();
    }

    public String getUsername2() {
        return getId().getRight();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Friendship that = (Friendship) o;
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    @Override
    public String toString() {
        return "Friendship{" +
                "user1='" + getUsername1() + '\'' +
                ", user2='" + getUsername2() + '\'' +
                ", date='" + getDate() + '\'' +
                '}';
    }
}