package Doctors;

// TEMP stand-in until the real Doctor class is done
public class Doctor {
    private final String doctorId;
    private final String departmentName;

    public Doctor(String doctorId, String departmentName) {
        this.doctorId = doctorId;
        this.departmentName = departmentName;
    }

    public String getDoctorId() { return doctorId; }
    public String getDepartmentName() { return departmentName; }
}