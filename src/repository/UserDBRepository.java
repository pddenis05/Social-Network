package repository;

import domain.User;
import validation.Validator;

public class UserDBRepository implements Repository<String, User> {
    private final Validator<User> validator;
    private final String url;
    private final String username;
    private final String password;

    public UserDBRepository(Validator<User> validator, String url, String username, String password) {
        this.validator = validator;
        this.url = url;
        this.username = username;
        this.password = password;
    }

    @Override
    public User find(String id) {
        throw new UnsupportedOperationException("Database operations are not implemented yet.");
    }

    @Override
    public Iterable<User> findAll() {
        throw new UnsupportedOperationException("Database operations are not implemented yet.");
    }

    @Override
    public User save(User entity) {
        throw new UnsupportedOperationException("Database operations are not implemented yet.");
    }

    @Override
    public User delete(String id) {
        throw new UnsupportedOperationException("Database operations are not implemented yet.");
    }

    @Override
    public User update(User entity) {
        throw new UnsupportedOperationException("Database operations are not implemented yet.");
    }
}