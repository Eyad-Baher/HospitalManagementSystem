/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LoginBackend;

/**
 *
 * @author HP
 */
public class AdminRole extends BaseRole{
     public AdminRole() {
        super("Administrator");     
    }

    // TODO: override can(String key) so the administrator may do and see everything
     @Override
     public boolean can(String key)
     {
         return true;
     }
    
    
}
