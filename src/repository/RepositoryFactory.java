package repository;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import exceptions.RepositoryException;
import validation.Validator;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Simple Factory providing repository instances according to the configured persistence strategy.
 */
public class RepositoryFactory {
    private final RepositoryType repositoryType;
    private final Properties properties;

    public RepositoryFactory() {
        this.properties = new Properties();
        loadProperties();
        this.repositoryType = resolveRepositoryType();
    }

    private void loadProperties() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("resources/config.properties")) {
            if (input == null) {
                throw new RepositoryException("Configuration file 'config.properties' not found in resources.");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RepositoryException("Failed to read 'config.properties'.", e);
        }
    }

    private RepositoryType resolveRepositoryType() {
        String typeStr = properties.getProperty("repository.type");
        if (typeStr == null || typeStr.trim().isEmpty()) {
            throw new RepositoryException("Missing property 'repository.type' in config.properties.");
        }
        try {
            return RepositoryType.valueOf(typeStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RepositoryException("Unknown persistence type: " + typeStr);
        }
    }

    private String getRequiredProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new RepositoryException("Missing required configuration property: " + key);
        }
        return value.trim();
    }

    /**
     * Creates an abstract user repository matching the configured strategy.
     *
     * @param validator the user validator
     * @return an instance fulfilling the generic Repository contract
     * @throws RepositoryException if required configuration values are missing or invalid
     */
    public Repository<String, User> createUtilizatorRepository(Validator<User> validator) {
        switch (repositoryType) {
            case MEMORY:
                return new InMemoryRepository<String, User>();
            case FILE:
                String userFile = getRequiredProperty("file.users");
                return new UserFileRepository(userFile, validator);
            case DATABASE:
                String url = getRequiredProperty("db.url");
                String user = getRequiredProperty("db.user");
                String pass = getRequiredProperty("db.password");
                return new UserDBRepository(validator, url, user, pass);
            default:
                throw new RepositoryException("Unsupported repository type: " + repositoryType);
        }
    }

    /**
     * Creates an abstract friendship repository matching the configured strategy.
     *
     * @param validator the friendship validator
     * @return an instance fulfilling the generic Repository contract
     * @throws RepositoryException if required configuration values are missing or invalid
     */
    public Repository<Tuple<String, String>, Friendship> createPrietenieRepository(Validator<Friendship> validator) {
        switch (repositoryType) {
            case MEMORY:
                return new InMemoryRepository<Tuple<String, String>, Friendship>();
            case FILE:
                String friendshipFile = getRequiredProperty("file.friendships");
                return new FriendshipFileRepository(friendshipFile, validator);
            case DATABASE:
                String url = getRequiredProperty("db.url");
                String user = getRequiredProperty("db.user");
                String pass = getRequiredProperty("db.password");
                return new FriendshipDBRepository(validator, url, user, pass);
            default:
                throw new RepositoryException("Unsupported repository type: " + repositoryType);
        }
    }
}