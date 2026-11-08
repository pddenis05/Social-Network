package repository;

import domain.User;

import java.util.Locale;
import java.util.function.Predicate;

/**
 * Utility class providing reusable functional search criteria and filters for {@link domain.User}.
 */
public final class UserCriteria {
    private UserCriteria() {}

    /**
     * Creates a predicate that filters users by a matching first name prefix (case-insensitive).
     *
     * @param prefix the string prefix to check against; must not be null
     * @return a {@link Predicate} evaluating to true if the user's first name begins with the prefix
     */
    public static Predicate<User> withFirstName(String prefix)
    {
        return u -> u.getFirstName().toLowerCase().startsWith(prefix.toLowerCase());
    }

    /**
     * Creates a predicate that filters users by a matching last name prefix (case-insensitive).
     *
     * @param prefix the string prefix to check against; must not be null
     * @return a {@link Predicate} evaluating to true if the user's last name begins with the prefix
     */
    public static Predicate<User> withLastName(String prefix)
    {
        return u -> u.getLastName().toLowerCase().startsWith(prefix.toLowerCase());
    }
    /**
     * Predicate evaluating whether a user has a composed first name (separated by a hyphen or space).
     * Suitable for method references (e.g., {@code UserCriteria::hasComposedName}).
     *
     * @param u the user entity to inspect
     * @return {@code true} if the first name contains multiple segments, {@code false} otherwise
     */
    public static boolean hasComposedName(User u)
    {
        return u!=null && u.getLastName()!=null && (u.getLastName().contains("-") || u.getLastName().contains(" "));
    }
}
