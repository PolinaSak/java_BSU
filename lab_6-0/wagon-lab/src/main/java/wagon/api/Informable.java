package wagon.api;

import wagon.model.WagonStatus;

/** Получение и изменение информации о вагоне. */
public interface Informable {
    String getRegistrationNumber();

    void setRegistrationNumber(String registrationNumber);

    String getDestination();

    void setDestination(String destination);

    String getOwner();

    void setOwner(String owner);

    WagonStatus getStatus();

    void setStatus(WagonStatus status);

    /** Снаряжённая масса: вагон без груза и пассажиров, т. */
    double getCurbWeight();
}
