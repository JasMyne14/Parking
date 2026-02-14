package database;

import payment.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TicketDAO {
    private Connection connection;
    
    public TicketDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public boolean saveTicket(Ticket ticket) {
        String query = "INSERT INTO tickets (ticket_id, license_plate, spot_id, entry_time) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, ticket.getTicketId());
            pstmt.setString(2, ticket.getLicensePlate());
            pstmt.setString(3, ticket.getSpotId());
            pstmt.setTimestamp(4, Timestamp.valueOf(ticket.getEntryTime()));
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public Ticket getTicketByPlate(String licensePlate) {
        String query = "SELECT * FROM tickets WHERE license_plate = ? ORDER BY entry_time DESC LIMIT 1";
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, licensePlate);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new Ticket(
                    rs.getString("ticket_id"),
                    rs.getString("license_plate"),
                    rs.getString("spot_id"),
                    rs.getTimestamp("entry_time").toLocalDateTime()
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
}
