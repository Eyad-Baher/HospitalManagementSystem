package Doctors;

import java.util.ArrayList;

// TEMP stand-in: two fake doctors per department
public class DoctorManager {

    private static final String[] DEPARTMENTS = {"Cardiology", "Pediatrics", "Dermatology",
        "Neurology", "Orthopedics", "General Medicine", "Dentistry"};
    private static final ArrayList<Doctor> doctors = new ArrayList<>();

    static {
        int n = 1;
        for (String dept : DEPARTMENTS) {
            doctors.add(new Doctor("DR-" + n++, dept));
            doctors.add(new Doctor("DR-" + n++, dept));
        }
    }

    public static ArrayList<Doctor> getDoctors() { return doctors; }

    public static Doctor searchById(String doctorId) {
        for (Doctor d : doctors) {
            if (d.getDoctorId().equals(doctorId)) return d;
        }
        return null;
    }

    public static ArrayList<Doctor> getByDepartment(String departmentName) {
        ArrayList<Doctor> result = new ArrayList<>();
        for (Doctor d : doctors) {
            if (d.getDepartmentName().equals(departmentName)) result.add(d);
        }
        return result;
    }
}