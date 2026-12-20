/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Appointments;

import DasboardService.Events;
import DasboardService.HospitalEvents;
import Departments.Department;
import Doctors.Doctor;
import Patient.Patient;
import Patient.PatientManager;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 *
 * @author HP
 */
public class AppointmentManager {

    private static ArrayList<Appointment> appointments = new ArrayList<>();
    private static String lastError = "";

    public static ArrayList<Appointment> getAppointments() {
        return appointments;
    }

    public static void addAppointment(Appointment app) {
        appointments.add(app);
    }

    public static Appointment searchByID(String appID) {
        for (Appointment appointment : appointments) {

            if (appointment.getAppointmentID().equals(appID)) {
                return appointment;
            }

        }
        return null;
    }

    public static int getNumAppointments() {
        return appointments.size();
    }

    public static String getLastError() {
        return lastError;
    }

    private static boolean fail(String message) {
        lastError = message;
        return false;
    }

    private static void register(Appointment a, Patient p) {
        addAppointment(a);
        p.getPatientAppointments().add(a);
    }

    private static boolean isValidDate(int day, int month, int year) {
        if (month < 1 || month > 12 || year < 1 || day < 1) {
            return false;
        }
        return day <= YearMonth.of(year, month).lengthOfMonth();
    }

    private static boolean isValidTime(int hour, int minute) {
        return hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59;
    }

    private static boolean isInPast(int day, int month, int year, int hour, int minute) {
        return LocalDateTime.of(year, month, day, hour, minute).isBefore(LocalDateTime.now());
    }

    private static boolean isSlotFree(String doctorId, int day, int month, int year,
            int hour, int minute, String excludeId) {
        for (Appointment a : appointments) {
            if (a.getAppointmentID().equals(excludeId)) {
                continue;
            }
            String status = a.getAppointmentStatus().name();
            if (status.equals("CANCELLED") || status.equals("NO_SHOW")) {
                continue;                       // these free the slot
            }
            if (a.getAppointmentDoctor().getDoctorId().equals(doctorId)
                    && a.getDay() == day && a.getMonth() == month && a.getYear() == year
                    && a.getHour() == hour && a.getMinute() == minute) {
                return false;
            }
        }
        return true;
    }

    private static int dateKey(int day, int month, int year) {
        return year * 10000 + month * 100 + day;
    }

    public static ArrayList<Appointment> getByPatient(String patientId) {
        ArrayList<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.getPatientID().equals(patientId)) {
                result.add(a);
            }
        }
        return result;
    }

    public static ArrayList<Appointment> getBetween(LocalDate from, LocalDate to) {
        int fromKey = dateKey(from.getDayOfMonth(), from.getMonthValue(), from.getYear());
        int toKey = dateKey(to.getDayOfMonth(), to.getMonthValue(), to.getYear());
        ArrayList<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments) {
            int key = dateKey(a.getDay(), a.getMonth(), a.getYear());
            if (key >= fromKey && key <= toKey) {
                result.add(a);
            }
        }
        return result;
    }

    public static ArrayList<Appointment> getByDay(int day, int month, int year) {
        LocalDate d = LocalDate.of(year, month, day);
        return getBetween(d, d);
    }

    public static ArrayList<Appointment> getByWeek(LocalDate weekStart) {
        return getBetween(weekStart, weekStart.plusDays(6));
    }

    public static ArrayList<Appointment> getByDoctorAndDay(String doctorId, int day, int month, int year) {
        ArrayList<Appointment> result = new ArrayList<>();
        for (Appointment a : getByDay(day, month, year)) {
            if (a.getAppointmentDoctor().getDoctorId().equals(doctorId)) {
                result.add(a);
            }
        }
        return result;
    }

    public static int countByStatus(String statusName) {
        int total = 0;
        for (Appointment a : appointments) {
            if (a.getAppointmentStatus().name().equals(statusName)) {
                total++;
            }
        }
        return total;
    }

    public static void saveFor(String patientId) {
        AppointmentFileManager.saveToPateintFile(patientId);
    }

    public static Appointment book(String patientId, Doctor doctor, Department dept,
            int day, int month, int year, int hour, int minute) {
        Patient p = PatientManager.searchById(patientId);
        if (p == null) {
            fail("Patient not found");
            return null;
        }
        if (doctor == null) {
            fail("Doctor not found");
            return null;
        }
        // TODO (Doctor): not active -> fail("Doctor is not available"); return null;
        // TODO (Doctor/Department): doctor not in dept -> fail(...); return null;
        if (!isValidDate(day, month, year) || !isValidTime(hour, minute)) {
            fail("Invalid date or time");
            return null;
        }
        if (isInPast(day, month, year, hour, minute)) {
            fail("Cannot book in the past");
            return null;
        }
        // TODO (Doctor): outside working hours / not on a slot boundary -> fail(...); return null;
        if (!isSlotFree(doctor.getDoctorId(), day, month, year, hour, minute, null)) {
            fail("Slot already booked");
            return null;
        }

        Appointment a = new Appointment(patientId, doctor, dept, day, month, year, hour, minute);
        register(a, p);
        saveFor(patientId);
        HospitalEvents.publish(new Events(patientId + " booked appointment " + a.getAppointmentID(),
                Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE, Events.LEVEL_COUNTERS));
        return a;
    }

    public static boolean cancel(String id) {
        Appointment a = searchByID(id);
        if (a == null) {
            return fail("Appointment not found");
        }
        if (!a.cancelAppointment()) {
            return fail("Cannot cancel an appointment that is " + a.getAppointmentStatus().name());
        }
        saveFor(a.getPatientID());
        HospitalEvents.publish(new Events(a.getPatientID() + " cancelled appointment " + a.getAppointmentID(),
                Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE, Events.LEVEL_COUNTERS));
        return true;
    }

    public static boolean isSlotAvailable(String doctorId, LocalDateTime when, String excludeId) {
        return isSlotFree(doctorId, when.getDayOfMonth(), when.getMonthValue(), when.getYear(),
                when.getHour(), when.getMinute(), excludeId);
    }

    public static boolean reschedule(String id, int day, int month, int year, int hour, int minute) {
        Appointment a = searchByID(id);
        if (a == null) {
            return fail("Appointment not found");
        }
        if (!a.canReschedule()) {
            return fail("Cannot reschedule an appointment that is " + a.getAppointmentStatus().name());
        }
        if (!isValidDate(day, month, year) || !isValidTime(hour, minute)) {
            return fail("Invalid date or time");
        }
        if (isInPast(day, month, year, hour, minute)) {
            return fail("Cannot move to the past");
        }
        // TODO (Doctor): working hours / slot boundary for a.getAppointmentDoctor()
        if (!isSlotFree(a.getAppointmentDoctor().getDoctorId(), day, month, year, hour, minute, a.getAppointmentID())) {
            return fail("That slot is already booked");
        }

        a.reschedule(day, month, year, hour, minute);  // changes only after every check passed
        saveFor(a.getPatientID());
        HospitalEvents.publish(new Events(a.getPatientID() + " rescheduled appointment " + a.getAppointmentID()
                + " to " + day + "/" + month + "/" + year,
                Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE, Events.LEVEL_COUNTERS));
        return true;
    }

    public static boolean checkIn(String id) {
        return transition(id, 'i');
    }

    public static boolean start(String id) {
        return transition(id, 's');
    }

    public static boolean complete(String id) {
        return transition(id, 'c');
    }

    public static boolean markNoShow(String id) {
        return transition(id, 'n');
    }

    private static boolean transition(String id, char kind) {
        Appointment a = searchByID(id);
        if (a == null) {
            return fail("Appointment not found");
        }
        boolean ok;
        String text;
        switch (kind) {
            case 'i':
                ok = a.checkInAppointment();
                text = a.getPatientID() + " has checked in";
                break;
            case 's':
                ok = a.startAppointment();
                text = a.getPatientID() + " appointment is in progress";
                break;
            case 'c':
                ok = a.completeAppointment();
                text = a.getPatientID() + " has completed the appointment";
                break;
            default:
                ok = a.markNoShow();
                text = a.getPatientID() + " was marked as no-show";
                break;
        }
        if (!ok) {
            return fail("Not allowed while the appointment is " + a.getAppointmentStatus().name());
        }
        saveFor(a.getPatientID());
        HospitalEvents.publish(new Events(text,
                Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE, Events.LEVEL_COUNTERS));
        return true;
    }
}
