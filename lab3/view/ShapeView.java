package view;

import model.Shape;

public class ShapeView {
    public void printMessage(String message) {
        System.out.println("\n=== " + message + " ===");
    }

    public void printShapes(Shape[] shapes) {
        for (Shape shape : shapes) {
            System.out.println(shape);
        }
    }

    public void printAreaResult(String description, double area) {
        System.out.printf("%s: %.2f%n", description, area);
    }
}
