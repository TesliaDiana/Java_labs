package model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class ShapeModel {
    private Shape[] shapes;

    public ShapeModel() {
        this.shapes = generateShapes(12);
    }

    private Shape[] generateShapes(int count) {
        String[] colors = {"Red", "Blue", "Green", "Yellow", "Black", "White"};
        double[] sizes = {2.5, 4.0, 5.5, 7.0, 8.2, 10.0, 12.5};
        Random random = new Random();

        Shape[] array = new Shape[count];
        for (int i = 0; i < count; i++) {
            String color = colors[random.nextInt(colors.length)];
            double param1 = sizes[random.nextInt(sizes.length)];
            double param2 = sizes[random.nextInt(sizes.length)];

            int type = random.nextInt(3);
            switch (type) {
                case 0 -> array[i] = new Rectangle(color, param1, param2);
                case 1 -> array[i] = new Triangle(color, param1, param2);
                case 2 -> array[i] = new Circle(color, param1);
            }
        }
        return array;
    }

    public Shape[] getShapes() {
        return shapes;
    }

    public void setShapes(Shape[] shapes) {
        this.shapes = shapes;
    }

    public Shape[] findByColor(String color) {
        List<Shape> result = new ArrayList<>();
        for (Shape shape : shapes) {
            if (shape.getShapeColor().equalsIgnoreCase(color.trim())) {
                result.add(shape);
            }
        }
        return result.toArray(new Shape[0]);
    }

    public double calculateTotalArea() {
        double sum = 0;
        for (Shape shape : shapes) {
            sum += shape.calcArea();
        }
        return sum;
    }

    public double calculateAreaByType(Class<?> shapeClass) {
        double sum = 0;
        for (Shape shape : shapes) {
            if (shapeClass.isInstance(shape)) {
                sum += shape.calcArea();
            }
        }
        return sum;
    }

    public void sortByArea() {
        Arrays.sort(shapes, Comparator.comparingDouble(Shape::calcArea));
    }

    public void sortByColor() {
        Arrays.sort(shapes, Comparator.comparing(Shape::getShapeColor));
    }
}
