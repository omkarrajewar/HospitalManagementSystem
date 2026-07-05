package model;

/**
 * Patient entity. Inherits common fields from Person.
 */
public class Patient extends Person implements Comparable<Patient> {

    private String bloodGroup;
    private String address;
    private String disease;
    private int doctorAssignedId; // FK -> Doctor.id

    public Patient() {
        super();
    }

    public Patient(int id, String name, int age, String gender, String bloodGroup,
                   String contactNumber, String address, String disease, int doctorAssignedId) {
        super(id, name, age, gender, contactNumber);
        this.bloodGroup = bloodGroup;
        this.address = address;
        this.disease = disease;
        this.doctorAssignedId = doctorAssignedId;
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDisease() {
        return disease;
    }

    public void setDisease(String disease) {
        this.disease = disease;
    }

    public int getDoctorAssignedId() {
        return doctorAssignedId;
    }

    public void setDoctorAssignedId(int doctorAssignedId) {
        this.doctorAssignedId = doctorAssignedId;
    }

    // Natural ordering by name (used with Collections.sort / TreeMap)
    @Override
    public int compareTo(Patient other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    @Override
    public String toString() {
        return super.toString() + ", BloodGroup=" + bloodGroup + ", Address=" + address
                + ", Disease=" + disease + ", DoctorAssignedId=" + doctorAssignedId;
    }
}
