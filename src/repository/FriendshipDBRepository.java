package repository;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import exceptions.RepositoryException;
import utils.paging.Page;
import utils.paging.Pageable;
import validation.Validator;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * PostgreSQL JDBC repository implementation for {@link Friendship} entities.
 */
public class FriendshipDBRepository implements Repository<Tuple<String, String>, Friendship> {
    private final Validator<Friendship> validator;
    private final String url;
    private final String username;
    private final String password;

    /**
     * Constructs a database-backed friendship repository.
     *
     * @param validator the validator applied before saving or updating friendships
     * @param url       the JDBC database URL
     * @param username  the database user
     * @param password  the database password
     */
    public FriendshipDBRepository(Validator<Friendship> validator, String url, String username, String password) {
        this.validator = Objects.requireNonNull(validator, "Validator cannot be null.");
        this.url = Objects.requireNonNull(url, "Database URL cannot be null.");
        this.username = Objects.requireNonNull(username, "Database username cannot be null.");
        this.password = Objects.requireNonNull(password, "Database password cannot be null.");
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    private Long resolveUserDbId(Connection connection, String userLogin) throws SQLException {
        String sql = "SELECT id FROM users WHERE username = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userLogin);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong("id") : null;
            }
        }
    }

    private Friendship extractFriendship(ResultSet rs) throws SQLException {
        String user1 = rs.getString("user1");
        String user2 = rs.getString("user2");
        LocalDateTime friendsFrom = rs.getTimestamp("friends_from").toLocalDateTime();
        return new Friendship(user1, user2, friendsFrom);
    }

    /**
     * Finds a symmetric friendship between two usernames.
     *
     * @param id the tuple of two usernames, must not be null
     * @return the matching {@link Friendship}, or null if not found
     * @throws IllegalArgumentException if id or either username is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Friendship find(Tuple<String, String> id) {
        if (id == null || id.getLeft() == null || id.getRight() == null) {
            throw new IllegalArgumentException("Friendship id and usernames cannot be null.");
        }

        String sql = "SELECT u1.username AS user1, u2.username AS user2, f.friends_from " +
                "FROM friendships f " +
                "JOIN users u1 ON f.id1 = u1.id " +
                "JOIN users u2 ON f.id2 = u2.id " +
                "WHERE (u1.username = ? AND u2.username = ?) OR (u1.username = ? AND u2.username = ?)";

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id.getLeft());
            ps.setString(2, id.getRight());
            ps.setString(3, id.getRight());
            ps.setString(4, id.getLeft());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractFriendship(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw RepositoryException.translateSqlException("finding friendship", e);        }
    }

    /**
     * Retrieves all friendships stored in the database.
     *
     * @return an iterable containing all persisted {@link Friendship} entities
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Iterable<Friendship> findAll() {
        List<Friendship> friendships = new ArrayList<>();
        String sql = "SELECT u1.username AS user1, u2.username AS user2, f.friends_from " +
                "FROM friendships f " +
                "JOIN users u1 ON f.id1 = u1.id " +
                "JOIN users u2 ON f.id2 = u2.id";

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                friendships.add(extractFriendship(rs));
            }
            return friendships;
        } catch (SQLException e) {
            throw RepositoryException.translateSqlException("retrieving all friendships", e);        }
    }

    /**
     * Retrieves a paginated list of friends for a given user using a single SQL query with JOIN.
     *
     * @param userId   the numeric database identifier of the user
     * @param pageable the pagination parameters
     * @return a {@link Page} of {@link User} objects representing the user's friends
     * @throws IllegalArgumentException if userId or pageable is null
     * @throws RepositoryException      if a database access error occurs
     */
    public Page<User> findFriendsOnPage(Long userId, Pageable pageable) {
        if (userId == null) {
            throw new IllegalArgumentException("User database id cannot be null.");
        }
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null.");
        }

        String sql = "SELECT u.id, u.username, u.first_name, u.last_name, COUNT(*) OVER() AS total_count " +
                "FROM friendships f " +
                "JOIN users u ON u.id = CASE WHEN f.id1 = ? THEN f.id2 ELSE f.id1 END " +
                "WHERE f.id1 = ? OR f.id2 = ? " +
                "ORDER BY u.id LIMIT ? OFFSET ?";

        List<User> friends = new ArrayList<>();
        int totalCount = 0;

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, userId);
            ps.setLong(3, userId);
            ps.setInt(4, pageable.getPageSize());
            ps.setInt(5, pageable.getPageNumber() * pageable.getPageSize());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (totalCount == 0) {
                        totalCount = rs.getInt("total_count");
                    }
                    friends.add(new User(
                            rs.getLong("id"),
                            rs.getString("username"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    ));
                }
            }
            return new Page<>(friends, totalCount);
        } catch (SQLException e) {
            throw RepositoryException.translateSqlException("retrieving friends page", e);
        }
    }

    /**
     * Validates and persists a new friendship, enforcing {@code id1 < id2} on database foreign keys.
     *
     * @param entity the friendship entity to save, must not be null
     * @return null if saved successfully, or the existing friendship if it already exists
     * @throws IllegalArgumentException if entity is null
     * @throws RepositoryException      if users do not exist or a database access error occurs
     */
    @Override
    public Friendship save(Friendship entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Friendship entity cannot be null.");
        }
        validator.validate(entity);

        Friendship existing = find(entity.getId());
        if (existing != null) {
            return existing;
        }

        String insertSql = "INSERT INTO friendships (id1, id2, friends_from) VALUES (?, ?, ?)";
        try (Connection connection = getConnection()) {
            Long dbId1 = resolveUserDbId(connection, entity.getUsername1());
            Long dbId2 = resolveUserDbId(connection, entity.getUsername2());

            if (dbId1 == null || dbId2 == null) {
                throw new RepositoryException("Cannot create friendship: one or both users do not exist in the database.");
            }

            long minId = Math.min(dbId1, dbId2);
            long maxId = Math.max(dbId1, dbId2);

            try (PreparedStatement ps = connection.prepareStatement(insertSql)) {
                ps.setLong(1, minId);
                ps.setLong(2, maxId);
                ps.setTimestamp(3, Timestamp.valueOf(entity.getDate()));
                ps.executeUpdate();
            }
            return null;
        } catch (SQLException e) {
            throw RepositoryException.translateSqlException("saving friendship", e);        }
    }

    /**
     * Deletes a friendship between two usernames.
     *
     * @param id the tuple of two usernames identifying the friendship, must not be null
     * @return the removed {@link Friendship}, or null if no such friendship exists
     * @throws IllegalArgumentException if id or either username is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Friendship delete(Tuple<String, String> id) {
        if (id == null || id.getLeft() == null || id.getRight() == null) {
            throw new IllegalArgumentException("Friendship id and usernames cannot be null.");
        }

        Friendship existing = find(id);
        if (existing == null) {
            return null;
        }

        String deleteSql = "DELETE FROM friendships WHERE id1 = ? AND id2 = ?";
        try (Connection connection = getConnection()) {
            Long dbId1 = resolveUserDbId(connection, id.getLeft());
            Long dbId2 = resolveUserDbId(connection, id.getRight());
            if (dbId1 == null || dbId2 == null) {
                return null;
            }

            long minId = Math.min(dbId1, dbId2);
            long maxId = Math.max(dbId1, dbId2);

            try (PreparedStatement ps = connection.prepareStatement(deleteSql)) {
                ps.setLong(1, minId);
                ps.setLong(2, maxId);
                ps.executeUpdate();
            }
            return existing;
        } catch (SQLException e) {
            throw RepositoryException.translateSqlException("deleting friendship", e);        }
    }

    /**
     * Validates and updates an existing friendship timestamp.
     *
     * @param entity the friendship entity with updated fields, must not be null
     * @return null if updated successfully, or the entity itself if it does not exist
     * @throws IllegalArgumentException if entity is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public Friendship update(Friendship entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Friendship entity cannot be null.");
        }
        validator.validate(entity);

        String updateSql = "UPDATE friendships SET friends_from = ? WHERE id1 = ? AND id2 = ?";
        try (Connection connection = getConnection()) {
            Long dbId1 = resolveUserDbId(connection, entity.getUsername1());
            Long dbId2 = resolveUserDbId(connection, entity.getUsername2());
            if (dbId1 == null || dbId2 == null) {
                return entity;
            }

            long minId = Math.min(dbId1, dbId2);
            long maxId = Math.max(dbId1, dbId2);

            try (PreparedStatement ps = connection.prepareStatement(updateSql)) {
                ps.setTimestamp(1, Timestamp.valueOf(entity.getDate()));
                ps.setLong(2, minId);
                ps.setLong(3, maxId);
                int affectedRows = ps.executeUpdate();
                return affectedRows == 0 ? entity : null;
            }
        } catch (SQLException e) {
            throw RepositoryException.translateSqlException("updating friendship", e);        }
    }
}