import humans.*;
import org.junit.jupiter.api.Test;
import road.Road;
import vehicles.*;

import static org.junit.jupiter.api.Assertions.*;

public class VehicleTest {

    @Test
    public void testBusCanCarryAnyHuman() {
        Bus bus = new Bus(3);
        bus.boardPassenger(new Passenger("Anna"));
        bus.boardPassenger(new Firefighter("Bohdan"));
        bus.boardPassenger(new Policeman("Viktor"));

        assertEquals(3, bus.getMaxSeats());
        assertEquals(3, bus.getOccupiedSeats());
    }

    @Test
    public void testOvercapacityThrowsException() {
        Taxi taxi = new Taxi(1);
        taxi.boardPassenger(new Passenger("Oleg"));

        assertThrows(IllegalStateException.class, () -> {
            taxi.boardPassenger(new Passenger("Maria"));
        });
    }

    @Test
    public void testDisembarkAbsentPassengerThrowsException() {
        PoliceCar policeCar = new PoliceCar(2);
        Policeman cop1 = new Policeman("Serhii");
        Policeman cop2 = new Policeman("Mykola");

        policeCar.boardPassenger(cop1);

        assertThrows(IllegalArgumentException.class, () -> {
            policeCar.disembarkPassenger(cop2);
        });
    }

    @Test
    public void testRoadCountOfHumans() {
        Road road = new Road();

        FireTruck fireTruck = new FireTruck(4);
        fireTruck.boardPassenger(new Firefighter("F1"));
        fireTruck.boardPassenger(new Firefighter("F2"));

        PoliceCar policeCar = new PoliceCar(2);
        policeCar.boardPassenger(new Policeman("P1"));

        road.addCarToRoad(fireTruck);
        road.addCarToRoad(policeCar);

        assertEquals(3, road.getCountOfHumans());
    }
}
