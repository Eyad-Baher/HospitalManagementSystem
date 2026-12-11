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
    
    public static int getYear()
    {
        return today.getYear();
    }

}
