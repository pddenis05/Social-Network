package repository;

import domain.Friendship;
import domain.Tuple;
import validation.Validator;

public class FriendshipDBRepository implements Repository<Tuple<String, String>, Friendship> {
    private final Validator<Friendship> validator;
    private final String url;
    private final String username;
    private final String password;

    public FriendshipDBRepository(Validator<Friendship> validator, String url, String username, String password) {
        this.validator = validator;
        this.url = url;
        this.username = username;
        this.password = password;
    }

    @Override
    public Friendship find(Tuple<String, String> id) {
        throw new UnsupportedOperationException("Database operations are not implemented yet.");
    }

    @Override
    public Iterable<Friendship> findAll() {
        throw new UnsupportedOperationException("Database operations are not implemented yet.");
    }

    @Override
    public Friendship save(Friendship entity) {
        throw new UnsupportedOperationException("Database operations are not implemented yet.");
    }

    @Override
    public Friendship delete(Tuple<String, String> id) {
        throw new UnsupportedOperationException("Database operations are not implemented yet.");
    }

    @Override
    public Friendship update(Friendship entity) {
        throw new UnsupportedOperationException("Database operations are not implemented yet.");
    }
}