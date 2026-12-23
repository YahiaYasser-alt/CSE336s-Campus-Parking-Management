package campusparking.facade;

import campusparking.model.ParkingSpace;

import java.util.ArrayList;
import java.util.List;

public class SpaceInventory {
    private final List<ParkingSpace> spaces = new ArrayList<>();

    public void addSpace(ParkingSpace space) {
        if (space == null || space.getSpaceId() == null || space.getSpaceId().trim().isEmpty()) {
            throw new IllegalArgumentException("Parking space and space ID cannot be empty");
        }
        for (ParkingSpace existing : spaces) {
            if (existing.getSpaceId().equals(space.getSpaceId())) {
                throw new IllegalArgumentException("Parking space ID already exists: " + space.getSpaceId());
            }
        }
        spaces.add(space);
    }

    public ParkingSpace findById(String spaceId) {
        if (spaceId == null || spaceId.trim().isEmpty()) {
            throw new IllegalArgumentException("Space ID cannot be empty");
        }
        String id = spaceId.trim();
        for (ParkingSpace space : spaces) {
            if (space.getSpaceId().equals(id)) {
                return space;
            }
        }
        throw new IllegalArgumentException("Unknown parking space ID: " + spaceId);
    }

    public List<ParkingSpace> getAvailableSpaces() {
        List<ParkingSpace> available = new ArrayList<>();
        for (ParkingSpace space : spaces) {
            if (space.isAvailable()) {
                available.add(space);
            }
        }
        return available;
    }

    public List<ParkingSpace> getAllSpaces() {
        return new ArrayList<>(spaces);
    }

    public int countAvailableSpaces() {
        int count = 0;
        for (ParkingSpace space : spaces) {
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
