package campusparking.strategy;

import campusparking.model.Driver;
import campusparking.model.DriverCategory;
import campusparking.model.ParkingSpace;
import campusparking.model.SpaceCategory;

public class StaffPriorityPolicy implements ParkingPolicyStrategy {
    private static final double SUBSIDIZED_PERMIT_FEE = 0.00;

    @Override
    public boolean isEligible(Driver driver, ParkingSpace space) {
        return driver.getCategory() == DriverCategory.STAFF
                && (space.getCategory() == SpaceCategory.STANDARD
                || space.getCategory() == SpaceCategory.PRIORITY);
    }

    @Override
    public double calculateFee(Driver driver, ParkingSpace space, int durationHours) {
        if (durationHours <= 0) {
            throw new IllegalArgumentException("Duration must be positive.");
        }
        return SUBSIDIZED_PERMIT_FEE;
    }
}
