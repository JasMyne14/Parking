package payment;

import vehicles.Vehicle;
import models.ParkingSpot;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Ticket {
    private String ticketId;
    private String licensePlate;
    private String spotId;
    private LocalDateTime entryTime;
    
    public Ticket(Vehicle vehicle, ParkingSpot spot) {
        this.licensePlate = vehicle.getLicensePlate();
        this.spotId = spot.getSpotId();
        this.entryTime = LocalDateTime.now();
        this.ticketId = generateTicketId();
    }
    
    public Ticket(String ticketId, String licensePlate, String spotId, LocalDateTime entryTime) {
        this.ticketId = ticketId;
        this.licensePlate = licensePlate;
        this.spotId = spotId;
        this.entryTime = entryTime;
    }
    
    private String generateTicketId() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return "T-" + licensePlate + "-" + entryTime.format(formatter);
    }
    
    public String getFormattedTicket() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return "=================================\n" +
               "      PARKING TICKET\n" +
               "=================================\n" +
               "Ticket ID: " + ticketId + "\n" +
               "License Plate: " + licensePlate + "\n" +
               "Parking Spot: " + spotId + "\n" +
               "Entry Time: " + entryTime.format(formatter) + "\n" +
               "=================================\n" +
               "Please keep this ticket for exit\n" +
               "=================================";
    }
    
    // Getters and Setters
    public String getTicketId() {
        return ticketId;
    }
    
    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }
    
    public String getLicensePlate() {
        return licensePlate;
    }
    
    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }
    
    public String getSpotId() {
        return spotId;
    }
    
    public void setSpotId(String spotId) {
        this.spotId = spotId;
    }
    
    public LocalDateTime getEntryTime() {
        return entryTime;
    }
    
    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }
}
