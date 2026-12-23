package campusparking.support;

import campusparking.model.ParkingSpace;
import campusparking.model.SpaceCategory;

public class SpaceFactory {
    public static ParkingSpace createSpace(String id, String zone, SpaceCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("SpaceCategory cannot be null");
        }
        String defaultZone = switch (category) {
            case STANDARD -> "A";
            case PRIORITY -> "B";
            case VISITOR -> "C";
            case ACCESSIBLE -> "A";
        };
        String finalZone = (zone == null || zone.trim().isEmpty()) ? defaultZone : zone.trim();
        return new ParkingSpace(id, finalZone, category);
    }
}
