package vehicles;

import models.*;

public class HandicappedVehicle extends Vehicle {
    
    public HandicappedVehicle(String licensePlate) {
        super(licensePlate, VehicleType.HANDICAPPED);
    }
    
    @Override
    public boolean canParkIn(SpotType spotType) {
        // Handicapped vehicles can park in any spot type
        return true;
    }
    
    /**
     * Special pricing: RM 2/hour if parked in HANDICAPPED spot,
     * regular rate otherwise
     */
    public double getHourlyRate(SpotType spotType) {
        if (spotType == SpotType.HANDICAPPED) {
            return 2.00; // Discounted rate
        }
        return spotType.getHourlyRate(); // Regular rate
    }
}
