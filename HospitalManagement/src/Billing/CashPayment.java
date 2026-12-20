/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Billing;

/**
 *
 * @author Lina Islam
 */
public class CashPayment implements PaymentStrategy {
    @Override
    public String getMethodName(){
        return "CASH";
    }
    @Override
    public void process(double amount){
        System.out.println("Processed cash  payment of"+amount);
    }
}
