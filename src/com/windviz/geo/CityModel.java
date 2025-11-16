package com.windviz.geo;

import java.util.ArrayList;
import java.util.List;

/**
 * Простая модель города: список зданий, рельеф и т.п.
 * Потом можно расширять.
 */
public class CityModel {

    private final List<Building> buildings = new ArrayList<>();
    private final String name;
    private final double defaultGroundHeight;

    public CityModel() {
        this("Unnamed city", 0.0);
    }

    public CityModel(String name, double defaultGroundHeight) {
        this.name = name;
        this.defaultGroundHeight = defaultGroundHeight;
    }

    public List<Building> getBuildings() {
        return buildings;
    }

    public void addBuilding(Building b) {
        buildings.add(b);
    }

    public String getName() {
        return name;
    }

    public double getDefaultGroundHeight() {
        return defaultGroundHeight;
    }
}
