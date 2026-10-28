import humans.*;
import road.Road;
import vehicles.*;

public class Main {
    public static void main(String[] args) {
        Passenger p1 = new Passenger("Olena");
        Passenger p2 = new Passenger("Ivan");
        Firefighter f1 = new Firefighter("Taras");
        Firefighter f2 = new Firefighter("Maksym");
        Policeman cop1 = new Policeman("Andrii");
        Policeman cop2 = new Policeman("Dmytro");

        Bus bus = new Bus(3);
        bus.boardPassenger(p1);
        bus.boardPassenger(f1);
        bus.boardPassenger(cop1);
        System.out.println("Bus seats: " + bus.getOccupiedSeats() + "/" + bus.getMaxSeats());

        Taxi taxi = new Taxi(2);
        taxi.boardPassenger(p2);
        taxi.boardPassenger(cop2);
        System.out.println("Taxi seats: " + taxi.getOccupiedSeats() + "/" + taxi.getMaxSeats());

        PoliceCar policeCar = new PoliceCar(2);
        policeCar.boardPassenger(cop1);
        System.out.println("PoliceCar seats: " + policeCar.getOccupiedSeats() + "/" + policeCar.getMaxSeats());

        FireTruck fireTruck = new FireTruck(2);
        fireTruck.boardPassenger(f1);
        fireTruck.boardPassenger(f2);
        System.out.println("FireTruck seats: " + fireTruck.getOccupiedSeats() + "/" + fireTruck.getMaxSeats());

        Road road = new Road();
        road.addCarToRoad(bus);
        road.addCarToRoad(taxi);
        road.addCarToRoad(policeCar);
        road.addCarToRoad(fireTruck);

        System.out.println("Total humans on road: " + road.getCountOfHumans());

        System.out.println("\n--- Testing Exceptions & Disembark ---");
        try {
            bus.boardPassenger(p2);
        } catch (IllegalStateException e) {
            System.out.println("Expected exception (Full vehicle): " + e.getMessage());
        }

        bus.disembarkPassenger(f1);
        System.out.println("Bus seats after disembark: " + bus.getOccupiedSeats() + "/" + bus.getMaxSeats());
        System.out.println("Total humans on road now: " + road.getCountOfHumans());

        try {
            bus.disembarkPassenger(f1);
        } catch (IllegalArgumentException e) {
            System.out.println("Expected exception (Not in vehicle): " + e.getMessage());
        }
    }
}
