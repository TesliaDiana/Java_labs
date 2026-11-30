import java.time.LocalDate;

public class TripBasedCard extends TravelCard {
    private int remainingTrips;

    public TripBasedCard(String id, CardCategory category, CardType type) {
        super(id, category, type);
        if (type == CardType.FIVE_TRIPS) {
            this.remainingTrips = 5;
        } else if (type == CardType.TEN_TRIPS) {
            this.remainingTrips = 10;
        } else {
            throw new IllegalArgumentException("Invalid type for TripBasedCard: " + type);
        }
    }

    public int getRemainingTrips() {
        return remainingTrips;
    }

    @Override
    public boolean canPass(LocalDate currentDate, double fareCost) {
        return remainingTrips > 0;
    }

    @Override
    public void registerPass(double fareCost) {
        if (remainingTrips <= 0) {
            throw new IllegalStateException("No trips remaining on card " + getId());
        }
        remainingTrips--;
    }

    @Override
    public String getStatusDetails() {
        return "Remaining trips: " + remainingTrips;
    }
}
