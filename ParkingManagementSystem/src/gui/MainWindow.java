package gui;

import javax.swing.*;
import java.awt.*;

/**
 * Main application window for the Parking Management System
 */
public class MainWindow extends JFrame {
    private JTabbedPane tabbedPane;
    private EntryExitPanel entryExitPanel;
    private AdminPanel adminPanel;
    private ReportsPanel reportsPanel;
    
    public MainWindow() {
        setTitle("University Parking Management System");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Create menu bar
        createMenuBar();
        
        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        
        // Create panels
        entryExitPanel = new EntryExitPanel();
        adminPanel = new AdminPanel();
        reportsPanel = new ReportsPanel();
        
        // Add tabs
        tabbedPane.addTab("Entry / Exit", null, entryExitPanel, "Park and exit vehicles");
        tabbedPane.addTab("Admin", null, adminPanel, "Administrative controls");
        tabbedPane.addTab("Reports", null, reportsPanel, "View reports and statistics");
        
        // Add change listener to refresh data when switching tabs
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            if (selectedIndex == 1) { // Admin panel
                adminPanel.refreshData();
            } else if (selectedIndex == 2) { // Reports panel
                reportsPanel.refreshAllReports();
            }
        });
        
        add(tabbedPane);
        
        setVisible(true);
    }
    
    private JLabel createIconLabel(String icon) {
        JLabel label = new JLabel(icon);
        label.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        return label;
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem refreshItem = new JMenuItem("Refresh All");
        refreshItem.addActionListener(e -> refreshAll());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(refreshItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // Help menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void refreshAll() {
        adminPanel.refreshData();
        reportsPanel.refreshAllReports();
        JOptionPane.showMessageDialog(this, "All data refreshed!", "Success", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showAboutDialog() {
        String message = "University Parking Management System\n\n" +
                        "Version 1.0\n\n" +
                        "A comprehensive parking lot management solution\n" +
                        "with entry/exit tracking, payment processing,\n" +
                        "and fine management.\n\n" +
                        "Design Pattern: Singleton (ParkingLot)\n" +
                        "Additional Pattern: Strategy (FineCalculator)";
        
        JOptionPane.showMessageDialog(this, message, "About", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    public static void main(String[] args) {
        // Set Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Run on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new MainWindow());
    }
}
