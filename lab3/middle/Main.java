import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 12, 1);
        double singleRideFare = 8.00;

        CardRegistry registry = new CardRegistry();
        Turnstile turnstile = new Turnstile(registry, singleRideFare);

        System.out.println("=== 1. ISSUING TRAVEL CARDS ===");
        TimeBasedCard pupilMonthly = registry.issueTimeBasedCard(
                CardCategory.PUPIL, CardType.ONE_MONTH, today.minusDays(5)
        );
        TimeBasedCard expiredStudentCard = registry.issueTimeBasedCard(
                CardCategory.STUDENT, CardType.TEN_DAYS, today.minusDays(15)
        );
        TripBasedCard regularFiveTrips = registry.issueTripBasedCard(
                CardCategory.REGULAR, CardType.FIVE_TRIPS
        );
        TripBasedCard studentTenTrips = registry.issueTripBasedCard(
                CardCategory.STUDENT, CardType.TEN_TRIPS
        );
        AccumulativeCard regularWallet = registry.issueAccumulativeCard(
                CardCategory.REGULAR, 20.00
        );

        for (TravelCard card : registry.getAllIssuedCards()) {
            System.out.println("Issued: " + card);
        }

        System.out.println("\n=== 2. TESTING RESTRICTED ACCUMULATIVE CARD RULE ===");
        try {
            registry.issueAccumulativeCard(CardCategory.STUDENT, 50.00);
        } catch (IllegalArgumentException e) {
            System.out.println("Validation blocked invalid card creation: " + e.getMessage());
        }

        System.out.println("\n=== 3. SIMULATING TURNSTILE PASSES ===");
        // Valid time-based pass
        turnstile.processCard(pupilMonthly, today);

        // Expired time-based pass
        turnstile.processCard(expiredStudentCard, today);

        // 5-trip pass used 6 times (5 allowed, 6th denied)
        for (int i = 1; i <= 6; i++) {
            turnstile.processCard(regularFiveTrips, today);
        }

        // Valid 10-trip student pass
        turnstile.processCard(studentTenTrips, today);

        // Accumulative card with 20.00 UAH (fare = 8.00 UAH): 2 passes succeed, 3rd fails
        turnstile.processCard(regularWallet, today);
        turnstile.processCard(regularWallet, today);
        turnstile.processCard(regularWallet, today);

        // Top up accumulative card and pass again
        System.out.println("Topping up card " + regularWallet.getId() + " with 15.00 UAH...");
        regularWallet.topUp(15.00);
        turnstile.processCard(regularWallet, today);

        // Damaged / unreadable card test
        studentTenTrips.setReadable(false);
        turnstile.processCard(studentTenTrips, today);

        // Unregistered card test
        TravelCard unregisteredCard = new TripBasedCard("FAKE-999", CardCategory.REGULAR, CardType.FIVE_TRIPS);
        turnstile.processCard(unregisteredCard, today);

        // 4. Print reports
        turnstile.printTotalStatistics();
        turnstile.printStatisticsByCardType();
    }
}
