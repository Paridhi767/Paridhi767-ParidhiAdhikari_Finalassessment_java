package model;

/**
 * Represents a competitor's name with first and last name components.
 * Required by assignment specification.
 * 
 * @author PA
 * @version 1.0
 */
public class Name {
    private String firstName;
    private String lastName;

    /**
     * Constructs a Name object with first and last name.
     * @param firstName the first name
     * @param lastName the last name
     */
    public Name(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    /**
     * Returns the full name (first + last).
     * @return full name string
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Returns the initials (first letter of first and last name).
     * @return initials in uppercase
     */
    public String getInitials() {
        String initials = "";
        if (firstName != null && !firstName.isEmpty()) initials += firstName.charAt(0);
        if (lastName != null && !lastName.isEmpty()) initials += lastName.charAt(0);
        return initials.toUpperCase();
    }

    @Override
    public String toString() {
        return getFullName();
    }
}
