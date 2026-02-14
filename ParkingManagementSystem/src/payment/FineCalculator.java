package payment;

/**
 * FineCalculator - Strategy Pattern (Alternative design pattern)
 * Encapsulates different fine calculation algorithms
 */
public class FineCalculator {
    
    /**
     * Calculate fine based on the selected scheme
     * @param hours Total hours parked
     * @param scheme Fine scheme to use
     * @return Fine amount
     */
    public static double calculateFine(long hours, FineScheme scheme) {
        if (hours <= 24) {
            return 0.0; // No fine if parked <= 24 hours
        }
        
        switch (scheme) {
            case FIXED:
                return calculateFixedFine(hours);
            case PROGRESSIVE:
                return calculateProgressiveFine(hours);
            case HOURLY:
                return calculateHourlyFine(hours);
            default:
                return 0.0;
        }
    }
    
    /**
     * Fixed Fine Scheme: RM 50 flat fine for overstaying
     */
    private static double calculateFixedFine(long hours) {
        return 50.0;
    }
    
    /**
     * Progressive Fine Scheme:
     * - First 24 hours: RM 50
     * - Hours 24-48: Additional RM 100
     * - Hours 48-72: Additional RM 150
     * - Above 72 hours: Additional RM 200
     */
    private static double calculateProgressiveFine(long hours) {
        double fine = 50.0; // Base fine for exceeding 24 hours
        
        if (hours > 24 && hours <= 48) {
            fine += 100.0;
        } else if (hours > 48 && hours <= 72) {
            fine += 100.0 + 150.0;
        } else if (hours > 72) {
            fine += 100.0 + 150.0 + 200.0;
        }
        
        return fine;
    }
    
    /**
     * Hourly Fine Scheme: RM 20 per hour for overstaying
     */
    private static double calculateHourlyFine(long hours) {
        long overstayHours = hours - 24;
        return overstayHours * 20.0;
    }
    
    /**
     * Get description of the fine reason
     */
    public static String getFineReason(long hours, FineScheme scheme) {
        return String.format("Overstaying (%d hours) - %s Scheme", hours, scheme);
    }
}
