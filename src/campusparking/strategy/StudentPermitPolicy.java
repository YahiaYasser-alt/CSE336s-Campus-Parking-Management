package campusparking.strategy;

import campusparking.model.Driver;
import campusparking.model.DriverCategory;
import campusparking.model.ParkingSpace;
import campusparking.model.SpaceCategory;

public class StudentPermitPolicy implements ParkingPolicyStrategy {
    private static final double FLAT_SESSION_RATE = 2.00;

    @Override
    public boolean isEligible(Driver driver, ParkingSpace space) {
        return driver.getCategory() == DriverCategory.STUDENT
                && space.getCategory() == SpaceCategory.STANDARD;
    }

    @Override
    public double calculateFee(Driver driver, ParkingSpace space, int durationHours) {
        if (durationHours <= 0) {
            throw new IllegalArgumentException("Duration must be positive.");
        }
        return FLAT_SESSION_RATE;
    }
}
