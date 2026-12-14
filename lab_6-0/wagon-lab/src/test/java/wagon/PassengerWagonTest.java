package wagon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import wagon.entity.PassengerWagon;
import wagon.exception.WagonException;
import wagon.model.WagonStatus;

@ExtendWith(TestLogger.class)
class PassengerWagonTest {

    private PassengerWagon wagon;

    @BeforeEach
    void setUp() {
        wagon = new PassengerWagon("2", "БЖД", 55, 54);
    }

    @Test
    @DisplayName("информацию о вагоне можно получить и изменить")
    void information() {
        wagon.setRegistrationNumber("777");
        wagon.setOwner("РЖД");
        wagon.setDestination("Гомель");
        wagon.setStatus(WagonStatus.NEEDS_REPAIR);
        assertEquals("777", wagon.getRegistrationNumber());
        assertEquals("РЖД", wagon.getOwner());
        assertEquals("Гомель", wagon.getDestination());
        assertEquals(WagonStatus.NEEDS_REPAIR, wagon.getStatus());
        assertTrue(wagon.toString().contains("777"));
        assertThrows(WagonException.class, () -> wagon.setOwner(null));
        assertThrows(WagonException.class, () -> wagon.setStatus(null));
    }

    @Test
    @DisplayName("посадка и высадка пассажиров")
    void passengers() {
        wagon.load(40);
        assertEquals(40, wagon.getPassengerCount());
        assertEquals(14, wagon.getFreeSeats());
        assertEquals(59, wagon.getGrossWeight(), 1e-9);
        wagon.finishOperation();
        wagon.unload(40);
        assertTrue(wagon.isEmpty());
    }

    @Test
    @DisplayName("некорректное число пассажиров отклоняется")
    void invalidPassengers() {
        assertThrows(WagonException.class, () -> wagon.load(55));
        assertThrows(WagonException.class, () -> wagon.load(0));
        assertThrows(WagonException.class, () -> wagon.load(null));
        assertThrows(WagonException.class, () -> wagon.unload(1));
        assertThrows(WagonException.class, () -> wagon.unload(-1));
        assertThrows(WagonException.class,
                () -> new PassengerWagon("2", "БЖД", 55, 0));
    }

    @Test
    @DisplayName("отправка требует проводника и пункт назначения")
    void dispatch() {
        assertThrows(WagonException.class, wagon::dispatch);
        wagon.setDestination("Витебск");
        assertThrows(WagonException.class, wagon::dispatch);
        wagon.assignConductor("Иванова");
        assertEquals("Иванова", wagon.getConductor());
        wagon.dispatch();
        assertThrows(WagonException.class, () -> wagon.setDestination("Брест"));
        assertThrows(WagonException.class, wagon::service);
        wagon.arrive();
        assertNull(wagon.getDestination());
        assertThrows(WagonException.class, wagon::arrive);
    }

    @Test
    @DisplayName("после трёх рейсов требуется обслуживание")
    void serviceRequired() {
        wagon.assignConductor("Иванова");
        for (int i = 0; i < PassengerWagon.MAX_TRIPS_WITHOUT_SERVICE; i++) {
            wagon.setDestination("Орша");
            wagon.dispatch();
            wagon.arrive();
        }
        wagon.setDestination("Орша");
        assertThrows(WagonException.class, wagon::dispatch);
        wagon.service();
        wagon.dispatch();
        assertEquals(WagonStatus.IN_TRANSIT, wagon.getStatus());
    }

    @Test
    @DisplayName("кондиционер и неверные переходы статусов")
    void airConditioningAndWrongTransitions() {
        wagon.setAirConditioning(true);
        assertTrue(wagon.isAirConditioningOn());
        wagon.setAirConditioning(false);
        assertThrows(WagonException.class, wagon::startRepair);
        assertThrows(WagonException.class, wagon::finishRepair);
        assertThrows(WagonException.class, wagon::finishOperation);
    }
}
