package model;

public class Doctor extends Person implements Comparable<Doctor> {

    private String specialization;
    private int experience; // years
    private double consultationFee;
    private String availableTime;

    public Doctor() {
        super();
    }

    public Doctor(int id, String name, int age, String gender, String contactNumber,
                  String specialization, int experience, double consultationFee, String availableTime) {
        super(id, name, age, gender, contactNumber);
        this.specialization = specialization;
        this.experience = experience;
        this.consultationFee = consultationFee;
        this.availableTime = availableTime;
    }

    @Override
    public String getRole() {
        return "Doctor";
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }

    public String getAvailableTime() {
        return availableTime;
    }

    public void setAvailableTime(String availableTime) {
        this.availableTime = availableTime;
    }

    @Override
    public int compareTo(Doctor other) {
        return Integer.compare(other.experience, this.experience); // descending by experience
    }

    @Override
    public String toString() {
        return super.toString() + ", Specialization=" + specialization + ", Experience=" + experience
                + "yrs, Fee=" + consultationFee + ", Available=" + availableTime;
    }
}
