package vehicles;

import models.*;

public class Motorcycle extends Vehicle {
    
    public Motorcycle(String licensePlate) {
        super(licensePlate, VehicleType.MOTORCYCLE);
    }
    
    @Override
    public boolean canParkIn(SpotType spotType) {
        // Motorcycles can only park in COMPACT spots
        return spotType == SpotType.COMPACT;
    }
}
