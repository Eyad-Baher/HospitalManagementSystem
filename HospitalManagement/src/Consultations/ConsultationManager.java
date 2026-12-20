/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Consultations;

import java.util.ArrayList;

/**
 *
 * @author maria
 */
public class ConsultationManager {
    private static ArrayList<Consultation> consultationList = new ArrayList<>();
    
    public static ArrayList<Consultation> getConsultationList()
    {
        return consultationList;
    }
    
    public static void addConsultation(Consultation c) {
        consultationList.add(c);
    }
}
