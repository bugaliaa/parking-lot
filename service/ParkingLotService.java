package service;

import enums.SpotStatus;
import enums.VehicleType;
import model.Spot;

import java.util.Deque;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

public class ParkingLotService {
    private final Map<VehicleType, Deque<Spot>> parkingLot;
    private final Map<Integer, Integer> nextIdPerFloor;

    public ParkingLotService() {
        this.parkingLot = new ConcurrentHashMap<>();
        this.nextIdPerFloor = new ConcurrentHashMap<>();
    }

    public void addParkingSpots(int floor, VehicleType vehicleType, int numberOfSpots) {
        for (int i = 0; i < numberOfSpots; i++) {
            int spotId = nextIdPerFloor.merge(floor, 1, Integer::sum);
            Spot newSpot = new Spot(spotId, floor, SpotStatus.AVAILABLE, vehicleType);
            parkingLot.computeIfAbsent(vehicleType, k -> new ConcurrentLinkedDeque<>()).offer(newSpot);
        }
    }

    public Optional<Spot> poll(VehicleType vehicleType) {
        Deque<Spot> spotsForVehicleType = parkingLot.get(vehicleType);
        return (spotsForVehicleType == null) ? Optional.empty() : Optional.ofNullable(spotsForVehicleType.poll());
    }

    public void offer(Spot spot) {
        parkingLot.computeIfAbsent(spot.getVehicleType(), k -> new ConcurrentLinkedDeque<>()).offer(spot);
    }

}
