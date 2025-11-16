package com.windviz.geo;

import java.util.Random;

/**
 * Формирование 3D-модели района вокруг выбранной точки и радиуса.
 */
public class RegionModelBuilder {

    /**
     * Сформировать район вокруг точки (cx, cy) с заданным радиусом.
     *
     * @param cityModel общая модель города
     * @param cx        центр (условные координаты X)
     * @param cy        центр (условные координаты Y)
     * @param radius    радиус в тех же единицах
     * @return подмножество зданий и данных для расчёта
     */
    public RegionModel buildRegion(CityModel cityModel, double cx, double cy, double radius) {
        RegionModel region = new RegionModel();
        region.setCenterX(cx);
        region.setCenterY(cy);
        region.setRadius(radius);
        region.setBaseElevation(cityModel.getDefaultGroundHeight() + elevationOffset(cx, cy));

        for (Building b : cityModel.getBuildings()) {
            double dx = b.getX() - cx;
            double dy = b.getY() - cy;
            if (dx * dx + dy * dy <= radius * radius) {
                region.addBuilding(b);
            }
        }

        if (region.getBuildings().isEmpty()) {
            populateSyntheticBlocks(region, cx, cy, radius);
        }
        return region;
    }

    private double elevationOffset(double cx, double cy) {
        return Math.sin(cx / 400.0) * 1.5 + Math.cos(cy / 350.0) * 1.2;
    }

    private void populateSyntheticBlocks(RegionModel region, double cx, double cy, double radius) {
        Random rnd = new Random((long) (cx * 31 + cy * 17));
        int count = 12;
        for (int i = 0; i < count; i++) {
            double angle = rnd.nextDouble() * Math.PI * 2;
            double dist = rnd.nextDouble() * radius * 0.8;
            double x = cx + Math.cos(angle) * dist;
            double y = cy + Math.sin(angle) * dist;
            double width = 50 + rnd.nextDouble() * 40;
            double depth = 50 + rnd.nextDouble() * 40;
            double height = 18 + rnd.nextDouble() * 40;
            int floors = 3 + rnd.nextInt(7);
            region.addBuilding(new Building(x, y, width, depth, height, floors, "synthetic-" + i));
        }
    }
}
