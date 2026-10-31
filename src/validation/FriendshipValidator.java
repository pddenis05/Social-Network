package validation;

import domain.Friendship;
import exceptions.ValidateException;

/**
 * Validation implemented for the Friendship entity.
 */
public class FriendshipValidator implements Validator<Friendship> {

    @Override
    public void validate(Friendship entity) throws ValidateException {
        if(entity.getUsername1() == null || entity.getUsername2() == null)
            throw new ValidateException("The user id's cannot be empty.\n");
        if(entity.getUsername1().equals(entity.getUsername2()))
            throw new ValidateException("A user cannot be friend to himself.\n");
    }
}
