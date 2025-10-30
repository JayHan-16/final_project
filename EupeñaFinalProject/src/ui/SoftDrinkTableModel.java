package ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import model.SoftDrink;


public class SoftDrinkTableModel extends AbstractTableModel {
    private List<SoftDrink> softdrinks;
    private final String[] COLUMN_NAMES = {"Barcode", "Softdrink Name", "Current Price", "Original Price", "Status"};
    
    public SoftDrinkTableModel() {
        this.softdrinks = new ArrayList<>();
    }

    public SoftDrink getSoftDrinkAt(int row) {
        return softdrinks.get(row);
    }

    @Override
    public int getRowCount() {
        return this.softdrinks.size();
    }

    @Override
    public int getColumnCount() {
        return this.COLUMN_NAMES.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMN_NAMES[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        SoftDrink softdrink = softdrinks.get(rowIndex);
        
        return switch (columnIndex) {
            case 0 ->  softdrink.getBarcode();
            case 1 ->  softdrink.getName();
            case 2 -> softdrink.getCurrentPrice();
            case 3 -> softdrink.getOriginalPrice();
            case 4 ->  softdrink.getStatus();
            default ->  null;
        };
    }
    
    public void setSoftDrink(List<SoftDrink> schools){
        this.softdrinks = schools;
        fireTableDataChanged();
    }

    public String getSoftDrinkId(int rowIndex){
        return softdrinks.get(rowIndex).getBarcode(); 
    }
}
