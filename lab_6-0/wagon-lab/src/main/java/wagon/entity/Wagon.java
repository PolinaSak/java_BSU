package wagon.entity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wagon.api.Dispatchable;
import wagon.api.Informable;
import wagon.api.Maintainable;
import wagon.exception.WagonException;
import wagon.model.WagonStatus;

/** Общее состояние и поведение всех вагонов. */
public abstract class Wagon implements Informable, Dispatchable, Maintainable {

    /** Сколько рейсов вагон может сделать без обслуживания. */
    public static final int MAX_TRIPS_WITHOUT_SERVICE = 3;

    protected final Logger logger = LogManager.getLogger(getClass());

    private final double curbWeight;
    private String registrationNumber;
    private String owner;
    private String destination;
    private WagonStatus status = WagonStatus.READY;
    private int tripsSinceService;

    protected Wagon(String registrationNumber, String owner, double curbWeight) {
        if (!(curbWeight > 0)) {
            throw new WagonException("Масса вагона должна быть положительной");
        }
        this.registrationNumber = requireText(registrationNumber, "Регистрационный номер");
        this.owner = requireText(owner, "Владелец");
        this.curbWeight = curbWeight;
    }

    @Override
    public String getRegistrationNumber() {
        return registrationNumber;
    }

    @Override
    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = requireText(registrationNumber, "Регистрационный номер");
        logger.info("Новый регистрационный номер: {}", registrationNumber);
    }

    @Override
    public String getDestination() {
        return destination;
    }

    @Override
    public void setDestination(String destination) {
        require(status != WagonStatus.IN_TRANSIT, "Нельзя менять пункт назначения в пути");
        this.destination = requireText(destination, "Пункт назначения");
        logger.info("Вагон {}: пункт назначения {}", registrationNumber, destination);
    }

    @Override
    public String getOwner() {
        return owner;
    }

    @Override
    public void setOwner(String owner) {
        this.owner = requireText(owner, "Владелец");
        logger.info("Вагон {}: владелец {}", registrationNumber, owner);
    }

    @Override
    public WagonStatus getStatus() {
        return status;
    }

    @Override
    public void setStatus(WagonStatus status) {
        require(status != null, "Статус не задан");
        logger.info("Вагон {}: статус '{}' -> '{}'", registrationNumber, this.status, status);
        this.status = status;
    }

    @Override
    public double getCurbWeight() {
        return curbWeight;
    }

    @Override
    public void dispatch() {
        require(status == WagonStatus.READY, "Вагон не готов к отправке: " + status);
        require(destination != null, "Не задан пункт назначения");
        require(tripsSinceService < MAX_TRIPS_WITHOUT_SERVICE, "Требуется обслуживание");
        checkBeforeDispatch();
        setStatus(WagonStatus.IN_TRANSIT);
    }

    @Override
    public void arrive() {
        require(status == WagonStatus.IN_TRANSIT, "Вагон не находится в пути");
        tripsSinceService++;
        logger.info("Вагон {} прибыл: {}", registrationNumber, destination);
        destination = null;
        setStatus(WagonStatus.READY);
    }

    @Override
    public void service() {
        require(status == WagonStatus.READY, "Обслуживание невозможно: " + status);
        tripsSinceService = 0;
        logger.info("Вагон {} обслужен", registrationNumber);
    }

    @Override
    public void reportDamage() {
        logger.warn("Вагон {} повреждён", registrationNumber);
        setStatus(WagonStatus.NEEDS_REPAIR);
    }

    @Override
    public void startRepair() {
        require(status == WagonStatus.NEEDS_REPAIR, "Ремонт не требуется: " + status);
        require(isEmpty(), "Перед ремонтом вагон нужно освободить");
        setStatus(WagonStatus.UNDER_REPAIR);
    }

    @Override
    public void finishRepair() {
        require(status == WagonStatus.UNDER_REPAIR, "Вагон не в ремонте");
        tripsSinceService = 0;
        setStatus(WagonStatus.READY);
    }

    /** Пуст ли вагон. */
    public abstract boolean isEmpty();

    /** Масса брутто: снаряжённая масса плюс содержимое, т. */
    public abstract double getGrossWeight();

    /** Дополнительные проверки конкретного типа вагона. */
    protected abstract void checkBeforeDispatch();

    /**
     * Переводит вагон в режим загрузки или разгрузки. Повреждённый вагон
     * разрешено только разгружать, при этом статус не меняется.
     */
    protected void beginOperation(WagonStatus operation) {
        if (status == WagonStatus.NEEDS_REPAIR && operation == WagonStatus.UNLOADING) {
            return;
        }
        require(status == WagonStatus.READY || status == operation,
                "Операция '" + operation + "' невозможна: " + status);
        if (status != operation) {
            setStatus(operation);
        }
    }

    public void finishOperation() {
        require(status == WagonStatus.LOADING || status == WagonStatus.UNLOADING,
                "Нет активной загрузки или разгрузки");
        setStatus(WagonStatus.READY);
    }

    /** Если условие не выполнено, пишет ошибку в лог и бросает исключение. */
    protected void require(boolean condition, String message) {
        if (!condition) {
            logger.error("Вагон {}: {}", registrationNumber, message);
            throw new WagonException(message);
        }
    }

    protected String requireText(String value, String field) {
        require(value != null && !value.isBlank(), field + ": пустое значение");
        return value;
    }

    @Override
    public String toString() {
        return String.format("%s [номер=%s, владелец=%s, статус=%s, брутто=%.1f т]",
                getClass().getSimpleName(), registrationNumber, owner, status, getGrossWeight());
    }
}
