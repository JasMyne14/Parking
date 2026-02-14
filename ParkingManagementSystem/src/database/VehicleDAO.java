package database;

import vehicles.Vehicle;
import vehicles.VehicleFactory;
import models.VehicleType;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {
    private Connection connection;
    
    public VehicleDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
public boolean saveVehicle(Vehicle vehicle) {
    // SQLite uses "INSERT OR REPLACE" to handle existing primary keys (license plates)
    String query = "INSERT OR REPLACE INTO vehicles (license_plate, vehicle_type, entry_time, exit_time, spot_id, is_currently_parked) " +
                   "VALUES (?, ?, ?, ?, ?, ?)";
    
    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
        pstmt.setString(1, vehicle.getLicensePlate());
        pstmt.setString(2, vehicle.getVehicleType().name());
        pstmt.setTimestamp(3, vehicle.getEntryTime() != null ? Timestamp.valueOf(vehicle.getEntryTime()) : null);
        pstmt.setTimestamp(4, vehicle.getExitTime() != null ? Timestamp.valueOf(vehicle.getExitTime()) : null);
        pstmt.setString(5, vehicle.getSpotId());
        pstmt.setBoolean(6, vehicle.isCurrentlyParked());
        
        int rowsAffected = pstmt.executeUpdate();
        return rowsAffected > 0;
    } catch (SQLException e) {
        System.err.println("Error saving vehicle to SQLite:");
        e.printStackTrace();
        return false;
    }
}
    public Vehicle getVehicleByPlate(String licensePlate) {
        String query = "SELECT * FROM vehicles WHERE license_plate = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, licensePlate);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                VehicleType type = VehicleType.valueOf(rs.getString("vehicle_type"));
                Vehicle vehicle = VehicleFactory.createVehicle(type, licensePlate);
                
                Timestamp entryTimestamp = rs.getTimestamp("entry_time");
                if (entryTimestamp != null) {
                    vehicle.setEntryTime(entryTimestamp.toLocalDateTime());
                }
                
                Timestamp exitTimestamp = rs.getTimestamp("exit_time");
                if (exitTimestamp != null) {
                    vehicle.setExitTime(exitTimestamp.toLocalDateTime());
                }
                
                vehicle.setSpotId(rs.getString("spot_id"));
                vehicle.setCurrentlyParked(rs.getBoolean("is_currently_parked"));
                
                return vehicle;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    public List<Vehicle> getAllParkedVehicles() {
        List<Vehicle> vehicles = new ArrayList<>();
        String query = "SELECT * FROM vehicles WHERE is_currently_parked = TRUE";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                String licensePlate = rs.getString("license_plate");
                VehicleType type = VehicleType.valueOf(rs.getString("vehicle_type"));
                Vehicle vehicle = VehicleFactory.createVehicle(type, licensePlate);
                
                Timestamp entryTimestamp = rs.getTimestamp("entry_time");
                if (entryTimestamp != null) {
                    vehicle.setEntryTime(entryTimestamp.toLocalDateTime());
                }
                
                vehicle.setSpotId(rs.getString("spot_id"));
                vehicle.setCurrentlyParked(true);
                
                vehicles.add(vehicle);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return vehicles;
    }
    
    public boolean updateVehicleExit(String licensePlate, LocalDateTime exitTime) {
        String query = "UPDATE vehicles SET exit_time = ?, is_currently_parked = FALSE WHERE license_plate = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setTimestamp(1, Timestamp.valueOf(exitTime));
            pstmt.setString(2, licensePlate);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
