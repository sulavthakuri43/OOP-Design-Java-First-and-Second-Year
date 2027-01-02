/** A person known to the hospital. Parent class of {@link Patient} and {@link Doctor}. */
public class Person {
    private final String personID;
    private final String name;
    private final int age;
    private final String gender;
    private final String address;
    private final String contactDetails;

    /**
     * Creates a person.
     *
     * @param personID       unique person identifier
     * @param name           full name
     * @param age            age in years, zero or more
     * @param gender         gender
     * @param address        home address
     * @param contactDetails phone number or email
     * @throws IllegalArgumentException if age is negative
     */
    public Person(String personID, String name, int age, String gender,
                  String address, String contactDetails) {
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative");
        }
        this.personID = personID;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.address = address;
        this.contactDetails = contactDetails;
    }

    /**
     * Returns the person's name.
     *
     * @return full name
     */
    public String getName() {
        return name;
    }

    /** Prints this person's personal details. */
    public void viewPersonalDetails() {
        System.out.println("ID: " + personID + ", Name: " + name + ", Age: " + age
                + ", Gender: " + gender + ", Address: " + address
                + ", Contact: " + contactDetails);
    }
}
