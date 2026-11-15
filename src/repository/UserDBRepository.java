package repository;
import domain.User;
import exceptions.RepositoryException;
import validation.Validator;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * PostgreSQL JDBC repository implementation for {@link User} entities.
 */
public class UserDBRepository implements Repository<String, User> {
    private final Validator<User> validator;
    private final String url;
    private final String username;
    private final String password;

    /**
     * Constructs a database-backed user repository.
     *
     * @param validator the validator applied before saving or updating users
     * @param url       the JDBC database URL
     * @param username  the database user
     * @param password  the database password
     */
    public UserDBRepository(Validator<User> validator, String url, String username, String password) {
        this.validator = Objects.requireNonNull(validator, "Validator cannot be null.");
        this.url = Objects.requireNonNull(url, "Database URL cannot be null.");
        this.username = Objects.requireNonNull(username, "Database username cannot be null.");
        this.password = Objects.requireNonNull(password, "Database password cannot be null.");
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    private User extractUser(ResultSet rs) throws SQLException {
        Long dbId = rs.getLong("id");
        String userLogin = rs.getString("username");
        String firstName = rs.getString("first_name");
        String lastName = rs.getString("last_name");
        return new User(dbId, userLogin, firstName, lastName);
    }

    /**
     * Finds a user by their unique username.
     *
     * @param id the username of the user, must not be null
     * @return the matching {@link User}, or null if not found
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public User find(String id) {
        if (id == null) {
            throw new IllegalArgumentException("User id cannot be null.");
        }
        String sql = "SELECT id, username, first_name, last_name FROM users WHERE username = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractUser(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw RepositoryException.translateSqlException("finding user", e);        }
    }

    /**
     * Retrieves all users stored in the database.
     *
     * @return an iterable containing all persisted {@link User} entities
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Iterable<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, username, first_name, last_name FROM users ORDER BY id";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(extractUser(rs));
            }
            return users;
        } catch (SQLException e) {
            throw RepositoryException.translateSqlException("retrieving all users", e);        }
    }

    /**
     * Validates and persists a new user, populating its database-generated numeric id.
     *
     * @param entity the user entity to persist, must not be null
     * @return null if the user was successfully saved, or the existing user if the username already exists
     * @throws IllegalArgumentException if entity is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public User save(User entity) {
        if (entity == null) {
            throw new IllegalArgumentException("User entity cannot be null.");
        }
        validator.validate(entity);

        User existing = find(entity.getId());
        if (existing != null) {
            return existing;
        }

        String sql = "INSERT INTO users (username, first_name, last_name) VALUES (?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entity.getUsername());
            ps.setString(2, entity.getFirstName());
            ps.setString(3, entity.getLastName());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new RepositoryException("Saving user failed, no rows affected.");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setIdDb(generatedKeys.getLong(1));
                }
            }
            return null;
        } catch (SQLException e) {
            throw RepositoryException.translateSqlException("saving user", e);        }
    }

    /**
     * Deletes a user identified by their username.
     *
     * @param id the username of the user to delete, must not be null
     * @return the removed {@link User}, or null if no user with the given username exists
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public User delete(String id) {
        if (id == null) {
            throw new IllegalArgumentException("User id cannot be null.");
        }
        User existing = find(id);
        if (existing == null) {
            return null;
        }

        String sql = "DELETE FROM users WHERE username = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
            return existing;
        } catch (SQLException e) {
            throw RepositoryException.translateSqlException("deleting user", e);        }
    }

    /**
     * Validates and updates an existing user's profile fields.
     *
     * @param entity the user entity containing updated fields, must not be null
     * @return null if the user was updated, or the given entity if no matching user exists
     * @throws IllegalArgumentException if entity is null
     * @throws RepositoryException      if a database access error occurs
     */
    @Override
    public User update(User entity) {
        if (entity == null) {
            throw new IllegalArgumentException("User entity cannot be null.");
        }
        validator.validate(entity);

        String sql = "UPDATE users SET first_name = ?, last_name = ? WHERE username = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());
            ps.setString(3, entity.getUsername());

            int affectedRows = ps.executeUpdate();
            return affectedRows == 0 ? entity : null;
        } catch (SQLException e) {
            throw RepositoryException.translateSqlException("updating user", e);        }
    }
}