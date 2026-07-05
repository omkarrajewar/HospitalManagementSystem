package model;

public class Staff extends Person {

    private String designation; // Admin / Receptionist
    private String username;
    private String password;

    public Staff() {
        super();
    }

    public Staff(int id, String name, int age, String gender, String contactNumber,
                 String designation, String username, String password) {
        super(id, name, age, gender, contactNumber);
        this.designation = designation;
        this.username = username;
        this.password = password;
    }

    @Override
    public String getRole() {
        return designation == null ? "Staff" : designation;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
