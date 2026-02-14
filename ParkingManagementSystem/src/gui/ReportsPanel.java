package gui;

import models.*;
import vehicles.*;
import payment.*;
import database.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ReportsPanel extends JPanel {
    private JTable vehiclesTable;
    private DefaultTableModel vehiclesTableModel;
    private JTable finesTable;
    private DefaultTableModel finesTableModel;
    private JTextArea revenueTextArea;
    private JButton refreshButton;
    
    private VehicleDAO vehicleDAO;
    private FineDAO fineDAO;
    private PaymentDAO paymentDAO;
    
    public ReportsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Initialize DAOs
        vehicleDAO = new VehicleDAO();
        fineDAO = new FineDAO();
        paymentDAO = new PaymentDAO();
        
        // Create tabbed pane for different reports
        JTabbedPane tabbedPane = new JTabbedPane();
        
        tabbedPane.addTab("Current Vehicles", createCurrentVehiclesPanel());
        tabbedPane.addTab("Revenue Report", createRevenuePanel());
        tabbedPane.addTab("Outstanding Fines", createFinesPanel());
        
        // Refresh button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        refreshButton = new JButton("Refresh Reports");
        refreshButton.addActionListener(e -> refreshAllReports());
        bottomPanel.add(refreshButton);
        
        add(tabbedPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Initial load
        refreshAllReports();
    }
    
    private JPanel createCurrentVehiclesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"License Plate", "Vehicle Type", "Spot ID", "Entry Time", "Hours Parked"};
        vehiclesTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        vehiclesTable = new JTable(vehiclesTableModel);
        JScrollPane scrollPane = new JScrollPane(vehiclesTable);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createRevenuePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        revenueTextArea = new JTextArea(20, 40);
        revenueTextArea.setEditable(false);
        revenueTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(revenueTextArea);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createFinesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Fine ID", "License Plate", "Amount (RM)", "Reason", "Created Date"};
        finesTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        finesTable = new JTable(finesTableModel);
        JScrollPane scrollPane = new JScrollPane(finesTable);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    public void refreshAllReports() {
        refreshCurrentVehicles();
        refreshRevenueReport();
        refreshFinesReport();
    }
    
    private void refreshCurrentVehicles() {
        vehiclesTableModel.setRowCount(0);
        
        List<Vehicle> parkedVehicles = vehicleDAO.getAllParkedVehicles();
        
        for (Vehicle vehicle : parkedVehicles) {
            if (vehicle.getEntryTime() != null) {
                long hoursParked = payment.FeeCalculator.calculateDuration(
                    vehicle.getEntryTime(), 
                    java.time.LocalDateTime.now()
                );
                
                vehiclesTableModel.addRow(new Object[]{
                    vehicle.getLicensePlate(),
                    vehicle.getVehicleType(),
                    vehicle.getSpotId(),
                    vehicle.getEntryTime().format(
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    hoursParked + " hour(s)"
                });
            }
        }
    }
    
    private void refreshRevenueReport() {
        double totalRevenue = paymentDAO.getTotalRevenue();
        double parkingFees = paymentDAO.getTotalParkingFees();
        double fineRevenue = paymentDAO.getTotalFineRevenue();
        
        ParkingLot parkingLot = ParkingLot.getInstance();
        parkingLot.refreshFloors();
        
        int totalSpots = parkingLot.getTotalSpots();
        int occupiedSpots = parkingLot.getTotalOccupiedSpots();
        double occupancyRate = parkingLot.getTotalOccupancy();
        
        StringBuilder report = new StringBuilder();
        report.append("=================================================\n");
        report.append("           PARKING LOT REVENUE REPORT\n");
        report.append("=================================================\n\n");
        
        report.append("OCCUPANCY STATISTICS\n");
        report.append("-------------------------------------------------\n");
        report.append(String.format("Total Parking Spots:     %d\n", totalSpots));
        report.append(String.format("Currently Occupied:      %d\n", occupiedSpots));
        report.append(String.format("Currently Available:     %d\n", totalSpots - occupiedSpots));
        report.append(String.format("Occupancy Rate:          %.1f%%\n\n", occupancyRate));
        
        report.append("REVENUE BREAKDOWN\n");
        report.append("-------------------------------------------------\n");
        report.append(String.format("Parking Fees Collected:  RM %.2f\n", parkingFees));
        report.append(String.format("Fine Revenue Collected:  RM %.2f\n", fineRevenue));
        report.append("-------------------------------------------------\n");
        report.append(String.format("TOTAL REVENUE:           RM %.2f\n\n", totalRevenue));
        
        report.append("FINE INFORMATION\n");
        report.append("-------------------------------------------------\n");
        List<Fine> unpaidFines = fineDAO.getAllUnpaidFines();
        double unpaidAmount = unpaidFines.stream().mapToDouble(Fine::getAmount).sum();
        report.append(String.format("Outstanding Fines Count: %d\n", unpaidFines.size()));
        report.append(String.format("Outstanding Fines Total: RM %.2f\n", unpaidAmount));
        
        report.append("\n=================================================\n");
        
        revenueTextArea.setText(report.toString());
    }
    
    private void refreshFinesReport() {
        finesTableModel.setRowCount(0);
        
        List<Fine> unpaidFines = fineDAO.getAllUnpaidFines();
        
        for (Fine fine : unpaidFines) {
            finesTableModel.addRow(new Object[]{
                fine.getFineId(),
                fine.getLicensePlate(),
                String.format("%.2f", fine.getAmount()),
                fine.getReason(),
                fine.getCreatedDate().format(
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            });
        }
    }
}
