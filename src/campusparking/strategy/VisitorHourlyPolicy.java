package campusparking.strategy;

import campusparking.model.Driver;
import campusparking.model.DriverCategory;
import campusparking.model.ParkingSpace;
import campusparking.model.SpaceCategory;
import campusparking.support.ParkingConfiguration;

public class VisitorHourlyPolicy implements ParkingPolicyStrategy {
    private static final double HOURLY_RATE = 4.50;

    @Override
    public boolean isEligible(Driver driver, ParkingSpace space) {
        if (!ParkingConfiguration.getInstance().isVisitorParkingEnabled()) {
            return false;
        }
        return driver.getCategory() == DriverCategory.VISITOR
                && (space.getCategory() == SpaceCategory.VISITOR
                || space.getCategory() == SpaceCategory.STANDARD);
    }

    @Override
    public double calculateFee(Driver driver, ParkingSpace space, int durationHours) {
        if (durationHours <= 0) {
            throw new IllegalArgumentException("Duration must be positive.");
        }
        return HOURLY_RATE * durationHours;
    }
}
