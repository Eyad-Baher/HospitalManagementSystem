/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Billing;

/**
 *
 * @author Lina Islam
 */
public interface PaymentStrategy {
    String getMethodName();
    void process(double amount);
    
}
