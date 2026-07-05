package model;

/**
 * Abstract parent class demonstrating Abstraction & Inheritance.
 * Doctor, Patient and Staff all extend this class.
 */
public abstract class Person {

    protected int id;
    protected String name;
    protected int age;
    protected String gender;
    protected String contactNumber;

    public Person() {
    }

    public Person(int id, String name, int age, String gender, String contactNumber) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.contactNumber = contactNumber;
    }

    // Abstract method -> forces subclasses to provide their own role description (Polymorphism)
    public abstract String getRole();

    // Encapsulation - getters and setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    @Override
    public String toString() {
        return "ID=" + id + ", Name=" + name + ", Age=" + age + ", Gender=" + gender
                + ", Contact=" + contactNumber + ", Role=" + getRole();
    }
}
