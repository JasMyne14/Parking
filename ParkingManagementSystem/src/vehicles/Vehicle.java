package vehicles;

import models.*;
import java.time.LocalDateTime;

/**
 * Abstract Vehicle class - demonstrates Inheritance and Polymorphism
 */
public abstract class Vehicle {
    protected String licensePlate;
    protected VehicleType vehicleType;
    protected LocalDateTime entryTime;
    protected LocalDateTime exitTime;
    protected String spotId;
    protected boolean isCurrentlyParked;
    
    public Vehicle(String licensePlate, VehicleType vehicleType) {
        this.licensePlate = licensePlate;
        this.vehicleType = vehicleType;
        this.isCurrentlyParked = false;
    }
    
    // Abstract method - must be implemented by subclasses (Polymorphism)
    public abstract boolean canParkIn(SpotType spotType);
    
    // Getters and Setters
    public String getLicensePlate() {
        return licensePlate;
    }
    
    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }
    
    public VehicleType getVehicleType() {
        return vehicleType;
    }
    
    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }
    
    public LocalDateTime getEntryTime() {
        return entryTime;
    }
    
    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }
    
    public LocalDateTime getExitTime() {
        return exitTime;
    }
    
    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }
    
    public String getSpotId() {
        return spotId;
    }
    
    public void setSpotId(String spotId) {
        this.spotId = spotId;
    }
    
    public boolean isCurrentlyParked() {
        return isCurrentlyParked;
    }
    
    public void setCurrentlyParked(boolean currentlyParked) {
        isCurrentlyParked = currentlyParked;
    }
    
    @Override
    public String toString() {
        return licensePlate + " (" + vehicleType + ")";
    }
}
