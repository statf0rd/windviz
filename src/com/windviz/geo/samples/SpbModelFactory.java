package com.windviz.geo.samples;

import com.windviz.geo.Building;
import com.windviz.geo.CityModel;
import java.util.Random;

/**
 * Встроенный набор данных по центру Санкт-Петербурга.
 * Позволяет запускать приложение без реальных OSM/DEM файлов.
 */
public final class SpbModelFactory {

    private SpbModelFactory() {
    }

    private record BuildingDef(double x, double y, double w, double d, double h, int floors, String name) {
    }

    private static final BuildingDef[] LANDMARKS = new BuildingDef[]{
        new BuildingDef(0, 0, 160, 120, 32, 3, "Winter Palace"),
        new BuildingDef(140, -40, 120, 60, 28, 4, "General Staff"),
        new BuildingDef(-120, -80, 110, 90, 55, 5, "Admiralty"),
        new BuildingDef(-50, 220, 90, 110, 35, 4, "Saint Isaac's Cathedral base"),
        new BuildingDef(320, 220, 80, 50, 24, 3, "Hermitage Theater"),
        new BuildingDef(420, 140, 130, 70, 32, 6, "New Holland"),
        new BuildingDef(500, -40, 80, 40, 25, 5, "Mariinsky"),
        new BuildingDef(-320, -100, 150, 80, 27, 5, "Dvortsovaya emb."),
        new BuildingDef(-420, 140, 130, 70, 31, 5, "Moyka emb."),
        new BuildingDef(260, -210, 100, 90, 42, 8, "Nevsky Prospect block 1"),
        new BuildingDef(260, -350, 100, 90, 40, 8, "Nevsky Prospect block 2"),
        new BuildingDef(110, -350, 110, 80, 41, 7, "Nevsky Prospect block 3"),
        new BuildingDef(-40, -350, 100, 80, 39, 7, "Nevsky Prospect block 4"),
        new BuildingDef(-190, -350, 80, 90, 34, 6, "Nevsky Prospect block 5"),
        new BuildingDef(-340, -350, 90, 90, 35, 6, "Nevsky Prospect block 6"),
    };

    public static CityModel createSampleDowntownModel() {
        CityModel model = new CityModel("Saint Petersburg (sample)", 8.0);
        for (BuildingDef def : LANDMARKS) {
            model.addBuilding(toBuilding(def));
        }
        addGridBlocks(model);
        return model;
    }

    private static Building toBuilding(BuildingDef def) {
        return new Building(def.x, def.y, def.w, def.d, def.h, def.floors, def.name);
    }

    private static void addGridBlocks(CityModel model) {
        Random rnd = new Random(42);
        double spacing = 140;
        for (int gx = -4; gx <= 4; gx++) {
            for (int gy = -4; gy <= 4; gy++) {
                if (Math.abs(gx) < 2 && Math.abs(gy) < 2) {
                    continue; // уже занято достопримечательностями
                }
                double centerX = gx * spacing + (rnd.nextDouble() * 40 - 20);
                double centerY = gy * spacing + (rnd.nextDouble() * 40 - 20);
                double width = 60 + rnd.nextDouble() * 50;
                double depth = 60 + rnd.nextDouble() * 50;
                double height = 20 + rnd.nextDouble() * 25;
                int floors = (int) Math.round(height / 3.5);
                String name = "Block " + gx + ":" + gy;
                model.addBuilding(new Building(centerX, centerY, width, depth, height, floors, name));
            }
        }
    }
}
