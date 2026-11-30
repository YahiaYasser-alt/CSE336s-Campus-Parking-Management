package campusparking.support;

public final class ParkingConfiguration {
    private static volatile ParkingConfiguration instance;

    private String campusName;
    private boolean visitorParkingEnabled;

    private ParkingConfiguration() {
        this.campusName = "Main University Campus";
        this.visitorParkingEnabled = true;
    }

    public static ParkingConfiguration getInstance() {
        if (instance == null) {
            synchronized (ParkingConfiguration.class) {
                if (instance == null) {
                    instance = new ParkingConfiguration();
                }
            }
        }
        return instance;
    }

    public String getCampusName() {
        return campusName;
    }

    public void setCampusName(String campusName) {
        if (campusName == null || campusName.isBlank()) {
            throw new IllegalArgumentException("Campus name cannot be empty.");
        }
        this.campusName = campusName.trim();
    }

    public boolean isVisitorParkingEnabled() {
        return visitorParkingEnabled;
    }

    public void setVisitorParkingEnabled(boolean visitorParkingEnabled) {
        this.visitorParkingEnabled = visitorParkingEnabled;
    }
}
