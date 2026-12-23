package campusparking.model;

public class ParkingSpace {
    private final String spaceId;
    private final String zone;
    private final SpaceCategory category;
    private boolean available;

    public ParkingSpace(String spaceId, String zone, SpaceCategory category) {
        this.spaceId = spaceId;
        this.zone = zone;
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
        return spaceId + " [Zone " + zone + " | " + category + " | " + (available ? "AVAILABLE" : "OCCUPIED") + "]";
    }
}
