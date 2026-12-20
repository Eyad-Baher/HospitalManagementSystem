/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package PatientQueue;

import Appointments.Appointment;
import Patient.Patient;
import java.util.Comparator;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * @author HP
 */
public class PatientSlot {

    private final static AtomicInteger counter = new AtomicInteger(0);

    private Patient arrivedPatient;
    private Appointment appointment;

    private final String patientSlotToken;

    private boolean arrived;
    private boolean done;
    private boolean called;
    private boolean inConsultation;
    private boolean notAnswered;

    private int arriveHour;
    private int arriveMin;
    private int arriveNum;
    private int priority;

    private String status;

    public static final Comparator<PatientSlot> ORDER
            = Comparator.comparingInt(PatientSlot::getPriority)
                    .thenComparingInt(PatientSlot::getArriveNum);

    public PatientSlot(Patient arrivedPatient, Appointment appointment, int arriveHour, int arriveMin, int priority) {
        this.arrivedPatient = arrivedPatient;
        this.appointment = appointment;
        this.arriveHour = arriveHour;
        this.arriveMin = arriveMin;
        this.priority = priority;

        this.arriveNum = counter.getAndIncrement();
        this.patientSlotToken = generateToken();
    }

    private String generateToken() {
        return "Q-" + arriveNum;
    }

    public void markUnanswered() {

        this.notAnswered = this.appointment.markNoShow();
    }

    public void consultPatient() {
        this.inConsultation
                = this.getAppointment().startAppointment();
    }

    public static AtomicInteger getCounter() {
        return counter;
    }

    public Patient getArrivedPatient() {
        return arrivedPatient;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public boolean isArrived() {
        return arrived;
    }

    public boolean isDone() {
        return done;
    }

    public boolean isCalled() {
        return called;
    }

    public int getArriveHour() {
        return arriveHour;
    }

    public int getArriveMin() {
        return arriveMin;
    }

    public String getPatientSlotToken() {
        return patientSlotToken;
    }

    public boolean isInConsultation() {
        return inConsultation;
    }

    public boolean isNotAnswered() {
        return notAnswered;
    }

    public int getArriveNum() {
        return arriveNum;
    }

    public int getPriority() {
        return priority;
    }

    public void arrivePatient() {
        this.arrived
                = this.getAppointment().checkInAppointment();

    }

    public void donePatient() {
        this.done
                = this.getAppointment().completeAppointment();

    }

    public void callPatient() {
        this.called = true;
    }

    public String getStatus() {
        if (done) {
            return "Done";
        }
        if (notAnswered) {
            return "No Response";
        }
        if (inConsultation) {
            return "In Consultation";
        }
        if (called) {
            return "Called";
        }
        return "Waiting";
    }
}
