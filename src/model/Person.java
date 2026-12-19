
package model;

public abstract class Person {
    private int id;
    private String fullName;
    private String contactNumber;

    public Person(int id, String fullName, String contactNumber) {
        this.id = id;
        this.fullName = fullName;
        this.contactNumber = contactNumber;
    }

    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public String getContactNumber() { return contactNumber; }

    public void setId(int id) { this.id = id; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public abstract String getRole();
}