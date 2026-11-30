package campusparking.support;

import campusparking.model.ParkingSpace;
import campusparking.model.SpaceCategory;

public final class SpaceFactory {
    private SpaceFactory() {
    }

    public static ParkingSpace createSpace(String id, String zone, SpaceCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Space category must not be null.");
        }
        return new ParkingSpace(id, zone, category);
    }
}
