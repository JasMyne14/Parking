package models;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Floor {
    private int floorNumber;
    private List<ParkingSpot> parkingSpots;
    
    public Floor(int floorNumber) {
        this.floorNumber = floorNumber;
        this.parkingSpots = new ArrayList<>();
    }
    
    public void addSpot(ParkingSpot spot) {
        parkingSpots.add(spot);
    }
    
    public List<ParkingSpot> getAvailableSpots() {
        return parkingSpots.stream()
                .filter(ParkingSpot::isAvailable)
                .collect(Collectors.toList());
    }
    
    public List<ParkingSpot> getAvailableSpots(SpotType type) {
        return parkingSpots.stream()
                .filter(ParkingSpot::isAvailable)
                .filter(spot -> spot.getSpotType() == type)
                .collect(Collectors.toList());
    }
    
    public double getOccupancyRate() {
        if (parkingSpots.isEmpty()) return 0.0;
        long occupiedCount = parkingSpots.stream()
                .filter(spot -> spot.getStatus() == SpotStatus.OCCUPIED)
                .count();
        return (occupiedCount * 100.0) / parkingSpots.size();
    }
    
    public int getTotalSpots() {
        return parkingSpots.size();
    }
    
    public int getOccupiedSpots() {
        return (int) parkingSpots.stream()
                .filter(spot -> spot.getStatus() == SpotStatus.OCCUPIED)
                .count();
    }
    
    public int getAvailableSpotCount() {
        return (int) parkingSpots.stream()
                .filter(ParkingSpot::isAvailable)
                .count();
    }
    
    // Getters and Setters
    public int getFloorNumber() {
        return floorNumber;
    }
    
    public void setFloorNumber(int floorNumber) {
        this.floorNumber = floorNumber;
    }
    
    public List<ParkingSpot> getParkingSpots() {
        return parkingSpots;
    }
    
    public void setParkingSpots(List<ParkingSpot> parkingSpots) {
        this.parkingSpots = parkingSpots;
    }
}
