package com.windviz.visualization;

import javafx.scene.canvas.ArcType;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Простейшая мини-карта: показывает радиус выбранной области и направление камеры.
 */
public class MiniMapView extends Canvas {

    private double regionRadius = 500;
    private double selectionX;
    private double selectionY;
    private double cameraAzimuth;

    public MiniMapView() {
        super(180, 180);
        draw();
    }

    public void setRegionRadius(double radius) {
        this.regionRadius = radius;
        draw();
    }

    public void setSelection(double x, double y) {
        this.selectionX = x;
        this.selectionY = y;
        draw();
    }

    public void setCameraAzimuth(double azimuth) {
        this.cameraAzimuth = azimuth;
        draw();
    }

    private void draw() {
        GraphicsContext gc = getGraphicsContext2D();
        gc.setFill(Color.rgb(18, 26, 40));
        gc.fillRect(0, 0, getWidth(), getHeight());

        gc.setStroke(Color.DARKSLATEBLUE);
        gc.setLineWidth(2);
        double margin = 10;
        double size = Math.min(getWidth(), getHeight()) - margin * 2;
        gc.strokeOval(margin, margin, size, size);

        gc.setFill(Color.web("#333355"));
        gc.fillOval(margin, margin, size, size);

        // точка выборки
        double cx = getWidth() / 2;
        double cy = getHeight() / 2;
        gc.setFill(Color.CORNFLOWERBLUE);
        gc.fillOval(cx - 4, cy - 4, 8, 8);

        // сектор камеры
        gc.setFill(Color.rgb(255, 255, 255, 0.15));
        double az = cameraAzimuth - 90;
        gc.fillArc(margin, margin, size, size, az - 15, 30, ArcType.ROUND);

        // стрелка направления ветра/камеры
        gc.setStroke(Color.ORANGERED);
        gc.setLineWidth(3);
        double arrowLen = size / 2;
        double rad = Math.toRadians(cameraAzimuth);
        double ax = cx + Math.sin(rad) * arrowLen * 0.8;
        double ay = cy - Math.cos(rad) * arrowLen * 0.8;
        gc.strokeLine(cx, cy, ax, ay);
        gc.strokeOval(ax - 3, ay - 3, 6, 6);

        gc.setFill(Color.WHITESMOKE);
        gc.fillText("R = " + (int) regionRadius + " м", margin + 6, getHeight() - 8);
    }
}
