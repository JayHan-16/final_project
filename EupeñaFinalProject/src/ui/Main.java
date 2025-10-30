package ui;

import controller.SoftDrinkController;
import model.SoftDrinkManager;
import javax.swing.UIManager;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {
    public static void main(String[] args) {
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, "Error setting L&F", ex);
        }

        SoftDrinkManager manager = new SoftDrinkManager();
        SoftDrinkController controller = new SoftDrinkController(manager);
        
        java.awt.EventQueue.invokeLater(() -> {
            MainForm view = new MainForm(controller); 
            controller.setView(view);

            view.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    manager.saveSoftDrinks(); 
                    System.exit(0);
                }
            });

            view.setVisible(true);
        });
    }
}