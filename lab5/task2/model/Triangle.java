package model;

public class Triangle extends Shape {
    private double base;
    private double height;

    public Triangle(String shapeColor, double base, double height) {
        super(shapeColor);
        this.base = base;
        this.height = height;
    }

    @Override
    public double calcArea() {
        return 0.5 * base * height;
    }

    @Override
    public void draw() {
        System.out.println("Drawing triangle (" + shapeColor + ")");
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Base: %.1f, Height: %.1f", base, height);
    }
}
