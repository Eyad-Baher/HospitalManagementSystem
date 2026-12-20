/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Consultations;

/**
 *
 * @author maria
 */
public class Vitals {
    private int systolic;
    private int diastolic;
    private int heartRate;
    private double temperature;
    private int oxygen;

    public Vitals(int systolic, int diastolic, int heartRate, double temperature, int oxygen) {
        this.systolic = systolic;
        this.diastolic = diastolic;
        this.heartRate = heartRate;
        this.temperature = temperature;
        this.oxygen = oxygen;
    }

    public int getSystolic() {
        return systolic;
    }

    public int getDiastolic() {
        return diastolic;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public double getTemperature() {
        return temperature;
    }

    public int getOxygen() {
        return oxygen;
    }
    
    public String getBloodPressure()
    {
        return systolic+"/"+diastolic;
    }
    
}
