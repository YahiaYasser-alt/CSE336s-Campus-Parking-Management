package campusparking.model;

public class Driver {
    private final String driverId;
    private final String name;
    private final DriverCategory category;
    private final Vehicle vehicle;

    public Driver(String driverId, String name, DriverCategory category, Vehicle vehicle) {
        if (driverId == null || driverId.isBlank()) {
            throw new IllegalArgumentException("Driver ID cannot be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Driver name cannot be empty.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Driver category is required.");
        }
        if (vehicle == null) {
            throw new IllegalArgumentException("Driver vehicle is required.");
        }
        this.driverId = driverId.trim();
        this.name = name.trim();
        this.category = category;
        this.vehicle = vehicle;
    }

    public String getDriverId() {
        return driverId;
    }

    public String getName() {
        return name;
    }

    public DriverCategory getCategory() {
        return category;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    @Override
    public String toString() {
        return String.format("%s (%s, %s, %s)", name, driverId, category, vehicle);
    }
}
