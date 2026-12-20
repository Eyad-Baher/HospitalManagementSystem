/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Billing;

/**
 *
 * @author Lina Islam
 */
public class CardPayment implements PaymentStrategy {
    @Override
    public String getMethodName(){
        return "CARD";
    }
    
    @Override
    public void process(double amount){
        System.out.println("Processed card payment of"+amount);
        
    }
    
}
