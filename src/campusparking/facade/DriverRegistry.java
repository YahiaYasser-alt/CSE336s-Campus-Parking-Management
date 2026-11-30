package campusparking.facade;

import campusparking.model.Driver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DriverRegistry {
    private final Map<String, Driver> drivers = new LinkedHashMap<>();

    public void register(Driver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("Driver cannot be null.");
        }
        if (drivers.containsKey(driver.getDriverId())) {
            throw new IllegalArgumentException("Driver ID already registered: " + driver.getDriverId());
        }
        drivers.put(driver.getDriverId(), driver);
    }

    public Driver findById(String driverId) {
        if (driverId == null || driverId.isBlank()) {
            throw new IllegalArgumentException("Driver ID cannot be empty.");
        }
        Driver driver = drivers.get(driverId.trim());
        if (driver == null) {
            throw new IllegalArgumentException("Unknown driver ID: " + driverId);
        }
        return driver;
    }

    public List<Driver> getAllDrivers() {
        return Collections.unmodifiableList(new ArrayList<>(drivers.values()));
    }
}
