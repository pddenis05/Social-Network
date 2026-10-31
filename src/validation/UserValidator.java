package validation;

import domain.User;
import exceptions.ValidateException;

/**
 * Validation implementation for the entity User.
 */
public class UserValidator implements Validator<User>{

    @Override
    public void validate(User entity) throws ValidateException {
        String errors = "";
        if(entity.getUsername() == null || entity.getUsername().trim().isEmpty())
            errors+="The username cannot be empty.\n";
        if(entity.getFirstName() == null || entity.getFirstName().trim().isEmpty())
            errors+="The first name cannot be empty.\n";
        if(entity.getLastName() == null || entity.getLastName().trim().isEmpty())
            errors+="The last name cannot be empty.\n";
        if(!errors.isEmpty())
            throw new ValidateException(errors);
    }
}
