package Departments;

import java.util.ArrayList;

// TEMP stand-in: same 7 names as your department combo box
public class DepartmentManager {

    private static final ArrayList<Department> departments = new ArrayList<>();

    static {
        String[] names = {"Cardiology", "Pediatrics", "Dermatology", "Neurology",
            "Orthopedics", "General Medicine", "Dentistry"};
        for (int i = 0; i < names.length; i++) {
            departments.add(new Department("DEP-" + (i + 1), names[i]));
        }
    }

    public static Department searchById(String departmentId) {
        for (Department d : departments) {
            if (d.getDepartmentId().equals(departmentId)) return d;
        }
        return null;
    }

    public static Department searchByName(String name) {
        for (Department d : departments) {
            if (d.getDepartmentName().equals(name)) return d;
        }
        return null;
    }
}