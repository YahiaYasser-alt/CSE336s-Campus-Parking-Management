package campusparking.strategy;

import campusparking.model.Driver;
import campusparking.model.DriverCategory;
import campusparking.model.ParkingSpace;
import campusparking.model.SpaceCategory;

public class AccessiblePermitPolicy implements ParkingPolicyStrategy {
    @Override
    public boolean isEligible(Driver driver, ParkingSpace space) {
        return driver.getCategory() == DriverCategory.ACCESSIBLE
                && (space.getCategory() == SpaceCategory.ACCESSIBLE
                || space.getCategory() == SpaceCategory.STANDARD);
    }

    @Override
    public double calculateFee(Driver driver, ParkingSpace space, int durationHours) {
        if (durationHours <= 0) {
            throw new IllegalArgumentException("Duration must be positive.");
        }
        return 0.00;
    }
}
