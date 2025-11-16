package com.windviz.simulation;

import com.windviz.geo.RegionModel;
import com.windviz.geo.Building;
import com.windviz.geo.WindFieldSource;

/**
 * Упрощённая "CFD"-модель:
 * рассчитывает поле скоростей на грубой сетке с учётом зданий.
 * Это НЕ настоящий CFD, а быстрая приближённая модель.
 */
public class FastCfdModel {

    private final int gridSize;
    private final double cellSize;

    public FastCfdModel(int gridSize, double cellSize) {
        this.gridSize = gridSize;
        this.cellSize = cellSize;
    }

    /**
     * Рассчитать поле ветра для района.
     *
     * @return поле ветра на регулярной сетке.
     */
    public WindField computeWindField(RegionModel region, WindFieldSource wind) {
        double[][] field = new double[gridSize][gridSize];

        double baseSpeed = wind.getSpeed();
        double dirRad = Math.toRadians(wind.getDirection());
        double originX = region.getCenterX() - (gridSize / 2.0) * cellSize;
        double originY = region.getCenterY() - (gridSize / 2.0) * cellSize;

        // Простейшая модель: базовая скорость минус "затенение" от зданий
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                double x = originX + i * cellSize;
                double y = originY + j * cellSize;

                double attenuation = 1.0;

                for (Building b : region.getBuildings()) {
                    double dx = x - b.getX();
                    double dy = y - b.getY();
                    double dist2 = dx * dx + dy * dy;
                    if (dist2 < 1e-6) dist2 = 1e-6;

                    // Простая "тень": чем ближе к зданию по направлению ветра, тем сильнее ослабление
                    double proj = (dx * Math.cos(dirRad) + dy * Math.sin(dirRad));
                    if (proj > 0) {
                        double influence = b.getHeight() / (dist2 + 10.0);
                        attenuation -= 0.3 * influence;
                    }
                }

                attenuation = Math.max(0.1, attenuation);
                field[i][j] = baseSpeed * attenuation;
            }
        }

        return new WindField(field, cellSize, originX, originY, wind.getDirection(), region.getBaseElevation());
    }
}
