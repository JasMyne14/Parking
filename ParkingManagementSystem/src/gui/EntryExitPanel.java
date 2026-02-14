package gui;

import models.*;
import vehicles.*;
import payment.*;
import database.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class EntryExitPanel extends JPanel {
    private JTextField licensePlateField;
    private JComboBox<VehicleType> vehicleTypeCombo;
    private JButton parkButton;
    private JButton exitButton;
    private JTextArea resultArea;
    
    private VehicleDAO vehicleDAO;
    private ParkingSpotDAO spotDAO;
    private TicketDAO ticketDAO;
    private FineDAO fineDAO;
    private PaymentDAO paymentDAO;
    
    public EntryExitPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Initialize DAOs
        vehicleDAO = new VehicleDAO();
        spotDAO = new ParkingSpotDAO();
        ticketDAO = new TicketDAO();
        fineDAO = new FineDAO();
        paymentDAO = new PaymentDAO();
        
        // Create panels
        JPanel topPanel = createEntryPanel();
        JPanel bottomPanel = createExitPanel();
        
        // Result area
        resultArea = new JTextArea(15, 40);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(resultArea);
        
        // Add to main panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createEntryPanel() {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder("Vehicle Entry"));
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        panel.add(new JLabel("License Plate:"));
        licensePlateField = new JTextField(15);
        panel.add(licensePlateField);
        
        panel.add(new JLabel("Vehicle Type:"));
        vehicleTypeCombo = new JComboBox<>(VehicleType.values());
        panel.add(vehicleTypeCombo);
        
        parkButton = new JButton("Park Vehicle");
        parkButton.addActionListener(e -> handleParkVehicle());
        panel.add(parkButton);
        
        return panel;
    }
    
    private JPanel createExitPanel() {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder("Vehicle Exit"));
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        exitButton = new JButton("Process Exit & Payment");
        exitButton.addActionListener(e -> handleExitVehicle());
        panel.add(exitButton);
        
        return panel;
    }
    
    private void handleParkVehicle() {
        String licensePlate = licensePlateField.getText().trim().toUpperCase();
        
        if (licensePlate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter license plate number!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        VehicleType vehicleType = (VehicleType) vehicleTypeCombo.getSelectedItem();
        
        // Check if vehicle is already parked
        Vehicle existingVehicle = vehicleDAO.getVehicleByPlate(licensePlate);
        if (existingVehicle != null && existingVehicle.isCurrentlyParked()) {
            JOptionPane.showMessageDialog(this, "This vehicle is already parked!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Get available spots for this vehicle type
        List<ParkingSpot> availableSpots = ParkingLot.getInstance().getAvailableSpots(vehicleType);
        
        if (availableSpots.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No available spots for this vehicle type!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Show spot selection dialog
        ParkingSpot selectedSpot = showSpotSelectionDialog(availableSpots);
        
        if (selectedSpot == null) {
            return; // User cancelled
        }
        
        // Create vehicle
        Vehicle vehicle = VehicleFactory.createVehicle(vehicleType, licensePlate);
        vehicle.setEntryTime(LocalDateTime.now());
        vehicle.setSpotId(selectedSpot.getSpotId());
        vehicle.setCurrentlyParked(true);
        
        // Save vehicle to database
        if (vehicleDAO.saveVehicle(vehicle)) {
            // Update spot status
            spotDAO.updateSpotStatus(selectedSpot.getSpotId(), SpotStatus.OCCUPIED, licensePlate);
            
            // Create and save ticket
            Ticket ticket = new Ticket(vehicle, selectedSpot);
            ticketDAO.saveTicket(ticket);
            
            // Show ticket
            resultArea.setText(ticket.getFormattedTicket());
            
            // Refresh parking lot
            ParkingLot.getInstance().refreshFloors();
            
            JOptionPane.showMessageDialog(this, "Vehicle parked successfully!", 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
            // Clear fields
            licensePlateField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to park vehicle!", 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private ParkingSpot showSpotSelectionDialog(List<ParkingSpot> spots) {
        String[] columnNames = {"Spot ID", "Floor", "Type", "Rate (RM/hr)"};
        Object[][] data = new Object[spots.size()][4];
        
        for (int i = 0; i < spots.size(); i++) {
            ParkingSpot spot = spots.get(i);
            data[i][0] = spot.getSpotId();
            data[i][1] = "Floor " + spot.getFloorNumber();
            data[i][2] = spot.getSpotType();
            data[i][3] = String.format("RM %.2f", spot.getHourlyRate());
        }
        
        JTable table = new JTable(data, columnNames);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(500, 300));
        
        int result = JOptionPane.showConfirmDialog(this, scrollPane, 
            "Select Parking Spot", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION && table.getSelectedRow() >= 0) {
            return spots.get(table.getSelectedRow());
        }
        
        return null;
    }
    
    private void handleExitVehicle() {
        String licensePlate = licensePlateField.getText().trim().toUpperCase();
        
        if (licensePlate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter license plate number!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Find vehicle
        Vehicle vehicle = vehicleDAO.getVehicleByPlate(licensePlate);
        
        if (vehicle == null || !vehicle.isCurrentlyParked()) {
            JOptionPane.showMessageDialog(this, "Vehicle not found or not currently parked!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Get parking spot
        ParkingSpot spot = spotDAO.getSpotById(vehicle.getSpotId());
        
        if (spot == null) {
            JOptionPane.showMessageDialog(this, "Parking spot not found!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Calculate duration and fees
        LocalDateTime exitTime = LocalDateTime.now();
        long durationHours = FeeCalculator.calculateDuration(vehicle.getEntryTime(), exitTime);
        
        // Special handling for handicapped vehicles
        double hourlyRate = spot.getHourlyRate();
        if (vehicle instanceof HandicappedVehicle && spot.getSpotType() == SpotType.HANDICAPPED) {
            hourlyRate = 2.00; // Discounted rate
        }
        
        double parkingFee = FeeCalculator.calculateParkingFee(durationHours, hourlyRate);
        
        // Check for fines
        List<Fine> unpaidFines = fineDAO.getUnpaidFinesByPlate(licensePlate);
        double totalFines = unpaidFines.stream().mapToDouble(Fine::getAmount).sum();
        
        // Check if overstaying (create new fine)
        FineScheme currentScheme = fineDAO.getCurrentFineScheme();
        if (durationHours > 24) {
            double newFine = FineCalculator.calculateFine(durationHours, currentScheme);
            String reason = FineCalculator.getFineReason(durationHours, currentScheme);
            
            Fine fine = new Fine(licensePlate, newFine, reason);
            fineDAO.saveFine(fine);
            totalFines += newFine;
        }
        
        double totalAmount = parkingFee + totalFines;
        
        // Show payment dialog
        PaymentMethod paymentMethod = showPaymentDialog(parkingFee, totalFines, totalAmount, durationHours);
        
        if (paymentMethod != null) {
            // Process payment
            Payment payment = new Payment(licensePlate, parkingFee, totalFines, paymentMethod);
            paymentDAO.savePayment(payment);
            
            // Mark fines as paid
            if (totalFines > 0) {
                fineDAO.markAllFinesAsPaid(licensePlate);
            }
            
            // Update vehicle exit time
            vehicleDAO.updateVehicleExit(licensePlate, exitTime);
            
            // Free parking spot
            spotDAO.updateSpotStatus(spot.getSpotId(), SpotStatus.AVAILABLE, null);
            
            // Generate receipt
            Receipt receipt = new Receipt(vehicle.getEntryTime(), exitTime, durationHours,
                parkingFee, totalFines, paymentMethod, licensePlate, spot.getSpotId());
            
            resultArea.setText(receipt.getFormattedReceipt());
            
            // Refresh parking lot
            ParkingLot.getInstance().refreshFloors();
            
            JOptionPane.showMessageDialog(this, "Payment processed successfully!", 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
            licensePlateField.setText("");
        }
    }
    
    private PaymentMethod showPaymentDialog(double parkingFee, double fineAmount, 
                                           double totalAmount, long hours) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        panel.add(new JLabel("Duration:"));
        panel.add(new JLabel(hours + " hour(s)"));
        
        panel.add(new JLabel("Parking Fee:"));
        panel.add(new JLabel(String.format("RM %.2f", parkingFee)));
        
        if (fineAmount > 0) {
            panel.add(new JLabel("Fine Amount:"));
            panel.add(new JLabel(String.format("RM %.2f", fineAmount)));
        }
        
        panel.add(new JLabel(""));
        panel.add(new JSeparator());
        
        panel.add(new JLabel("TOTAL AMOUNT:"));
        JLabel totalLabel = new JLabel(String.format("RM %.2f", totalAmount));
        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(totalLabel);
        
        panel.add(new JLabel(""));
        panel.add(new JLabel(""));
        
        panel.add(new JLabel("Payment Method:"));
        JComboBox<PaymentMethod> paymentCombo = new JComboBox<>(PaymentMethod.values());
        panel.add(paymentCombo);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Payment", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            return (PaymentMethod) paymentCombo.getSelectedItem();
        }
        
        return null;
    }
}
