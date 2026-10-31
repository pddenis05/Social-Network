package domain;

import java.util.Objects;

/**
 * Represents a user within the social network.
 */
public class User extends Entity<String>{
    private String firstName;
    private String lastName;

    public User(String username, String firstName, String lastName)
    {
        this.setId(username);
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String getUsername() {
        return getId();
    }


    public void setUsername(String username) {
        setId(username);
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String name) {
        this.lastName = name;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName( String firstName) {
        this.firstName = firstName;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(getId(),user.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), firstName, lastName);
    }

    @Override
    public String toString() {
        return "User{" +
                "username='" + getId() + '\'' +
                ", first name='" + firstName + '\'' +
                ", last name='" + lastName + '\'' +
                '}';
    }
}
