package campusparking.state;

public interface ReservationState {
    void complete();
    void cancel();
    String getStatusName();
}
