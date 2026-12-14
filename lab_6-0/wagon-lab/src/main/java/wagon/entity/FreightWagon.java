package wagon.entity;

import java.util.ArrayList;
import java.util.List;
import wagon.api.CargoCarrier;
import wagon.model.Cargo;
import wagon.model.WagonStatus;

public class FreightWagon extends Wagon implements CargoCarrier {

    private final double capacity;
    private final List<Cargo> cargoList = new ArrayList<>();
    private boolean sealed;

    public FreightWagon(String registrationNumber, String owner,
                        double curbWeight, double capacity) {
        super(registrationNumber, owner, curbWeight);
        require(capacity > 0, "Грузоподъёмность должна быть положительной");
        this.capacity = capacity;
    }

    @Override
    public void load(Cargo cargo) {
        require(cargo != null, "Груз не задан");
        require(!sealed, "Вагон опломбирован");
        require(cargo.weight() <= getFreeCapacity(), "Превышена грузоподъёмность");
        beginOperation(WagonStatus.LOADING);
        cargoList.add(cargo);
        logger.info("Вагон {}: загружен груз {}", getRegistrationNumber(), cargo.name());
    }

    @Override
    public void unload(Cargo cargo) {
        require(!sealed, "Вагон опломбирован");
        require(cargoList.contains(cargo), "Такого груза в вагоне нет");
        beginOperation(WagonStatus.UNLOADING);
        cargoList.remove(cargo);
        logger.info("Вагон {}: выгружен груз {}", getRegistrationNumber(), cargo.name());
    }

    @Override
    public boolean hasFragileCargo() {
        return cargoList.stream().anyMatch(Cargo::fragile);
    }

    @Override
    public boolean hasValuableCargo() {
        return cargoList.stream().anyMatch(Cargo::valuable);
    }

    @Override
    public double getFreeCapacity() {
        return capacity - getCargoWeight();
    }

    @Override
    public void seal() {
        require(getStatus() == WagonStatus.READY, "Пломбировать можно только готовый вагон");
        sealed = true;
        logger.info("Вагон {} опломбирован", getRegistrationNumber());
    }

    @Override
    public void unseal() {
        require(getStatus() != WagonStatus.IN_TRANSIT, "Нельзя снять пломбу в пути");
        sealed = false;
        logger.info("Вагон {}: пломба снята", getRegistrationNumber());
    }

    @Override
    public boolean isSealed() {
        return sealed;
    }

    @Override
    public boolean isEmpty() {
        return cargoList.isEmpty();
    }

    @Override
    public double getGrossWeight() {
        return getCurbWeight() + getCargoWeight();
    }

    @Override
    protected void checkBeforeDispatch() {
        require(!hasValuableCargo() || sealed, "Ценный груз нужно опломбировать");
    }

    private double getCargoWeight() {
        return cargoList.stream().mapToDouble(Cargo::weight).sum();
    }
}
