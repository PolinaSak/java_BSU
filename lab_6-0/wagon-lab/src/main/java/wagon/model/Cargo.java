package wagon.model;

import wagon.exception.WagonException;

public record Cargo(String name, double weight, boolean fragile, boolean valuable) {

    public Cargo {
        if (name == null || name.isBlank()) {
            throw new WagonException("Название груза не задано");
        }
        if (!(weight > 0)) {
            throw new WagonException("Масса груза должна быть положительной");
        }
    }
}
