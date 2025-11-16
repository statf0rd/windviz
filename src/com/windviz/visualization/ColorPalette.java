package com.windviz.visualization;

import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;

/**
 * Цветовые шкалы для визуализации скорости/направления ветра.
 */
public final class ColorPalette {

    private ColorPalette() {
    }

    public static Color interpolateSpeed(double speed, double min, double max) {
        double t = (speed - min) / (max - min);
        if (Double.isNaN(t)) {
            t = 0;
        }
        t = Math.max(0.0, Math.min(1.0, t));
        // Берём градиент: голубой -> зелёный -> жёлтый -> красный
        if (t < 0.33) {
            return Color.CORNFLOWERBLUE.interpolate(Color.LIGHTGREEN, t / 0.33);
        } else if (t < 0.66) {
            return Color.LIGHTGREEN.interpolate(Color.GOLD, (t - 0.33) / 0.33);
        } else {
            return Color.GOLD.interpolate(Color.ORANGERED, (t - 0.66) / 0.34);
        }
    }

    public static PhongMaterial materialForSpeed(double speed, double min, double max) {
        Color color = interpolateSpeed(speed, min, max);
        PhongMaterial material = new PhongMaterial(color);
        material.setSpecularColor(Color.WHITE);
        material.setSpecularPower(32);
        return material;
    }
}
