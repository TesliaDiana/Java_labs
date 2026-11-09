package model;

public class Rectangle extends Shape {
    private double width;
    private double height;

    public Rectangle(String shapeColor, double width, double height) {
        super(shapeColor);
        this.width = width;
        this.height = height;
    }

    @Override
    public double calcArea() {
        return width * height;
    }

    @Override
    public void draw() {
        System.out.println("Drawing rectangle (" + shapeColor + ")");
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Width: %.1f, Height: %.1f", width, height);
    }
}
