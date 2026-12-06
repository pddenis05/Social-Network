package repository;

import domain.FriendRequest;
import domain.FriendRequestsStatus;
import exceptions.RepositoryException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC repository implementation for managing FriendRequest entities in PostgreSQL.
 */
public class FriendRequestDBRepository implements Repository<Long, FriendRequest> {
    private final String url;
    private final String username;
    private final String password;

    /**
     * Creates a new JDBC repository for friend requests.
     *
     * @param url      the database connection URL
     * @param username the database user
     * @param password the database password
     */
    public FriendRequestDBRepository(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    private FriendRequest extractEntity(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String from = rs.getString("from_username");
        String to = rs.getString("to_username");
        FriendRequestsStatus status = FriendRequestsStatus.valueOf(rs.getString("status"));
        LocalDateTime date = rs.getTimestamp("date").toLocalDateTime();
        return new FriendRequest(id, from, to, status, date);
    }

    /**
     * Finds a friend request by its unique identifier.
     *
     * @param id the identifier of the friend request
     * @return the matching {@link FriendRequest}, or {@code null} if not found
     * @throws IllegalArgumentException if {@code id} is {@code null}
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public FriendRequest find(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id must not be null");
        }
        String sql = """
                SELECT fr.id, u1.username AS from_username, u2.username AS to_username, fr.status, fr.date
                FROM friend_requests fr
                JOIN users u1 ON fr.from_id = u1.id
                JOIN users u2 ON fr.to_id = u2.id
                WHERE fr.id = ?
                """;
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractEntity(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RepositoryException("Database error while finding friend request: " + e.getMessage());
        }
    }

    /**
     * Retrieves all friend requests ordered by creation date descending.
     *
     * @return an {@link Iterable} of all stored {@link FriendRequest} entities
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Iterable<FriendRequest> findAll() {
        List<FriendRequest> requests = new ArrayList<>();
        String sql = """
                SELECT fr.id, u1.username AS from_username, u2.username AS to_username, fr.status, fr.date
                FROM friend_requests fr
                JOIN users u1 ON fr.from_id = u1.id
                JOIN users u2 ON fr.to_id = u2.id
                ORDER BY fr.date DESC
                """;
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                requests.add(extractEntity(rs));
            }
            return requests;
        } catch (SQLException e) {
            throw new RepositoryException("Database error while loading friend requests: " + e.getMessage());
        }
    }

    /**
     * Saves a new friend request to the database and populates its generated identifier.
     *
     * @param entity the {@link FriendRequest} to save
     * @return {@code null} if the entity was saved successfully, or the entity otherwise
     * @throws IllegalArgumentException if {@code entity} is {@code null}
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public FriendRequest save(FriendRequest entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must not be null");
        }
        String sql = """
                INSERT INTO friend_requests (from_id, to_id, status, date)
                VALUES (
                    (SELECT id FROM users WHERE username = ?),
                    (SELECT id FROM users WHERE username = ?),
                    ?, ?
                )
                """;
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entity.getFrom());
            ps.setString(2, entity.getTo());
            ps.setString(3, entity.getStatus().name());
            ps.setTimestamp(4, Timestamp.valueOf(entity.getDate()));

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                return entity;
            }
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong(1));
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RepositoryException("Database error while saving friend request: " + e.getMessage());
        }
    }

    /**
     * Deletes a friend request by its identifier.
     *
     * @param id the identifier of the friend request to delete
     * @return the deleted {@link FriendRequest}, or {@code null} if no matching record existed
     * @throws IllegalArgumentException if {@code id} is {@code null}
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public FriendRequest delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id must not be null");
        }
        FriendRequest existing = find(id);
        if (existing == null) {
            return null;
        }
        String sql = "DELETE FROM friend_requests WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
            return existing;
        } catch (SQLException e) {
            throw new RepositoryException("Database error while deleting friend request: " + e.getMessage());
        }
    }

    /**
     * Updates the status of an existing friend request in the database.
     *
     * @param entity the {@link FriendRequest} containing the updated status
     * @return {@code null} if the update succeeded, or the entity if no record was updated
     * @throws IllegalArgumentException if {@code entity} or its identifier is {@code null}
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public FriendRequest update(FriendRequest entity) {
        if (entity == null || entity.getId() == null) {
            throw new IllegalArgumentException("Entity and id must not be null");
        }
        String sql = "UPDATE friend_requests SET status = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, entity.getStatus().name());
            ps.setLong(2, entity.getId());
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0 ? null : entity;
        } catch (SQLException e) {
            throw new RepositoryException("Database error while updating friend request: " + e.getMessage());
        }
    }
}