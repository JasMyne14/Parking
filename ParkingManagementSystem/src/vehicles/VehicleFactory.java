package vehicles;

import models.VehicleType;

/**
 * Factory pattern for creating vehicles
 */
public class VehicleFactory {
    
    public static Vehicle createVehicle(VehicleType type, String licensePlate) {
        switch (type) {
            case MOTORCYCLE:
                return new Motorcycle(licensePlate);
            case CAR:
                return new Car(licensePlate);
            case SUV:
                return new SUV(licensePlate);
            case HANDICAPPED:
                return new HandicappedVehicle(licensePlate);
            default:
                throw new IllegalArgumentException("Unknown vehicle type: " + type);
        }
    }
}
