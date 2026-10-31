package validation;

import exceptions.ValidateException;

/**
 * Generic interface implementing the Strategy Pattern.
 * @param <T> the entity type to validate
 */
public interface Validator<T> {
    /**
     * Validates an entity against domain rules
     * @param entity the entity to validate
     * @throws ValidateException if the entity fails validation
     * @throws IllegalArgumentException if the entity is null
     */
    void validate(T entity) throws ValidateException;
}
