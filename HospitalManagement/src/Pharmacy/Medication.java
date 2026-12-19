/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Pharmacy;

/**
 *
 * @author Lina Islam
 */
public class Medication {
    private static int medCount =0;
    private String id;
    private String name;
    private String category;
    private int stock;
    private int reorderLevel;
    private double unitPrice;

    public Medication(String name, String category, int stock, int reorderLevel, double unitPrice) {
        medCount++;
        this.id = "MED-"+medCount;
        this.name = name;
        this.category = category;
        this.stock = stock;
        this.reorderLevel = reorderLevel;
        this.unitPrice = unitPrice;
    }
    
    public Medication(String id, String name, String category, int stock, int reorderLevel, double unitPrice) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.stock = stock;
        this.reorderLevel = reorderLevel;
        this.unitPrice = unitPrice;
        if(id.startsWith("MED-")){
            int num = Integer.parseInt(id.substring(4));
            if(num>=medCount)
                medCount=num+1;
        }
    }

    
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getReorderlevel() {
        return reorderLevel;
    }

    public void setReorderlevel(int reorderlevel) {
        this.reorderLevel = reorderlevel;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }
    
    public void addStock(int amount){
        if(amount <= 0)
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        stock += amount;
    }
    
    public void deductStock(int amount){
        if(amount <= 0)
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        else if (amount>=stock)
            throw new IllegalArgumentException("Insufficient Stock.");
        
        stock -= amount;
    }
    
    public String getStockStatus(){
      if (stock == 0)  
          return "Out of Stock";
      else if (stock <= reorderLevel)
          return "Low Stock";
      else 
          return "In Stock";
    }
    
     @Override
    public String toString() {
        return id + " - " + name + " (" + stock + " units, " + getStockStatus() + ")";
    }
}