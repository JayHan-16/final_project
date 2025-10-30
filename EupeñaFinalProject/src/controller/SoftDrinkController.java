package controller;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import model.SoftDrink;
import model.SoftDrinkManager;
import ui.MainForm;  

 
public class SoftDrinkController {
    private final SoftDrinkManager model;
    private MainForm view;  

    public SoftDrinkController(SoftDrinkManager model) {
        this.model = model;
    }

    public void setView(MainForm view) {
        this.view = view;
    }      
    
    public void handleSoftDrink(String name, String current, String original){ 
    if (name == null || name.trim().isEmpty() || current == null || current.trim().isEmpty()){
        return;
    }

    SoftDrink softdrink = new SoftDrink();
    softdrink.setName(name);
    softdrink.setCurrentPrice(current);
    
    if (original != null && !original.trim().isEmpty()) {
        softdrink.setOriginalPrice(original);
        softdrink.setStatus("out of stock");
    } else {
        softdrink.setOriginalPrice("");
        softdrink.setStatus("on stock");
    }
    
    this.model.addSoftDrink(softdrink);
    this.model.saveSoftDrinks();
    
    if (this.view != null){
        this.view.refreshSoftDrinkList();  
    }
}
    public boolean handleDeleteSoftDrink(String id){
        
        SoftDrink softdrink = this.model.deleteSoftDrink(id); 
        if (softdrink != null){
            this.model.saveSoftDrinks();
            System.out.println("Deleted menu: " + softdrink);
            if (view != null) {
                this.view.refreshSoftDrinkList();
            }
            return true;
        }else{
            System.out.println("softdrink not found");
            return  false;
        }
    }

    
    public boolean handleUpdateSoftDrink(String id, String name, String current, String original, String status){
        if (id == null || id.trim().isEmpty() || name == null || current == null || original == null || status == null) {
             return false;
        }
        
        SoftDrink softdrink = this.model.findSoftDrink(id);
        if (softdrink == null) { 
            System.out.println("Update failed: Record ID not found: " + id);
            return false;
        }
        
        softdrink.setName(name);
        softdrink.setCurrentPrice(current);
        softdrink.setOriginalPrice(original);
        softdrink.setStatus(status);

        boolean updated = this.model.updateSoftDrink(softdrink);
        
        if (updated) {
            this.model.saveSoftDrinks();
            
            if (this.view != null) {
                this.view.refreshSoftDrinkList();
            }
            return true;
        }
        return false;
    }

    public List<SoftDrink> getAllSoftDrink(){
        Collection<SoftDrink> softdrinksFromMap = this.model.findAll().values();
        return new ArrayList<>(softdrinksFromMap);
    }
    
    public SoftDrink getSoftDrinkDetails(String id){
        return this.model.findSoftDrink(id);
    }
}
