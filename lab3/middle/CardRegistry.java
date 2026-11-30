import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class CardRegistry {
    private final Map<String, TravelCard> issuedCards = new LinkedHashMap<>();
    private int sequenceNumber = 1000;

    private String generateNextId() {
        sequenceNumber++;
        return "TRAM-" + sequenceNumber;
    }

    public TimeBasedCard issueTimeBasedCard(CardCategory category, CardType type, LocalDate issueDate) {
        String id = generateNextId();
        TimeBasedCard card = new TimeBasedCard(id, category, type, issueDate);
        issuedCards.put(id, card);
        return card;
    }

    public TripBasedCard issueTripBasedCard(CardCategory category, CardType type) {
        String id = generateNextId();
        TripBasedCard card = new TripBasedCard(id, category, type);
        issuedCards.put(id, card);
        return card;
    }

    public AccumulativeCard issueAccumulativeCard(CardCategory category, double initialBalance) {
        String id = generateNextId();
        AccumulativeCard card = new AccumulativeCard(id, category, initialBalance);
        issuedCards.put(id, card);
        return card;
    }

    public boolean isRegistered(String cardId) {
        return cardId != null && issuedCards.containsKey(cardId);
    }

    public TravelCard getCardById(String cardId) {
        return issuedCards.get(cardId);
    }

    public Collection<TravelCard> getAllIssuedCards() {
        return Collections.unmodifiableCollection(issuedCards.values());
    }
}
