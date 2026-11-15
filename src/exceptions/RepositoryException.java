package exceptions;

import java.sql.SQLException;

/**
 * Exception thrown when repository rules are violated
 */
public class RepositoryException extends RuntimeException {
    public RepositoryException(String message) {
        super(message);
    }
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
    public static RepositoryException translateSqlException(String action, SQLException e) {
        String sqlState = e.getSQLState();
        if (sqlState != null && sqlState.startsWith("08")) {
            return new RepositoryException("Database server is stopped or unreachable while " + action + ".", e);
        }
        if (sqlState != null && sqlState.startsWith("23")) {
            return new RepositoryException("Database constraint violated while " + action + ": " + e.getMessage(), e);
        }
        return new RepositoryException("Database error while " + action + ": " + e.getMessage(), e);
    }
}
