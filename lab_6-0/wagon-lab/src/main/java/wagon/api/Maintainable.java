package wagon.api;

public interface Maintainable {
    void service();

    void reportDamage();

    void startRepair();

    void finishRepair();
}
