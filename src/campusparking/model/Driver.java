package campusparking.model;

public class Driver {
    private final String driverId;
    private final String name;
    private final DriverCategory category;
    private final Vehicle vehicle;

    public Driver(String driverId, String name, DriverCategory category, Vehicle vehicle) {
        this.driverId = driverId;
        this.name = name;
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
        return name + " (" + driverId + ", " + category + ", " + vehicle + ")";
    }
}
