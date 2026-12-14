package wagon.api;

/** Возможности пассажирского вагона. */
public interface PassengerCarrier extends Loadable<Integer> {
    int getPassengerCount();

    int getFreeSeats();

    void assignConductor(String name);

    String getConductor();

    void setAirConditioning(boolean enabled);

    boolean isAirConditioningOn();
}
