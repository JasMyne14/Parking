package database;

import payment.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {
    private Connection connection;
    
    public PaymentDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public boolean savePayment(Payment payment) {
        String query = "INSERT INTO payments (license_plate, parking_fee, fine_amount, total_amount, payment_method, payment_time) " +
                      "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, payment.getLicensePlate());
            pstmt.setDouble(2, payment.getParkingFee());
            pstmt.setDouble(3, payment.getFineAmount());
            pstmt.setDouble(4, payment.getTotalAmount());
            pstmt.setString(5, payment.getPaymentMethod().name());
            pstmt.setTimestamp(6, Timestamp.valueOf(payment.getPaymentTime()));
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    payment.setPaymentId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    public List<Payment> getAllPayments() {
        List<Payment> payments = new ArrayList<>();
        String query = "SELECT * FROM payments ORDER BY payment_time DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Payment payment = new Payment();
                payment.setPaymentId(rs.getInt("payment_id"));
                payment.setLicensePlate(rs.getString("license_plate"));
                payment.setParkingFee(rs.getDouble("parking_fee"));
                payment.setFineAmount(rs.getDouble("fine_amount"));
                payment.setTotalAmount(rs.getDouble("total_amount"));
                payment.setPaymentMethod(PaymentMethod.valueOf(rs.getString("payment_method")));
                payment.setPaymentTime(rs.getTimestamp("payment_time").toLocalDateTime());
                
                payments.add(payment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return payments;
    }
    
    public double getTotalRevenue() {
        String query = "SELECT SUM(total_amount) as total FROM payments";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0.0;
    }
    
    public double getTotalParkingFees() {
        String query = "SELECT SUM(parking_fee) as total FROM payments";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0.0;
    }
    
    public double getTotalFineRevenue() {
        String query = "SELECT SUM(fine_amount) as total FROM payments";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0.0;
    }
}
