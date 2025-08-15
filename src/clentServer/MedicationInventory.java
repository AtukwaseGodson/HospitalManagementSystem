package clentServer;

import datastructures.*;
import java.util.HashMap;
import java.util.Map;

public class MedicationInventory {
    private Map<String, MedicationItem> inventory;
    
    public MedicationInventory() {
        inventory = new HashMap<>();
    }
    
    // Add medication to inventory
    public void addMedication(MedicationItem medication) {
        inventory.put(medication.getMedicationId(), medication);
    }
    
    // Remove medication from inventory
    public MedicationItem removeMedication(String medicationId) {
        return inventory.remove(medicationId);
    }
    
    // Update medication quantity
    public void updateQuantity(String medicationId, int newQuantity) {
        if (inventory.containsKey(medicationId)) {
            inventory.get(medicationId).setQuantity(newQuantity);
        }
    }
    
    // Check if medication exists
    public boolean hasMedication(String medicationId) {
        return inventory.containsKey(medicationId);
    }
    
    // Get medication details
    public MedicationItem getMedication(String medicationId) {
        return inventory.get(medicationId);
    }
    
    // Get low stock medications (quantity below threshold)
    public Map<String, MedicationItem> getLowStockMedications(int threshold) {
        Map<String, MedicationItem> lowStock = new HashMap<>();
        for (Map.Entry<String, MedicationItem> entry : inventory.entrySet()) {
            if (entry.getValue().getQuantity() < threshold) {
                lowStock.put(entry.getKey(), entry.getValue());
            }
        }
        return lowStock;
    }
}

class MedicationItem {
    private String medicationId;
    private String name;
    private int quantity;
    private double price;
    
    public MedicationItem(String medicationId, String name, int quantity, double price) {
        this.medicationId = medicationId;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }
    
    // Getters and setters
    public String getMedicationId() { return medicationId; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
} 