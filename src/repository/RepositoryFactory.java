package repository;

import domain.FriendRequest;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import exceptions.RepositoryException;
import validation.Validator;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Simple Factory providing repository instances according to the configured persistence strategy.
 */
public class RepositoryFactory {
    private final RepositoryType repositoryType;
    private final Properties properties;
    private final Map<RepositoryType, Function<Validator<User>, Repository<String, User>>> userRepoCreator =
            new EnumMap<>(RepositoryType.class);
    private final Map<RepositoryType, Function<Validator<Friendship>, Repository<Tuple<String, String>, Friendship>>> friendshipRepoCreator =
            new EnumMap<>(RepositoryType.class);
    private final Map<RepositoryType, Supplier<Repository<Long, FriendRequest>>> friendRequestRepoCreator =
            new EnumMap<>(RepositoryType.class);


    public RepositoryFactory() {
        this.properties = new Properties();
        loadProperties();
        this.repositoryType = resolveRepositoryType();
        initCreators();
    }

    private void loadProperties() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            InputStream stream = input != null
                    ? input
                    : getClass().getClassLoader().getResourceAsStream("resources/config.properties");
            if (stream == null) {
                throw new RepositoryException("Configuration file 'config.properties' not found in resources.");
            }
            try (InputStream activeStream = stream) {
                properties.load(activeStream);
            }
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

    private void initCreators() {
        userRepoCreator.put(RepositoryType.MEMORY, userValidator -> new InMemoryRepository<>());
        userRepoCreator.put(RepositoryType.FILE, userValidator -> new FileRepository<String,User>(getRequiredProperty("file.users"), userValidator,User::fromCsv,User::toCsv));
        userRepoCreator.put(RepositoryType.DATABASE, validator -> new UserDBRepository(validator, getRequiredProperty("db.url"),
                getRequiredProperty("db.user"), getRequiredProperty("db.password")));

        friendshipRepoCreator.put(RepositoryType.MEMORY, friendshipValidator -> new InMemoryRepository<>());
        friendshipRepoCreator.put(RepositoryType.FILE, friendshipValidator -> new FileRepository<Tuple<String,String>,Friendship>(getRequiredProperty("file.friendships"), friendshipValidator,Friendship::fromCsv,Friendship::toCsv));
        friendshipRepoCreator.put(RepositoryType.DATABASE, validator -> new FriendshipDBRepository(validator, getRequiredProperty("db.url"),
                getRequiredProperty("db.user"), getRequiredProperty("db.password")));

        friendRequestRepoCreator.put(RepositoryType.MEMORY, InMemoryRepository::new);
        friendRequestRepoCreator.put(RepositoryType.DATABASE, () -> new FriendRequestDBRepository(
                getRequiredProperty("db.url"), getRequiredProperty("db.user"), getRequiredProperty("db.password")));
    }

    /**
     * Creates an abstract user repository matching the configured strategy.
     *
     * @param validator the user validator
     * @return an instance fulfilling the generic Repository contract
     * @throws RepositoryException if required configuration values are missing or invalid
     */
    public Repository<String, User> createUserRepository(Validator<User> validator) {
        return Optional.ofNullable(userRepoCreator.get(repositoryType)).map(creator -> creator.apply(validator))
                .orElseThrow(() -> new RepositoryException("Unsupported repository type: " + repositoryType));
    }

    /**
     * Creates an abstract friendship repository matching the configured strategy.
     *
     * @param validator the friendship validator
     * @return an instance fulfilling the generic Repository contract
     * @throws RepositoryException if required configuration values are missing or invalid
     */
    public Repository<Tuple<String, String>, Friendship> createFriendshipRepository(Validator<Friendship> validator) {
        return Optional.ofNullable(friendshipRepoCreator.get(repositoryType)).map(creator -> creator.apply(validator))
                .orElseThrow(() -> new RepositoryException("Unsupported repository type: " + repositoryType));
    }

    public Repository<Long, FriendRequest> createFriendRequestRepository() {
        return Optional.ofNullable(friendRequestRepoCreator.get(repositoryType)).map(Supplier::get)
                .orElseThrow(() -> new RepositoryException("Unsupported repository type: " + repositoryType));
    }

    /**
     * Returns the configured persistence strategy type.
     *
     * @return the active {@link RepositoryType}
     */
    public RepositoryType getRepositoryType() {
        return repositoryType;
    }

    /**
     * Reads and validates the configured page size from {@code config.properties}.
     *
     * @return the positive page size configured under {@code page.size}
     * @throws RepositoryException if {@code page.size} is missing, non-numeric, or not positive
     */
    public int getPageSize() {
        String rawPageSize = getRequiredProperty("page.size");
        try {
            int pageSize = Integer.parseInt(rawPageSize);
            if (pageSize <= 0) {
                throw new RepositoryException("Configuration property 'page.size' must be greater than 0.");
            }
            return pageSize;
        } catch (NumberFormatException e) {
            throw new RepositoryException("Invalid integer value for 'page.size' in config.properties: " + rawPageSize, e);
        }
    }
}