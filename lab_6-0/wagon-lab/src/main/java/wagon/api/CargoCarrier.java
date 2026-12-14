package wagon.api;

import wagon.model.Cargo;

/** Возможности грузового вагона. */
public interface CargoCarrier extends Loadable<Cargo> {
    boolean hasFragileCargo();

    boolean hasValuableCargo();

    double getFreeCapacity();

    void seal();

    void unseal();

    boolean isSealed();
}
