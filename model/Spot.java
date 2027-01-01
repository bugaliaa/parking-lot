package model;

import enums.SpotStatus;
import enums.VehicleType;

public class Spot {
    private int id;
    private int floorNo;
    private SpotStatus status;
    private VehicleType vehicleType;

    public Spot(int id, int floorNo, SpotStatus status, VehicleType vehicleType) {
        this.id = id;
        this.floorNo = floorNo;
        this.status = status;
        this.vehicleType = vehicleType;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    public SpotStatus getStatus() {
        return status;
    }

    public void setStatus(SpotStatus status) {
        this.status = status;
    }

    public int getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(int floorNo) {
        this.floorNo = floorNo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
