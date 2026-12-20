/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LoginBackend;

/**
 *
 * @author HP
 */
public class RoleFactory {

    public static Role fromLevel(int level) {
        switch (level) {
            case 1:
                return new AdminRole();
            case 2:
                return new ReceptionistRole();
            case 3:
                return new DoctorRole();
            case 4:
                return new PharmacistRole();
            case 5:
                return new AccountantRole();
            default:
                return null;

        }
    }

    public static Role currentRole() {
        User u = loginManger.getCorrectUser();
        if (u == null) {
            return null;
        } else {
            return fromLevel(u.getLevel());
        }
    }
}
