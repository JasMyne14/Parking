package payment;

import java.time.LocalDateTime;

public class Fine {
    private int fineId;
    private String licensePlate;
    private double amount;
    private String reason;
    private boolean isPaid;
    private LocalDateTime createdDate;
    private LocalDateTime paidDate;
    
    public Fine() {
    }
    
    public Fine(String licensePlate, double amount, String reason) {
        this.licensePlate = licensePlate;
        this.amount = amount;
        this.reason = reason;
        this.isPaid = false;
        this.createdDate = LocalDateTime.now();
    }
    
    public void markAsPaid() {
        this.isPaid = true;
        this.paidDate = LocalDateTime.now();
    }
    
    // Getters and Setters
    public int getFineId() {
        return fineId;
    }
    
    public void setFineId(int fineId) {
        this.fineId = fineId;
    }
    
    public String getLicensePlate() {
        return licensePlate;
    }
    
    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    public boolean isPaid() {
        return isPaid;
    }
    
    public void setPaid(boolean paid) {
        isPaid = paid;
    }
    
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }
    
    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }
    
    public LocalDateTime getPaidDate() {
        return paidDate;
    }
    
    public void setPaidDate(LocalDateTime paidDate) {
        this.paidDate = paidDate;
    }
    
    @Override
    public String toString() {
        return "Fine{" +
               "fineId=" + fineId +
               ", licensePlate='" + licensePlate + '\'' +
               ", amount=" + amount +
               ", reason='" + reason + '\'' +
               ", isPaid=" + isPaid +
               '}';
    }
}
