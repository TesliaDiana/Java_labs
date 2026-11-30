import java.time.LocalDate;

public abstract class TravelCard {
    private final String id;
    private final CardCategory category;
    private final CardType type;
    private boolean readable;

    protected TravelCard(String id, CardCategory category, CardType type) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Card ID cannot be empty.");
        }
        if (category == null || type == null) {
            throw new IllegalArgumentException("Card category and type must be specified.");
        }
        this.id = id;
        this.category = category;
        this.type = type;
        this.readable = true;
    }

    public String getId() {
        return id;
    }

    public CardCategory getCategory() {
        return category;
    }

    public CardType getType() {
        return type;
    }

    public boolean isReadable() {
        return readable;
    }

    public void setReadable(boolean readable) {
        this.readable = readable;
    }

    public abstract boolean canPass(LocalDate currentDate, double fareCost);

    public abstract void registerPass(double fareCost);

    public abstract String getStatusDetails();

    @Override
    public String toString() {
        return String.format("[%s | %s | %s | %s]", id, category, type.getDisplayName(), getStatusDetails());
    }
}
