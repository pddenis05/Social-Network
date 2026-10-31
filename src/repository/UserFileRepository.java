package repository;

import domain.User;
import validation.Validator;

import java.util.List;

/**
 * Concrete file repository handling entity User.
 */
public class UserFileRepository extends AbstractFileRepository<String, User> {

    public UserFileRepository(String fileName, Validator<User> validator) {
        super(fileName,validator);
    }

    @Override
    public User extractEntity(List<String> attributes) {
        if (attributes.size() < 3) {
            throw new IllegalArgumentException("Invalid user row, expected 3 fields.");
        }
        String username = attributes.get(0);
        String firstName = attributes.get(1);
        String lastName = attributes.get(2);
        return new User(username,firstName, lastName);
    }

    @Override
    public String createEntityAsString(User entity) {
        return entity.getUsername()  + ";" + entity.getFirstName() + ";" + entity.getLastName();
    }
}