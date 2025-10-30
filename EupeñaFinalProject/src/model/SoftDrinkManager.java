package model;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import util.IdGenerator;


public class SoftDrinkManager {
    
    private static final String FILE_NAME = "softdrink_menu.ser";
    private HashMap<String, SoftDrink> softdrinks;

    public SoftDrinkManager() {
        softdrinks = new HashMap<>();  
        loadSoftDrinks();  
    }

   public void addSoftDrink(SoftDrink softdrink) {
    if (softdrink == null) {
        return;
    }

    int year = LocalDate.now().getYear(); 
    String id = IdGenerator.generateNewBarcode(year);
    while (softdrinks.containsKey(id)) {
        id = IdGenerator.generateNewBarcode(year);
    }
    
    softdrink.setBarcode(id);   
    softdrinks.put(id, softdrink);
}
    
    public SoftDrink deleteSoftDrink(String id){
        return softdrinks.remove(id);  
    }

    public SoftDrink findSoftDrink(String id) {
        return softdrinks.get(id);
    }
    
    public HashMap<String, SoftDrink> findAll(){
        return softdrinks;
    }
    
    public boolean updateSoftDrink(SoftDrink updatedSoftDrink) {
        if (softdrinks.containsKey(updatedSoftDrink.getBarcode())) {
            softdrinks.put(updatedSoftDrink.getBarcode(), updatedSoftDrink);
            return true;
        }
        return false;
    }
    
   @SuppressWarnings("unchecked")
   public void loadSoftDrinks() {
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(FILE_NAME);
            try (ObjectInputStream ois = new ObjectInputStream(fis)) {
                Object readObj = ois.readObject();
                this.softdrinks = (HashMap<String, SoftDrink>) readObj; 
            }
            fis.close();
        } catch (java.io.FileNotFoundException e) {
             Logger.getLogger(SoftDrinkManager.class.getName()).log(Level.INFO, "No existing data file found. Starting fresh.");
        } catch (IOException | ClassNotFoundException e) {
            Logger.getLogger(SoftDrinkManager.class.getName()).log(Level.SEVERE, "Error loading records.", e);
        }
    }

    
    public int saveSoftDrinks(){
        int errorCode = 0;
        try(FileOutputStream fos = new FileOutputStream(this.FILE_NAME);
            ObjectOutputStream oos = new ObjectOutputStream(fos)){
            
            oos.writeObject(softdrinks);   
            
        }catch(IOException e){
            errorCode = 1;
            Logger.getLogger(SoftDrinkManager.class.getName()).log(Level.SEVERE, "Error saving records.", e);
        }
        return errorCode;
    }
}
