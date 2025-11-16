package com.windviz.ui;

import com.windviz.geo.Building;
import com.windviz.geo.CityModel;
import java.util.function.Consumer;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

/**
 * Простейшая интерактивная "карта" центра города.
 */
public class MapPane extends Pane {

    private static final double WORLD_SIZE = 2500; // метры (ширина области)

    private final Canvas canvas = new Canvas(420, 420);
    private CityModel cityModel;
    private Point2D selection;
    private double selectionRadius = 500;
    private Consumer<Point2D> onSelectionChanged;

    public MapPane() {
        getChildren().add(canvas);
        canvas.setOnMouseClicked(e -> {
            Point2D world = screenToWorld(e.getX(), e.getY());
            selection = world;
            if (onSelectionChanged != null) {
                onSelectionChanged.accept(world);
            }
            redraw();
        });

        widthProperty().addListener((obs, o, n) -> layoutCanvas());
        heightProperty().addListener((obs, o, n) -> layoutCanvas());
        redraw();
    }

    private void layoutCanvas() {
        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());
        redraw();
    }

    public void setCityModel(CityModel cityModel) {
        this.cityModel = cityModel;
        redraw();
    }

    public void setSelectionRadius(double radius) {
        this.selectionRadius = radius;
        redraw();
    }

    public void setOnSelectionChanged(Consumer<Point2D> listener) {
        this.onSelectionChanged = listener;
    }

    public Point2D getSelection() {
        return selection;
    }

    public void setSelection(Point2D point) {
        this.selection = point;
        redraw();
    }

    private void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.rgb(20, 27, 40));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        drawRiver(gc);
        drawGrid(gc);
        drawBuildings(gc);
        drawSelection(gc);
    }

    private void drawRiver(GraphicsContext gc) {
        gc.setFill(Color.rgb(15, 64, 104));
        double h = canvas.getHeight();
        double w = canvas.getWidth();
        gc.fillPolygon(new double[]{0, w * 0.4, w * 0.7, w},
            new double[]{h * 0.35, h * 0.30, h * 0.45, h * 0.4}, 4);
        gc.fillPolygon(new double[]{w * 0.2, w * 0.3, w * 0.7, w * 0.9},
            new double[]{h * 0.65, h * 0.58, h * 0.68, h * 0.62}, 4);
    }

    private void drawGrid(GraphicsContext gc) {
        gc.setStroke(Color.rgb(70, 80, 95));
        gc.setLineWidth(0.6);
        double step = 80;
        for (double x = 0; x < canvas.getWidth(); x += step) {
            gc.strokeLine(x, 0, x, canvas.getHeight());
        }
        for (double y = 0; y < canvas.getHeight(); y += step) {
            gc.strokeLine(0, y, canvas.getWidth(), y);
        }
    }

    private void drawBuildings(GraphicsContext gc) {
        if (cityModel == null) {
            return;
        }
        gc.setFill(Color.rgb(204, 216, 228, 0.8));
        for (Building building : cityModel.getBuildings()) {
            Point2D p = worldToScreen(building.getX(), building.getY());
            double width = building.getWidth() / WORLD_SIZE * canvas.getWidth();
            double height = building.getDepth() / WORLD_SIZE * canvas.getHeight();
            gc.fillRect(p.getX() - width / 2, p.getY() - height / 2, width, height);
        }
    }

    private void drawSelection(GraphicsContext gc) {
        if (selection == null) {
            return;
        }
        Point2D p = worldToScreen(selection.getX(), selection.getY());
        double radiusPx = selectionRadius / WORLD_SIZE * canvas.getWidth();
        gc.setStroke(Color.ORANGERED);
        gc.setLineWidth(2);
        gc.strokeOval(p.getX() - radiusPx, p.getY() - radiusPx, radiusPx * 2, radiusPx * 2);

        gc.setFill(Color.ORANGERED);
        gc.fillOval(p.getX() - 4, p.getY() - 4, 8, 8);
    }

    private Point2D worldToScreen(double x, double y) {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        double sx = (x + WORLD_SIZE / 2) / WORLD_SIZE * w;
        double sy = (y + WORLD_SIZE / 2) / WORLD_SIZE * h;
        return new Point2D(sx, sy);
    }

    private Point2D screenToWorld(double sx, double sy) {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        double x = (sx / w) * WORLD_SIZE - WORLD_SIZE / 2;
        double y = (sy / h) * WORLD_SIZE - WORLD_SIZE / 2;
        return new Point2D(x, y);
    }
}
