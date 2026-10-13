package model;

public abstract class Shape implements Drawable {
    protected String shapeColor;

    public Shape(String shapeColor) {
        this.shapeColor = shapeColor;
    }

    public String getShapeColor() {
        return shapeColor;
    }

    public abstract double calcArea();

    @Override
    public String toString() {
        return String.format("%-10s | Color: %-10s | Area: %8.2f",
                this.getClass().getSimpleName(), shapeColor, calcArea());
    }
}
