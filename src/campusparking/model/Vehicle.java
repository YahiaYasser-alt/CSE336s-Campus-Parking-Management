package campusparking.model;

public class Vehicle {
    private final String plateNumber;
    private final String vehicleType;

    public Vehicle(String plateNumber, String vehicleType) {
        if (plateNumber == null || plateNumber.isBlank()) {
            throw new IllegalArgumentException("Plate number cannot be empty.");
        }
        if (vehicleType == null || vehicleType.isBlank()) {
            throw new IllegalArgumentException("Vehicle type cannot be empty.");
        }
        this.plateNumber = plateNumber.trim().toUpperCase();
        this.vehicleType = vehicleType.trim();
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    @Override
    public String toString() {
        return vehicleType + " [" + plateNumber + "]";
    }
}
