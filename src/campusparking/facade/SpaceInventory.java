package campusparking.facade;

import campusparking.model.ParkingSpace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SpaceInventory {
    private final Map<String, ParkingSpace> spaces = new LinkedHashMap<>();

    public void addSpace(ParkingSpace space) {
        if (space == null) {
            throw new IllegalArgumentException("Parking space cannot be null.");
        }
        if (spaces.containsKey(space.getSpaceId())) {
            throw new IllegalArgumentException("Parking space ID already exists: " + space.getSpaceId());
        }
        spaces.put(space.getSpaceId(), space);
    }

    public ParkingSpace findById(String spaceId) {
        if (spaceId == null || spaceId.isBlank()) {
            throw new IllegalArgumentException("Space ID cannot be empty.");
        }
        ParkingSpace space = spaces.get(spaceId.trim());
        if (space == null) {
            throw new IllegalArgumentException("Unknown parking space ID: " + spaceId);
        }
        return space;
    }

    public List<ParkingSpace> getAvailableSpaces() {
        List<ParkingSpace> available = new ArrayList<>();
        for (ParkingSpace space : spaces.values()) {
            if (space.isAvailable()) {
                available.add(space);
            }
        }
        return Collections.unmodifiableList(available);
    }

    public List<ParkingSpace> getAllSpaces() {
        return Collections.unmodifiableList(new ArrayList<>(spaces.values()));
    }

    public int countAvailableSpaces() {
        int count = 0;
        for (ParkingSpace space : spaces.values()) {
            if (space.isAvailable()) {
                count++;
            }
        }
        return count;
    }

    public int countTotalSpaces() {
        return spaces.size();
    }
}
