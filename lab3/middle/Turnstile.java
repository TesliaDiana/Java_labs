import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

public class Turnstile {
    private final CardRegistry registry;
    private final double fareCost;

    private int totalAllowed;
    private int totalDenied;
    private int unreadableOrUnknownDenied;

    private final Map<CardType, Integer> allowedByType = new EnumMap<>(CardType.class);
    private final Map<CardType, Integer> deniedByType = new EnumMap<>(CardType.class);

    public Turnstile(CardRegistry registry, double fareCost) {
        if (registry == null) {
            throw new IllegalArgumentException("CardRegistry cannot be null.");
        }
        if (fareCost <= 0) {
            throw new IllegalArgumentException("Fare cost must be positive.");
        }
        this.registry = registry;
        this.fareCost = fareCost;

        for (CardType type : CardType.values()) {
            allowedByType.put(type, 0);
            deniedByType.put(type, 0);
        }
    }

    public boolean processCard(TravelCard card, LocalDate currentDate) {
        if (card == null || !card.isReadable()) {
            totalDenied++;
            unreadableOrUnknownDenied++;
            System.out.println("ACCESS DENIED  -> Card could not be read.");
            return false;
        }

        if (!registry.isRegistered(card.getId())) {
            totalDenied++;
            unreadableOrUnknownDenied++;
            System.out.printf("ACCESS DENIED  -> Card %s is not registered in the system.%n", card.getId());
            return false;
        }

        CardType type = card.getType();
        if (!card.canPass(currentDate, fareCost)) {
            totalDenied++;
            deniedByType.put(type, deniedByType.get(type) + 1);
            System.out.printf("ACCESS DENIED  -> %s (Expired or no credits left)%n", card);
            return false;
        }

        card.registerPass(fareCost);
        totalAllowed++;
        allowedByType.put(type, allowedByType.get(type) + 1);
        System.out.printf("ACCESS ALLOWED -> %s%n", card);
        return true;
    }

    public void printTotalStatistics() {
        System.out.println("\n=== TOTAL TURNSTILE STATISTICS ===");
        System.out.println("Total Attempts : " + (totalAllowed + totalDenied));
        System.out.println("Allowed Passes : " + totalAllowed);
        System.out.println("Denied Passes  : " + totalDenied);
    }

    public void printStatisticsByCardType() {
        System.out.println("\n=== STATISTICS BY TRAVEL CARD TYPE ===");
        System.out.printf("%-22s | %-10s | %-10s%n", "Card Type", "Allowed", "Denied");
        System.out.println("-----------------------------------------------");
        for (CardType type : CardType.values()) {
            System.out.printf(
                    "%-22s | %-10d | %-10d%n",
                    type.getDisplayName(),
                    allowedByType.get(type),
                    deniedByType.get(type)
            );
        }
        System.out.printf("%-22s | %-10s | %-10d%n", "Unreadable / Unknown", "-", unreadableOrUnknownDenied);
    }
}
