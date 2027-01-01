package exception;

import enums.VehicleType;

public class ParkingFullException extends RuntimeException {
    private final VehicleType vehicleType;

    public ParkingFullException(VehicleType vehicleType) {
        super("No available parking spots for " + vehicleType);
        this.vehicleType = vehicleType;
    }
}
