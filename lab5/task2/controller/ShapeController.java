package controller;

import model.*;
import view.ShapeView;
import java.io.IOException;
import java.util.Scanner;

public class ShapeController {
    private ShapeModel model;
    private ShapeView view;
    private FileManager fileManager;
    private Scanner scanner;

    public ShapeController(ShapeModel model, ShapeView view) {
        this.model = model;
        this.view = view;
        this.fileManager = new FileManager();
        this.scanner = new Scanner(System.in);
    }

    public void execute() {
        boolean running = true;
        while (running) {
            view.printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> {
                    view.printMessage("Current shapes");
                    view.printShapes(model.getShapes());
                }
                case "2" -> {
                    view.printMessage("Area calculations");
                    view.printAreaResult("Total area", model.calculateTotalArea());
                    view.printAreaResult("Rectangles area", model.calculateAreaByType(Rectangle.class));
                    view.printAreaResult("Triangles area", model.calculateAreaByType(Triangle.class));
                    view.printAreaResult("Circles area", model.calculateAreaByType(Circle.class));
                }
                case "3" -> {
                    model.sortByArea();
                    view.printMessage("Sorted by area");
                    view.printShapes(model.getShapes());
                }
                case "4" -> {
                    model.sortByColor();
                    view.printMessage("Sorted by color");
                    view.printShapes(model.getShapes());
                }
                case "5" -> {
                    System.out.print("Enter color to search (e.g. Red, Blue, Green): ");
                    String color = scanner.nextLine();
                    Shape[] found = model.findByColor(color);
                    view.printMessage("Search results for color: " + color);
                    view.printShapes(found);
                }
                case "6" -> {
                    System.out.print("Enter file path to save (e.g. shapes.dat): ");
                    String path = scanner.nextLine();
                    try {
                        fileManager.saveShapesToFile(model.getShapes(), path);
                        System.out.println("Successfully saved to " + path);
                    } catch (IOException e) {
                        System.out.println("Error saving file: " + e.getMessage());
                    }
                }
                case "7" -> {
                    System.out.print("Enter file path to load (e.g. shapes.dat): ");
                    String path = scanner.nextLine();
                    try {
                        Shape[] loaded = fileManager.loadShapesFromFile(path);
                        model.setShapes(loaded);
                        System.out.println("Successfully loaded from " + path);
                        view.printShapes(model.getShapes());
                    } catch (IOException | ClassNotFoundException e) {
                        System.out.println("Error loading file: " + e.getMessage());
                    }
                }
                case "0" -> running = false;
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }
}
