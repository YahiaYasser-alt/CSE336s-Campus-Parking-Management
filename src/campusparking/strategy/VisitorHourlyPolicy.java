package campusparking.strategy;

import campusparking.model.Driver;
import campusparking.model.DriverCategory;
import campusparking.model.ParkingSpace;
import campusparking.model.SpaceCategory;
import campusparking.support.ParkingConfiguration;

public class VisitorHourlyPolicy implements ParkingPolicyStrategy {
    @Override
    public String getPolicyName() {
        return "VisitorHourlyPolicy";
    }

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
        return 4.5 * durationHours;
    }
}
