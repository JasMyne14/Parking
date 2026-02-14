package models;

public enum SpotType {
    COMPACT(2.00),
    REGULAR(5.00),
    HANDICAPPED(2.00),
    RESERVED(10.00);
    
    private final double hourlyRate;
    
    SpotType(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }
    
    public double getHourlyRate() {
        return hourlyRate;
    }
}
