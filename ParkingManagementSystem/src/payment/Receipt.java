package payment;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Receipt {
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private long durationHours;
    private double parkingFee;
    private double fineAmount;
    private double totalAmount;
    private PaymentMethod paymentMethod;
    private String licensePlate;
    private String spotId;
    
    public Receipt(LocalDateTime entryTime, LocalDateTime exitTime, long duration,
                   double parkingFee, double fineAmount, PaymentMethod method,
                   String licensePlate, String spotId) {
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.durationHours = duration;
        this.parkingFee = parkingFee;
        this.fineAmount = fineAmount;
        this.totalAmount = parkingFee + fineAmount;
        this.paymentMethod = method;
        this.licensePlate = licensePlate;
        this.spotId = spotId;
    }
    
    public String getFormattedReceipt() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        StringBuilder receipt = new StringBuilder();
        receipt.append("=================================\n");
        receipt.append("      PARKING RECEIPT\n");
        receipt.append("=================================\n");
        receipt.append("License Plate: ").append(licensePlate).append("\n");
        receipt.append("Parking Spot: ").append(spotId).append("\n");
        receipt.append("---------------------------------\n");
        receipt.append("Entry Time: ").append(entryTime.format(formatter)).append("\n");
        receipt.append("Exit Time:  ").append(exitTime.format(formatter)).append("\n");
        receipt.append("Duration: ").append(durationHours).append(" hour(s)\n");
        receipt.append("---------------------------------\n");
        receipt.append(String.format("Parking Fee: RM %.2f\n", parkingFee));
        
        if (fineAmount > 0) {
            receipt.append(String.format("Fine Amount: RM %.2f\n", fineAmount));
        }
        
        receipt.append("---------------------------------\n");
        receipt.append(String.format("TOTAL PAID:  RM %.2f\n", totalAmount));
        receipt.append("Payment Method: ").append(paymentMethod).append("\n");
        receipt.append("=================================\n");
        receipt.append("   Thank you for parking!\n");
        receipt.append("=================================");
        
        return receipt.toString();
    }
    
    // Getters
    public LocalDateTime getEntryTime() {
        return entryTime;
    }
    
    public LocalDateTime getExitTime() {
        return exitTime;
    }
    
    public long getDurationHours() {
        return durationHours;
    }
    
    public double getParkingFee() {
        return parkingFee;
    }
    
    public double getFineAmount() {
        return fineAmount;
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
    
    public String getLicensePlate() {
        return licensePlate;
    }
    
    public String getSpotId() {
        return spotId;
    }
}
