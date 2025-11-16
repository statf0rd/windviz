package com.windviz.simulation;

/**
 * Результат упрощённого расчёта поля ветра.
 */
public class WindField {

    private final double[][] speeds;
    private final double cellSize;
    private final double originX;
    private final double originY;
    private final double dominantDirection;
    private final double groundElevation;

    public WindField(double[][] speeds, double cellSize, double originX, double originY, double dominantDirection, double groundElevation) {
        this.speeds = speeds;
        this.cellSize = cellSize;
        this.originX = originX;
        this.originY = originY;
        this.dominantDirection = dominantDirection;
        this.groundElevation = groundElevation;
    }

    public double[][] getSpeeds() {
        return speeds;
    }

    public int getGridSize() {
        return speeds.length;
    }

    public double getCellSize() {
        return cellSize;
    }

    public double getOriginX() {
        return originX;
    }

    public double getOriginY() {
        return originY;
    }

    public double getDominantDirection() {
        return dominantDirection;
    }

    public double getGroundElevation() {
        return groundElevation;
    }

    public double valueAt(int x, int y) {
        if (x < 0 || y < 0 || x >= speeds.length || y >= speeds[0].length) {
            return Double.NaN;
        }
        return speeds[x][y];
    }
}
