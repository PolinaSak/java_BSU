package wagon.entity;

import wagon.api.PassengerCarrier;
import wagon.model.WagonStatus;

public class PassengerWagon extends Wagon implements PassengerCarrier {

    /** Средняя масса пассажира с багажом, т. */
    private static final double PASSENGER_WEIGHT = 0.1;

    private final int seats;
    private int passengerCount;
    private String conductor;
    private boolean airConditioningOn;

    public PassengerWagon(String registrationNumber, String owner,
                          double curbWeight, int seats) {
        super(registrationNumber, owner, curbWeight);
        require(seats > 0, "Количество мест должно быть положительным");
        this.seats = seats;
    }

    @Override
    public void load(Integer count) {
        require(count != null && count > 0, "Количество пассажиров должно быть положительным");
        require(count <= getFreeSeats(), "Недостаточно свободных мест");
        beginOperation(WagonStatus.LOADING);
        passengerCount += count;
        logger.info("Вагон {}: посадка {} чел.", getRegistrationNumber(), count);
    }

    @Override
    public void unload(Integer count) {
        require(count != null && count > 0, "Количество пассажиров должно быть положительным");
        require(count <= passengerCount, "В вагоне нет столько пассажиров");
        beginOperation(WagonStatus.UNLOADING);
        passengerCount -= count;
        logger.info("Вагон {}: высадка {} чел.", getRegistrationNumber(), count);
    }

    @Override
    public int getPassengerCount() {
        return passengerCount;
    }

    @Override
    public int getFreeSeats() {
        return seats - passengerCount;
    }

    @Override
    public void assignConductor(String name) {
        conductor = requireText(name, "Проводник");
        logger.info("Вагон {}: проводник {}", getRegistrationNumber(), name);
    }

    @Override
    public String getConductor() {
        return conductor;
    }

    @Override
    public void setAirConditioning(boolean enabled) {
        airConditioningOn = enabled;
        logger.info("Вагон {}: кондиционер {}", getRegistrationNumber(),
                enabled ? "включён" : "выключен");
    }

    @Override
    public boolean isAirConditioningOn() {
        return airConditioningOn;
    }

    @Override
    public boolean isEmpty() {
        return passengerCount == 0;
    }

    @Override
    public double getGrossWeight() {
        return getCurbWeight() + passengerCount * PASSENGER_WEIGHT;
    }

    @Override
    protected void checkBeforeDispatch() {
        require(conductor != null, "Не назначен проводник");
    }
}
