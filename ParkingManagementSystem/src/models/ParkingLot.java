package models;

import database.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * ParkingLot - Singleton Design Pattern
 * Ensures only one instance of the parking lot exists
 */
public class ParkingLot {
    private static ParkingLot instance;
    private String name;
    private List<Floor> floors;
    private ParkingSpotDAO spotDAO;
    
    // Private constructor prevents instantiation from other classes
    private ParkingLot() {
        this.name = "University Parking Lot";
        this.floors = new ArrayList<>();
        this.spotDAO = new ParkingSpotDAO();
        initializeFloors();
    }
    
    // Global point of access to the instance
    public static ParkingLot getInstance() {
        if (instance == null) {
            synchronized (ParkingLot.class) {
                if (instance == null) {
                    instance = new ParkingLot();
                }
            }
        }
        return instance;
    }
    
    private void initializeFloors() {
        // Load floors and spots from database
        for (int i = 1; i <= 5; i++) {
            Floor floor = new Floor(i);
            List<ParkingSpot> spotsOnFloor = spotDAO.getSpotsByFloor(i);
            for (ParkingSpot spot : spotsOnFloor) {
                floor.addSpot(spot);
            }
            floors.add(floor);
        }
    }
    
    public void refreshFloors() {
        floors.clear();
        initializeFloors();
    }
    
    public List<ParkingSpot> getAvailableSpots(VehicleType vehicleType) {
        List<ParkingSpot> availableSpots = new ArrayList<>();
        
        for (Floor floor : floors) {
            for (ParkingSpot spot : floor.getParkingSpots()) {
                if (spot.isAvailable()) {
                    // Check if vehicle can park in this spot type
                    if (canParkInSpot(vehicleType, spot.getSpotType())) {
                        availableSpots.add(spot);
                    }
                }
            }
        }
        
        return availableSpots;
    }
    
    private boolean canParkInSpot(VehicleType vehicleType, SpotType spotType) {
        switch (vehicleType) {
            case MOTORCYCLE:
                return spotType == SpotType.COMPACT;
            case CAR:
                return spotType == SpotType.COMPACT || spotType == SpotType.REGULAR;
            case SUV:
                return spotType == SpotType.REGULAR;
            case HANDICAPPED:
                return true; // Can park anywhere
            default:
                return false;
        }
    }
    
    public double getTotalOccupancy() {
        int totalSpots = 0;
        int occupiedSpots = 0;
        
        for (Floor floor : floors) {
            totalSpots += floor.getTotalSpots();
            occupiedSpots += floor.getOccupiedSpots();
        }
        
        if (totalSpots == 0) return 0.0;
        return (occupiedSpots * 100.0) / totalSpots;
    }
    
    public int getTotalAvailableSpots() {
        return floors.stream()
                .mapToInt(Floor::getAvailableSpotCount)
                .sum();
    }
    
    public int getTotalOccupiedSpots() {
        return floors.stream()
                .mapToInt(Floor::getOccupiedSpots)
                .sum();
    }
    
    public int getTotalSpots() {
        return floors.stream()
                .mapToInt(Floor::getTotalSpots)
                .sum();
    }
    
    public ParkingSpot getSpotById(String spotId) {
        for (Floor floor : floors) {
            for (ParkingSpot spot : floor.getParkingSpots()) {
                if (spot.getSpotId().equals(spotId)) {
                    return spot;
                }
            }
        }
        return null;
    }
    
    // Getters
    public String getName() {
        return name;
    }
    
    public List<Floor> getFloors() {
        return floors;
    }
}
