package service;

import enums.SpotStatus;
import enums.VehicleType;
import model.Spot;

import java.util.Objects;
import java.util.Optional;

public class SpotAllocatorService {

    private final ParkingLotService parkingLotService;

    public SpotAllocatorService(ParkingLotService parkingLotService) {
        this.parkingLotService = Objects.requireNonNull(parkingLotService);
    }

    public Optional<Spot> allocate(VehicleType vehicleType) {
        return parkingLotService.poll(vehicleType).map(spot -> {
            spot.setStatus(SpotStatus.OCCUPIED);
            return spot;
        });
    }

    public void release(Spot spot) {
        spot.setStatus(SpotStatus.AVAILABLE);
        parkingLotService.offer(spot);
    }
}
