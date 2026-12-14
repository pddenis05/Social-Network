    package domain;

    import java.util.Objects;

    /**
     * Represents a user within the social network.
     */
    public class User extends Entity<String>{
        private String firstName;
        private String lastName;
        private Long id;

        public User(String username, String firstName, String lastName) {
            this(null, username, firstName, lastName);
        }

        public User(Long dbId, String username, String firstName, String lastName) {
            this.id = dbId;
            this.setId(username);
            this.firstName = firstName;
            this.lastName = lastName;
        }

        public String getUsername() {
            return getId();
        }

        public Long getIdDb() {
            return id;
        }
        public void setIdDb(long id)
        {
            this.id = id;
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
                if (id != null) {
                    return "User{" +
                            "id=" + id +
                            ", username='" + getId() + '\'' +
                            ", first name='" + firstName + '\'' +
                            ", last name='" + lastName + '\'' +
                            '}';
                }
                return "User{" +
                        "username='" + getId() + '\'' +
                        ", first name='" + firstName + '\'' +
                        ", last name='" + lastName + '\'' +
                        '}';
        }
        public static User fromCsv(String line) {
            String[] tokens = line.split(";");
            if (tokens.length < 3) {
                throw new IllegalArgumentException("Invalid user format. Expected username;firstName;lastName");
            }
            return new User(tokens[0].trim(), tokens[1].trim(), tokens[2].trim());
        }

        public static String toCsv(User user) {
            return user.getUsername() + ";" + user.getFirstName() + ";" + user.getLastName();
        }
    }
