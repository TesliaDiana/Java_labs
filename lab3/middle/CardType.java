public enum CardType {
    TEN_DAYS("10-Day Pass"),
    ONE_MONTH("1-Month Pass"),
    FIVE_TRIPS("5-Trip Pass"),
    TEN_TRIPS("10-Trip Pass"),
    ACCUMULATIVE("Accumulative Card");

    private final String displayName;

    CardType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
