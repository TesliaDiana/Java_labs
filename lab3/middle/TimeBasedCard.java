import java.time.LocalDate;

public class TimeBasedCard extends TravelCard {
    private final LocalDate validFrom;
    private final LocalDate validUntil;

    public TimeBasedCard(String id, CardCategory category, CardType type, LocalDate issueDate) {
        super(id, category, type);
        if (type != CardType.TEN_DAYS && type != CardType.ONE_MONTH) {
            throw new IllegalArgumentException("Invalid type for TimeBasedCard: " + type);
        }
        this.validFrom = issueDate;
        this.validUntil = (type == CardType.TEN_DAYS)
                ? issueDate.plusDays(10)
                : issueDate.plusMonths(1);
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    @Override
    public boolean canPass(LocalDate currentDate, double fareCost) {
        return !currentDate.isBefore(validFrom) && !currentDate.isAfter(validUntil);
    }

    @Override
    public void registerPass(double fareCost) {
    }

    @Override
    public String getStatusDetails() {
        return "Valid until: " + validUntil;
    }
}
