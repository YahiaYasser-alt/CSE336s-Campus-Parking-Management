package campusparking.model;

public class ParkingSpace {
    private final String spaceId;
    private final String zone;
    private final SpaceCategory category;
    private boolean available;

    public ParkingSpace(String spaceId, String zone, SpaceCategory category) {
        if (spaceId == null || spaceId.isBlank()) {
            throw new IllegalArgumentException("Space ID cannot be empty.");
        }
        if (zone == null || zone.isBlank()) {
            throw new IllegalArgumentException("Parking zone cannot be empty.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Space category is required.");
        }
        this.spaceId = spaceId.trim();
        this.zone = zone.trim();
        this.category = category;
        this.available = true;
    }

    public String getSpaceId() {
        return spaceId;
    }

    public String getZone() {
        return zone;
    }

    public SpaceCategory getCategory() {
        return category;
    }

    public boolean isAvailable() {
        return available;
    }

    public void markOccupied() {
        this.available = false;
    }

    public void markAvailable() {
        this.available = true;
    }

    @Override
    public String toString() {
        return String.format("%s [Zone %s | %s | %s]",
                spaceId, zone, category, available ? "AVAILABLE" : "OCCUPIED");
    }
}
