package repository;

import domain.Friendship;
import domain.Tuple;
import validation.Validator;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Concrete file repository handling the entity friendship.
 */
public class FriendshipFileRepository extends AbstractFileRepository<Tuple<String,String>, Friendship> {

    public FriendshipFileRepository(String fileName, Validator<Friendship> validator) {
        super(fileName, validator);
    }

    @Override
    public Friendship extractEntity(List<String> attributes) {
        if (attributes.size() < 3) {
            throw new IllegalArgumentException("Invalid friendship row, expected 3 fields.");
        }
        String user1 = attributes.get(0);
        String user2 = attributes.get(1);
        try {
            LocalDateTime date = LocalDateTime.parse(attributes.get(2));
            return new Friendship(user1, user2, date);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format: " + attributes.get(2), e);
        }
    }

    @Override
    public String createEntityAsString(Friendship entity) {
        return entity.getUsername1() + ";" + entity.getUsername2();
    }
}