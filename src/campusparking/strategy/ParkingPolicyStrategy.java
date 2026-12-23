package campusparking.strategy;

import campusparking.model.Driver;
import campusparking.model.ParkingSpace;

public interface ParkingPolicyStrategy {
    String getPolicyName();
    boolean isEligible(Driver driver, ParkingSpace space);
    double calculateFee(Driver driver, ParkingSpace space, int durationHours);
}
