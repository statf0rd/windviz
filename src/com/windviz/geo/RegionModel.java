package com.windviz.geo;

import java.util.ArrayList;
import java.util.List;

/**
 * Модель конкретного района (окрестность точки).
 */
public class RegionModel {

    private final List<Building> buildings = new ArrayList<>();
    private double centerX;
    private double centerY;
    private double radius;
    private double baseElevation;

    public List<Building> getBuildings() {
        return buildings;
    }

    public void addBuilding(Building b) {
        buildings.add(b);
    }

    public double getCenterX() {
        return centerX;
    }

    public void setCenterX(double centerX) {
        this.centerX = centerX;
    }

    public double getCenterY() {
        return centerY;
    }

    public void setCenterY(double centerY) {
        this.centerY = centerY;
    }

    public double getRadius() {
        return radius;
    }

    public void setRadius(double radius) {
        this.radius = radius;
    }

    public double getBaseElevation() {
        return baseElevation;
    }

    public void setBaseElevation(double baseElevation) {
        this.baseElevation = baseElevation;
    }
}
