package database;

import payment.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FineDAO {
    private Connection connection;
    
    public FineDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public boolean saveFine(Fine fine) {
        String query = "INSERT INTO fines (license_plate, amount, reason, is_paid, created_date) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, fine.getLicensePlate());
            pstmt.setDouble(2, fine.getAmount());
            pstmt.setString(3, fine.getReason());
            pstmt.setBoolean(4, fine.isPaid());
            pstmt.setTimestamp(5, Timestamp.valueOf(fine.getCreatedDate()));
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    fine.setFineId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    public List<Fine> getUnpaidFinesByPlate(String licensePlate) {
        List<Fine> fines = new ArrayList<>();
        String query = "SELECT * FROM fines WHERE license_plate = ? AND is_paid = FALSE";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, licensePlate);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Fine fine = new Fine();
                fine.setFineId(rs.getInt("fine_id"));
                fine.setLicensePlate(rs.getString("license_plate"));
                fine.setAmount(rs.getDouble("amount"));
                fine.setReason(rs.getString("reason"));
                fine.setPaid(rs.getBoolean("is_paid"));
                fine.setCreatedDate(rs.getTimestamp("created_date").toLocalDateTime());
                
                fines.add(fine);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return fines;
    }
    
    public List<Fine> getAllUnpaidFines() {
        List<Fine> fines = new ArrayList<>();
        String query = "SELECT * FROM fines WHERE is_paid = FALSE ORDER BY created_date DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Fine fine = new Fine();
                fine.setFineId(rs.getInt("fine_id"));
                fine.setLicensePlate(rs.getString("license_plate"));
                fine.setAmount(rs.getDouble("amount"));
                fine.setReason(rs.getString("reason"));
                fine.setPaid(rs.getBoolean("is_paid"));
                fine.setCreatedDate(rs.getTimestamp("created_date").toLocalDateTime());
                
                fines.add(fine);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return fines;
    }
    
    public boolean markFineAsPaid(int fineId) {
        String query = "UPDATE fines SET is_paid = TRUE, paid_date = ? WHERE fine_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setInt(2, fineId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean markAllFinesAsPaid(String licensePlate) {
        String query = "UPDATE fines SET is_paid = TRUE, paid_date = ? WHERE license_plate = ? AND is_paid = FALSE";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setString(2, licensePlate);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get/Set current fine scheme
    public FineScheme getCurrentFineScheme() {
        String query = "SELECT current_scheme FROM fine_schemes WHERE id = 1";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            if (rs.next()) {
                return FineScheme.valueOf(rs.getString("current_scheme"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return FineScheme.FIXED; // Default
    }
    
    public boolean setCurrentFineScheme(FineScheme scheme) {
        String query = "UPDATE fine_schemes SET current_scheme = ? WHERE id = 1";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, scheme.name());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
