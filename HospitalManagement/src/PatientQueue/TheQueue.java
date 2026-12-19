/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package PatientQueue;

import java.util.Comparator;
import java.util.PriorityQueue;

/**
 *
 * @author HP
 */
public class TheQueue {

    private PriorityQueue<PatientSlot> patientQueue = new PriorityQueue<>(
            Comparator.comparingInt((PatientSlot p) -> p.getPriority())
                    .thenComparingInt((PatientSlot p) -> p.getArriveNum())
    );

    public  void addToQueue(PatientSlot ps) {

        if (ps.isArrived() == true) {
            patientQueue.add(ps);
            ps.callPatient();
        }

    }

    public  PatientSlot callNext() {
        PatientSlot ps = patientQueue.peek();

        ps.isCalled();

        return ps;
    }
    
    public void consultPatient(PatientSlot ps)
    {
       ps.consultPatient();
    }

    public void markDone() {
        PatientSlot ps = patientQueue.poll();
        ps.donePatient();

    }

}
