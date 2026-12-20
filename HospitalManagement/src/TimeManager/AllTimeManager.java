/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package TimeManager;

import java.time.*;

/**
 *
 * @author HP
 */
public class AllTimeManager {

    private static LocalDate today = LocalDate.now();

    public static int getYear() {
        return today.getYear();
    }

    public static boolean isLeapYear(int year) {
        return java.time.Year.isLeap(year);
    }

    public static LocalDate getToday() {
        return LocalDate.now();
    }

    public static int getDay() {
        return LocalDate.now().getDayOfMonth();
    }

    public static int getMonth() {
        return LocalDate.now().getMonthValue();
    }

    public static int getHour() {
        return LocalTime.now().getHour(); 
    }

    public static int getMinute() {
        return LocalTime.now().getMinute(); 
    }

}
