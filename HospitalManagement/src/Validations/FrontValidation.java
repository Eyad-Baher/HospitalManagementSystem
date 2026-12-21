/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Validations;

import javax.swing.JOptionPane;

/**
 *
 * @author HP
 */
public class FrontValidation {

    public static boolean validateName(String name) {
        if (name == null) {
            return false;
        }
        for (int i = 0; i < name.length(); i++) {
            if (Character.isDigit(name.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean validateAnyName(String firstName) {

        if (firstName.isBlank() || firstName.isEmpty() || !validateName(firstName)) {
            JOptionPane.showMessageDialog(null, "please enter valid name");
            return false;
        } else {
            return true;
        }

    }

    public static boolean validateAge(String ageStr) {
        try {
            int age = Integer.parseInt(ageStr);
            if (age <= 0) {
                JOptionPane.showMessageDialog(null, "Enter a valid age");
                return false;
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "Invalid age.");
            return false;
        }

        return true;
    }

    public static boolean validateNums(String numStr) {
        try {
            double num = Double.parseDouble(numStr);
            if (num < 0) {
                return false;
            }
        } catch (NumberFormatException ex) {

            return false;
        }
        return true;
    }

    public static boolean validatePhoneNumber(String phone) {
        if (phone == null || !phone.trim().matches("\\d{10,15}")) {
            JOptionPane.showMessageDialog(null, "Phone number must be 10 to 15 digits.");
            return false;
        }
        return true;
    }

    public static boolean validateAddress(String address) {
        if (address == null || address.trim().length() < 3) {
            JOptionPane.showMessageDialog(null, "Please enter a valid address.");
            return false;
        }
        return true;
    }



    public static boolean validateDateOfBirth(int day, int month, int year) {
        try {
            java.time.LocalDate dob = java.time.LocalDate.of(year, month, day); 
            if (dob.isAfter(java.time.LocalDate.now())) {
                JOptionPane.showMessageDialog(null, "Date of birth cannot be in the future.");
                return false;
            }
            return true;
        } catch (java.time.DateTimeException e) {
            JOptionPane.showMessageDialog(null, "Invalid date of birth.");
            return false;
        }
    }
    
    public static boolean validateInteger(String input) {
        if (input == null || input.trim().isEmpty()) {
            return false;
        }

        try {
            Integer.parseInt(input.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

}
