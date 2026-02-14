package payment;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class FeeCalculator {
    
    /**
     * Calculate parking duration in hours (rounded up)
     */
    public static long calculateDuration(LocalDateTime entryTime, LocalDateTime exitTime) {
        long minutes = ChronoUnit.MINUTES.between(entryTime, exitTime);
        // Ceiling rounding - always round UP to nearest hour
        return (long) Math.ceil(minutes / 60.0);
    }
    
    /**
     * Calculate parking fee
     */
    public static double calculateParkingFee(long hours, double hourlyRate) {
        return hours * hourlyRate;
    }
}
