package validation;

import exceptions.ValidateException;

/**
 * Generic interface implementing the Strategy Pattern.
 * @param <T> the entity type to validate
 */
@FunctionalInterface
public interface Validator<T> {
    /**
     * Validates an entity against domain rules
     * @param entity the entity to validate
     * @throws ValidateException if the entity fails validation
     * @throws IllegalArgumentException if the entity is null
     */
    void validate(T entity) throws ValidateException;
    /**
     * Returns a composed validator that performs, in sequence, this operation followed by the {@code other} operation.
     *
     * @param other the validator to be executed after this one
     * @return a composed {@link Validator} performing both validations in sequence
     * @throws NullPointerException if the specified {@code other} validator is null
     */
    default Validator<T> andThen(Validator<T> other) {
        return entity -> { this.validate(entity);
        other.validate(entity);};
    }
}
