package campusparking.facade;

import campusparking.model.Driver;

import java.util.ArrayList;
import java.util.List;

public class DriverRegistry {
    private final List<Driver> drivers = new ArrayList<>();

    public void register(Driver driver) {
        if (driver == null || driver.getDriverId() == null || driver.getDriverId().trim().isEmpty()) {
            throw new IllegalArgumentException("Driver and driver ID cannot be empty");
        }
        for (Driver existing : drivers) {
            if (existing.getDriverId().equals(driver.getDriverId())) {
                throw new IllegalArgumentException("Driver ID already registered: " + driver.getDriverId());
            }
        }
        drivers.add(driver);
    }

    public Driver findById(String driverId) {
        if (driverId == null || driverId.trim().isEmpty()) {
            throw new IllegalArgumentException("Driver ID cannot be empty");
        }
        String id = driverId.trim();
        for (Driver driver : drivers) {
            if (driver.getDriverId().equals(id)) {
                return driver;
            }
        }
        throw new IllegalArgumentException("Unknown driver ID: " + driverId);
    }

    public List<Driver> getAllDrivers() {
        return new ArrayList<>(drivers);
    }
}
