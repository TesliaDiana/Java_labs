package view;

import model.Shape;

public class ShapeView {
    public void printMenu() {
        System.out.println("\n=== MENU ===");
        System.out.println("1. Show all shapes");
        System.out.println("2. Calculate total areas");
        System.out.println("3. Sort by area");
        System.out.println("4. Sort by color");
        System.out.println("5. Search shapes by color");
        System.out.println("6. Save shapes to file");
        System.out.println("7. Load shapes from file");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    public void printMessage(String message) {
        System.out.println("\n--- " + message + " ---");
    }

    public void printShapes(Shape[] shapes) {
        if (shapes == null || shapes.length == 0) {
            System.out.println("No shapes found.");
            return;
        }
        for (Shape shape : shapes) {
            System.out.println(shape);
        }
    }

    public void printAreaResult(String description, double area) {
        System.out.printf("%s: %.2f%n", description, area);
    }
}
