package models;

public class ParkingSpot {
    private String spotId;
    private int floorNumber;
    private int rowNumber;
    private int spotNumber;
    private SpotType spotType;
    private double hourlyRate;
    private SpotStatus status;
    private String currentVehicle;
    
    public ParkingSpot() {
    }
    
    public ParkingSpot(String spotId, int floorNumber, int rowNumber, int spotNumber, 
                       SpotType spotType, double hourlyRate) {
        this.spotId = spotId;
        this.floorNumber = floorNumber;
        this.rowNumber = rowNumber;
        this.spotNumber = spotNumber;
        this.spotType = spotType;
        this.hourlyRate = hourlyRate;
        this.status = SpotStatus.AVAILABLE;
        this.currentVehicle = null;
    }
    
    public void occupy(String licensePlate) {
        this.status = SpotStatus.OCCUPIED;
        this.currentVehicle = licensePlate;
    }
    
    public void free() {
        this.status = SpotStatus.AVAILABLE;
        this.currentVehicle = null;
    }
    
    public boolean isAvailable() {
        return status == SpotStatus.AVAILABLE;
    }
    
    // Getters and Setters
    public String getSpotId() {
        return spotId;
    }
    
    public void setSpotId(String spotId) {
        this.spotId = spotId;
    }
    
    public int getFloorNumber() {
        return floorNumber;
    }
    
    public void setFloorNumber(int floorNumber) {
        this.floorNumber = floorNumber;
    }
    
    public int getRowNumber() {
        return rowNumber;
    }
    
    public void setRowNumber(int rowNumber) {
        this.rowNumber = rowNumber;
    }
    
    public int getSpotNumber() {
        return spotNumber;
    }
    
    public void setSpotNumber(int spotNumber) {
        this.spotNumber = spotNumber;
    }
    
    public SpotType getSpotType() {
        return spotType;
    }
    
    public void setSpotType(SpotType spotType) {
        this.spotType = spotType;
    }
    
    public double getHourlyRate() {
        return hourlyRate;
    }
    
    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }
    
    public SpotStatus getStatus() {
        return status;
    }
    
    public void setStatus(SpotStatus status) {
        this.status = status;
    }
    
    public String getCurrentVehicle() {
        return currentVehicle;
    }
    
    public void setCurrentVehicle(String currentVehicle) {
        this.currentVehicle = currentVehicle;
    }
    
    @Override
    public String toString() {
        return spotId + " (" + spotType + ") - " + status;
    }
}
