/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DasboardService;

/**
 *
 * @author HP
 */
public class Events {

    public static final int LEVEL_ACTIVITY = 2;
    public static final int LEVEL_SCHEDULE = 3;
    public static final int LEVEL_COUNTERS = 4;

    private final String message;
    private final int[] levels;

    public Events(String message, int... levels) {
        this.message = message;
        this.levels = levels;
    }


    public String getMessage() {
        return message;
    }

    public int[] getLevels() {
        return levels;
    }

    public boolean hasLevel(int level) {
        for (int m : levels) {

            if (m == level) {
                return true;
            }

        }
        return false;
    }

}
