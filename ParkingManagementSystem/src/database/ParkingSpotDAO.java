package database;

import models.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ParkingSpotDAO {
    private Connection connection;
    
    public ParkingSpotDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public List<ParkingSpot> getAllSpots() {
        List<ParkingSpot> spots = new ArrayList<>();
        String query = "SELECT * FROM parking_spots ORDER BY floor_number, row_number, spot_number";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                ParkingSpot spot = new ParkingSpot();
                spot.setSpotId(rs.getString("spot_id"));
                spot.setFloorNumber(rs.getInt("floor_number"));
                spot.setRowNumber(rs.getInt("row_number"));
                spot.setSpotNumber(rs.getInt("spot_number"));
                spot.setSpotType(SpotType.valueOf(rs.getString("spot_type")));
                spot.setHourlyRate(rs.getDouble("hourly_rate"));
                spot.setStatus(SpotStatus.valueOf(rs.getString("status")));
                spot.setCurrentVehicle(rs.getString("current_vehicle"));
                
                spots.add(spot);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return spots;
    }
    
    public List<ParkingSpot> getSpotsByFloor(int floorNumber) {
        List<ParkingSpot> spots = new ArrayList<>();
        String query = "SELECT * FROM parking_spots WHERE floor_number = ? ORDER BY row_number, spot_number";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, floorNumber);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                ParkingSpot spot = new ParkingSpot();
                spot.setSpotId(rs.getString("spot_id"));
                spot.setFloorNumber(rs.getInt("floor_number"));
                spot.setRowNumber(rs.getInt("row_number"));
                spot.setSpotNumber(rs.getInt("spot_number"));
                spot.setSpotType(SpotType.valueOf(rs.getString("spot_type")));
                spot.setHourlyRate(rs.getDouble("hourly_rate"));
                spot.setStatus(SpotStatus.valueOf(rs.getString("status")));
                spot.setCurrentVehicle(rs.getString("current_vehicle"));
                
                spots.add(spot);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return spots;
    }
    
    public ParkingSpot getSpotById(String spotId) {
        String query = "SELECT * FROM parking_spots WHERE spot_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, spotId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                ParkingSpot spot = new ParkingSpot();
                spot.setSpotId(rs.getString("spot_id"));
                spot.setFloorNumber(rs.getInt("floor_number"));
                spot.setRowNumber(rs.getInt("row_number"));
                spot.setSpotNumber(rs.getInt("spot_number"));
                spot.setSpotType(SpotType.valueOf(rs.getString("spot_type")));
                spot.setHourlyRate(rs.getDouble("hourly_rate"));
                spot.setStatus(SpotStatus.valueOf(rs.getString("status")));
                spot.setCurrentVehicle(rs.getString("current_vehicle"));
                
                return spot;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    public boolean updateSpotStatus(String spotId, SpotStatus status, String vehiclePlate) {
        String query = "UPDATE parking_spots SET status = ?, current_vehicle = ? WHERE spot_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, status.name());
            pstmt.setString(2, vehiclePlate);
            pstmt.setString(3, spotId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<ParkingSpot> getAvailableSpots() {
        List<ParkingSpot> spots = new ArrayList<>();
        String query = "SELECT * FROM parking_spots WHERE status = 'AVAILABLE'";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                ParkingSpot spot = new ParkingSpot();
                spot.setSpotId(rs.getString("spot_id"));
                spot.setFloorNumber(rs.getInt("floor_number"));
                spot.setRowNumber(rs.getInt("row_number"));
                spot.setSpotNumber(rs.getInt("spot_number"));
                spot.setSpotType(SpotType.valueOf(rs.getString("spot_type")));
                spot.setHourlyRate(rs.getDouble("hourly_rate"));
                spot.setStatus(SpotStatus.valueOf(rs.getString("status")));
                spot.setCurrentVehicle(rs.getString("current_vehicle"));
                
                spots.add(spot);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return spots;
    }
}
