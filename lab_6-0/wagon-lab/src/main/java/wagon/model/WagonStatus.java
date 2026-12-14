package wagon.model;

public enum WagonStatus {
    LOADING("загрузка"),
    UNLOADING("разгрузка"),
    IN_TRANSIT("в пути"),
    UNDER_REPAIR("в ремонте"),
    READY("готов к отправке"),
    NEEDS_REPAIR("требуется ремонт");

    private final String title;

    WagonStatus(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
