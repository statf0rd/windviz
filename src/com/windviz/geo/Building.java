package com.windviz.geo;

/**
 * Простейшее описание здания: координаты и высота.
 * Потом можно добавить footprint, тип крыши и т.п.
 */
public class Building {

    private final double x;
    private final double y;
    private final double width;
    private final double depth;
    private final double height;
    private final int floors;
    private final String name;

    public Building(double x, double y, double width, double depth, double height, int floors, String name) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.depth = depth;
        this.height = height;
        this.floors = floors;
        this.name = name;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getHeight() {
        return height;
    }

    public double getWidth() {
        return width;
    }

    public double getDepth() {
        return depth;
    }

    public int getFloors() {
        return floors;
    }

    public String getName() {
        return name;
    }
}
