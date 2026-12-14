package wagon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import wagon.entity.FreightWagon;
import wagon.exception.WagonException;
import wagon.model.Cargo;
import wagon.model.WagonStatus;

@ExtendWith(TestLogger.class)
class FreightWagonTest {

    private static final double DELTA = 1e-9;

    private final Cargo glass = new Cargo("Стекло", 20, true, false);
    private final Cargo gold = new Cargo("Золото", 5, false, true);
    private FreightWagon wagon;

    @BeforeEach
    void setUp() {
        wagon = new FreightWagon("1", "БЖД", 24, 68);
    }

    @Test
    @DisplayName("загрузка меняет статус, массу и свободное место")
    void load() {
        wagon.load(glass);
        wagon.load(gold);
        assertEquals(WagonStatus.LOADING, wagon.getStatus());
        assertEquals(24, wagon.getCurbWeight(), DELTA);
        assertEquals(49, wagon.getGrossWeight(), DELTA);
        assertEquals(43, wagon.getFreeCapacity(), DELTA);
        wagon.finishOperation();
        assertEquals(WagonStatus.READY, wagon.getStatus());
    }

    @Test
    @DisplayName("разгрузка освобождает вагон")
    void unload() {
        wagon.load(glass);
        wagon.finishOperation();
        wagon.unload(glass);
        assertEquals(WagonStatus.UNLOADING, wagon.getStatus());
        assertTrue(wagon.isEmpty());
    }

    @Test
    @DisplayName("определяются хрупкость и ценность груза")
    void cargoProperties() {
        assertFalse(wagon.hasFragileCargo());
        assertFalse(wagon.hasValuableCargo());
        wagon.load(glass);
        wagon.load(gold);
        assertTrue(wagon.hasFragileCargo());
        assertTrue(wagon.hasValuableCargo());
    }

    @Test
    @DisplayName("нельзя перегрузить вагон и выгрузить отсутствующий груз")
    void invalidCargoOperations() {
        Cargo heavy = new Cargo("Руда", 100, false, false);
        assertThrows(WagonException.class, () -> wagon.load(heavy));
        assertThrows(WagonException.class, () -> wagon.load(null));
        assertThrows(WagonException.class, () -> wagon.unload(glass));
    }

    @Test
    @DisplayName("ценный груз нельзя отправить без пломбы")
    void valuableCargoNeedsSeal() {
        wagon.load(gold);
        wagon.finishOperation();
        wagon.setDestination("Брест");
        assertThrows(WagonException.class, wagon::dispatch);
        wagon.seal();
        assertThrows(WagonException.class, () -> wagon.unload(gold));
        wagon.dispatch();
        assertEquals(WagonStatus.IN_TRANSIT, wagon.getStatus());
        assertThrows(WagonException.class, wagon::unseal);
        wagon.arrive();
        wagon.unseal();
        assertFalse(wagon.isSealed());
    }

    @Test
    @DisplayName("повреждённый вагон разгружают, затем ремонтируют")
    void damagedWagon() {
        wagon.load(glass);
        wagon.reportDamage();
        assertThrows(WagonException.class, () -> wagon.load(gold));
        assertThrows(WagonException.class, wagon::startRepair);
        wagon.unload(glass);
        assertEquals(WagonStatus.NEEDS_REPAIR, wagon.getStatus());
        wagon.startRepair();
        assertEquals(WagonStatus.UNDER_REPAIR, wagon.getStatus());
        wagon.finishRepair();
        assertEquals(WagonStatus.READY, wagon.getStatus());
    }

    @Test
    @DisplayName("некорректные параметры груза и вагона отклоняются")
    void invalidArguments() {
        assertThrows(WagonException.class, () -> new Cargo(" ", 1, false, false));
        assertThrows(WagonException.class, () -> new Cargo("Уголь", 0, false, false));
        assertThrows(WagonException.class, () -> new FreightWagon("1", "БЖД", 0, 68));
        assertThrows(WagonException.class, () -> new FreightWagon("1", "БЖД", 24, -1));
        assertThrows(WagonException.class, () -> new FreightWagon("", "БЖД", 24, 68));
    }
}
