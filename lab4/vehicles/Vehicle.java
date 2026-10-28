package vehicles;

import humans.Human;
import java.util.ArrayList;
import java.util.List;

public abstract class Vehicle<T extends Human> {
    private final int maxSeats;
    private final List<T> passengers;

    public Vehicle(int maxSeats) {
        this.maxSeats = maxSeats;
        this.passengers = new ArrayList<>();
    }

    public int getMaxSeats() {
        return maxSeats;
    }

    public int getOccupiedSeats() {
        return passengers.size();
    }

    public void boardPassenger(T passenger) {
        if (passengers.size() >= maxSeats) {
            throw new IllegalStateException("No free seats available in " + this.getClass().getSimpleName());
        }
        passengers.add(passenger);
    }

    public void disembarkPassenger(T passenger) {
        if (!passengers.remove(passenger)) {
            throw new IllegalArgumentException(passenger + " is not in " + this.getClass().getSimpleName());
        }
    }

    public List<T> getPassengers() {
        return passengers;
    }
}
