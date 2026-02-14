package gui;

import models.*;
import vehicles.*;
import payment.*;
import database.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminPanel extends JPanel {
    private JLabel totalSpotsLabel;
    private JLabel occupiedSpotsLabel;
    private JLabel availableSpotsLabel;
    private JLabel occupancyRateLabel;
    private JLabel totalRevenueLabel;
    private JComboBox<FineScheme> fineSchemeCombo;
    private JButton refreshButton;
    private JTable spotsTable;
    private DefaultTableModel spotsTableModel;
    private JTable vehiclesTable;
    private DefaultTableModel vehiclesTableModel;
    
    private ParkingSpotDAO spotDAO;
    private VehicleDAO vehicleDAO;
    private PaymentDAO paymentDAO;
    private FineDAO fineDAO;
    
    public AdminPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Initialize DAOs
        spotDAO = new ParkingSpotDAO();
        vehicleDAO = new VehicleDAO();
        paymentDAO = new PaymentDAO();
        fineDAO = new FineDAO();
        
        // Create components
        JPanel topPanel = createStatisticsPanel();
        JPanel centerPanel = createTablesPanel();
        JPanel bottomPanel = createControlPanel();
        
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Initial data load
        refreshData();
    }
    
    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 15, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Statistics"));
        
        totalSpotsLabel = new JLabel("Total Spots: 0", SwingConstants.CENTER);
        occupiedSpotsLabel = new JLabel("Occupied: 0", SwingConstants.CENTER);
        availableSpotsLabel = new JLabel("Available: 0", SwingConstants.CENTER);
        occupancyRateLabel = new JLabel("Occupancy: 0%", SwingConstants.CENTER);
        totalRevenueLabel = new JLabel("Total Revenue: RM 0.00", SwingConstants.CENTER);
        JLabel emptyLabel = new JLabel("", SwingConstants.CENTER);
        
        // Style labels
        Font labelFont = new Font("Arial", Font.BOLD, 14);
        totalSpotsLabel.setFont(labelFont);
        occupiedSpotsLabel.setFont(labelFont);
        availableSpotsLabel.setFont(labelFont);
        occupancyRateLabel.setFont(labelFont);
        totalRevenueLabel.setFont(labelFont);
        
        panel.add(totalSpotsLabel);
        panel.add(occupiedSpotsLabel);
        panel.add(availableSpotsLabel);
        panel.add(occupancyRateLabel);
        panel.add(totalRevenueLabel);
        panel.add(emptyLabel);
        
        return panel;
    }
    
    private JPanel createTablesPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));
        
        // Parking spots table
        String[] spotColumns = {"Spot ID", "Floor", "Type", "Rate", "Status"};
        spotsTableModel = new DefaultTableModel(spotColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        spotsTable = new JTable(spotsTableModel);
        JScrollPane spotsScroll = new JScrollPane(spotsTable);
        spotsScroll.setBorder(BorderFactory.createTitledBorder("All Parking Spots"));
        
        // Currently parked vehicles table
        String[] vehicleColumns = {"License Plate", "Type", "Spot", "Entry Time"};
        vehiclesTableModel = new DefaultTableModel(vehicleColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vehiclesTable = new JTable(vehiclesTableModel);
        JScrollPane vehiclesScroll = new JScrollPane(vehiclesTable);
        vehiclesScroll.setBorder(BorderFactory.createTitledBorder("Currently Parked Vehicles"));
        
        panel.add(spotsScroll);
        panel.add(vehiclesScroll);
        
        return panel;
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Controls"));
        
        panel.add(new JLabel("Fine Scheme:"));
        fineSchemeCombo = new JComboBox<>(FineScheme.values());
        fineSchemeCombo.setSelectedItem(fineDAO.getCurrentFineScheme());
        fineSchemeCombo.addActionListener(e -> updateFineScheme());
        panel.add(fineSchemeCombo);
        
        refreshButton = new JButton("Refresh Data");
        refreshButton.addActionListener(e -> refreshData());
        panel.add(refreshButton);
        
        return panel;
    }
    
    public void refreshData() {
        // Update statistics
        ParkingLot parkingLot = ParkingLot.getInstance();
        parkingLot.refreshFloors();
        
        int totalSpots = parkingLot.getTotalSpots();
        int occupiedSpots = parkingLot.getTotalOccupiedSpots();
        int availableSpots = parkingLot.getTotalAvailableSpots();
        double occupancyRate = parkingLot.getTotalOccupancy();
        double totalRevenue = paymentDAO.getTotalRevenue();
        
        totalSpotsLabel.setText("Total Spots: " + totalSpots);
        occupiedSpotsLabel.setText("Occupied: " + occupiedSpots);
        availableSpotsLabel.setText("Available: " + availableSpots);
        occupancyRateLabel.setText(String.format("Occupancy: %.1f%%", occupancyRate));
        totalRevenueLabel.setText(String.format("Total Revenue: RM %.2f", totalRevenue));
        
        // Update spots table
        spotsTableModel.setRowCount(0);
        List<ParkingSpot> allSpots = spotDAO.getAllSpots();
        for (ParkingSpot spot : allSpots) {
            spotsTableModel.addRow(new Object[]{
                spot.getSpotId(),
                "Floor " + spot.getFloorNumber(),
                spot.getSpotType(),
                String.format("RM %.2f", spot.getHourlyRate()),
                spot.getStatus()
            });
        }
        
        // Update vehicles table
        vehiclesTableModel.setRowCount(0);
        List<Vehicle> parkedVehicles = vehicleDAO.getAllParkedVehicles();
        for (Vehicle vehicle : parkedVehicles) {
            vehiclesTableModel.addRow(new Object[]{
                vehicle.getLicensePlate(),
                vehicle.getVehicleType(),
                vehicle.getSpotId(),
                vehicle.getEntryTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            });
        }
    }
    
    private void updateFineScheme() {
        FineScheme selectedScheme = (FineScheme) fineSchemeCombo.getSelectedItem();
        
        if (fineDAO.setCurrentFineScheme(selectedScheme)) {
            JOptionPane.showMessageDialog(this, 
                "Fine scheme updated to: " + selectedScheme + "\n(Applies to future entries only)",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, 
                "Failed to update fine scheme!",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
