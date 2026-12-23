package campusparking.strategy;

import campusparking.model.Driver;
import campusparking.model.DriverCategory;
import campusparking.model.ParkingSpace;
import campusparking.model.SpaceCategory;

public class StaffPriorityPolicy implements ParkingPolicyStrategy {
    @Override
    public String getPolicyName() {
        return "StaffPriorityPolicy";
    }

    @Override
    public boolean isEligible(Driver driver, ParkingSpace space) {
        return driver.getCategory() == DriverCategory.STAFF
                && (space.getCategory() == SpaceCategory.STANDARD
                || space.getCategory() == SpaceCategory.PRIORITY);
    }

    @Override
    public double calculateFee(Driver driver, ParkingSpace space, int durationHours) {
        return 0.0;
    }
}
