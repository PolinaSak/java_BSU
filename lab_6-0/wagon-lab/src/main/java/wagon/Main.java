package wagon;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wagon.entity.FreightWagon;
import wagon.entity.PassengerWagon;
import wagon.exception.WagonException;
import wagon.model.Cargo;

public final class Main {

    private static final Logger LOGGER = LogManager.getLogger(Main.class);

    private Main() {
    }

    public static void main(String[] args) {
        FreightWagon freight = new FreightWagon("52001234", "БЖД", 24.0, 68.0);
        Cargo glass = new Cargo("Стекло", 20.0, true, false);
        Cargo electronics = new Cargo("Электроника", 10.0, true, true);

        freight.load(glass);
        freight.load(electronics);
        freight.finishOperation();
        LOGGER.info("Хрупкий груз: {}, ценный груз: {}",
                freight.hasFragileCargo(), freight.hasValuableCargo());
        freight.setDestination("Брест");

        try {
            freight.dispatch();
        } catch (WagonException e) {
            LOGGER.warn("Отправка отклонена: {}", e.getMessage());
        }

        freight.seal();
        freight.dispatch();
        freight.arrive();
        freight.unseal();
        freight.unload(glass);
        freight.unload(electronics);
        freight.finishOperation();
        freight.service();
        LOGGER.info(freight);

        PassengerWagon passenger = new PassengerWagon("01705678", "БЖД", 55.0, 54);
        passenger.assignConductor("Иванова А. П.");
        passenger.setAirConditioning(true);
        passenger.load(40);
        passenger.finishOperation();
        passenger.setDestination("Гомель");
        passenger.dispatch();
        passenger.arrive();
        passenger.unload(40);
        passenger.finishOperation();
        passenger.reportDamage();
        passenger.startRepair();
        passenger.finishRepair();
        LOGGER.info(passenger);
    }
}
