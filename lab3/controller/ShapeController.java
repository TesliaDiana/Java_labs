package controller;

import model.*;
import view.ShapeView;

public class ShapeController {
    private ShapeModel model;
    private ShapeView view;

    public ShapeController(ShapeModel model, ShapeView view) {
        this.model = model;
        this.view = view;
    }

    public void execute() {
        view.printMessage("Initial dataset (12 shapes)");
        view.printShapes(model.getShapes());

        view.printMessage("Area calculations");
        view.printAreaResult("Total area of all shapes", model.calculateTotalArea());
        view.printAreaResult("Total area of Rectangles", model.calculateAreaByType(Rectangle.class));
        view.printAreaResult("Total area of Triangles", model.calculateAreaByType(Triangle.class));
        view.printAreaResult("Total area of Circles", model.calculateAreaByType(Circle.class));

        view.printMessage("Sorted by area (ascending)");
        model.sortByArea();
        view.printShapes(model.getShapes());

        view.printMessage("Sorted by color (alphabetical)");
        model.sortByColor();
        view.printShapes(model.getShapes());
    }
}
