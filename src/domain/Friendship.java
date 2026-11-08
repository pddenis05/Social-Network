package domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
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
    public static Friendship fromCsv(String line) {
        String[] tokens = line.split(";");
        if (tokens.length < 3) {
            throw new IllegalArgumentException("Invalid friendship row, expected 3 fields.");
        }
        String user1 = tokens[0].trim();
        String user2 = tokens[1].trim();
        try {
            LocalDateTime date = LocalDateTime.parse(tokens[2].trim());
            return new Friendship(user1, user2, date);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format: " + tokens[2], e);
        }
    }

    public static String toCsv(Friendship entity) {
        return entity.getUsername1() + ";" + entity.getUsername2() + ";" + entity.getDate();
    }
}