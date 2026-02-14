package vehicles;

import models.*;

public class SUV extends Vehicle {
    
    public SUV(String licensePlate) {
        super(licensePlate, VehicleType.SUV);
    }
    
    @Override
    public boolean canParkIn(SpotType spotType) {
        // SUVs can only park in REGULAR spots
        return spotType == SpotType.REGULAR;
    }
}
