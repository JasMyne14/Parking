package vehicles;

import models.*;

public class Car extends Vehicle {
    
    public Car(String licensePlate) {
        super(licensePlate, VehicleType.CAR);
    }
    
    @Override
    public boolean canParkIn(SpotType spotType) {
        // Cars can park in COMPACT or REGULAR spots
        return spotType == SpotType.COMPACT || spotType == SpotType.REGULAR;
    }
}
