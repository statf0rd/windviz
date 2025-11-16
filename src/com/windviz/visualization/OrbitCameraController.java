package com.windviz.visualization;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.Node;
import javafx.scene.PerspectiveCamera;
import javafx.scene.input.MouseButton;
import javafx.scene.input.ScrollEvent;
import javafx.scene.transform.Rotate;

/**
 * Простейший контроллер обзора 3D сцены.
 */
public class OrbitCameraController {

    private final PerspectiveCamera camera;
    private final DoubleProperty azimuth = new SimpleDoubleProperty(45);
    private final DoubleProperty elevation = new SimpleDoubleProperty(-35);
    private final DoubleProperty distance = new SimpleDoubleProperty(1200);

    private double lastX;
    private double lastY;
    private final Rotate elevationRotate = new Rotate(0, Rotate.X_AXIS);
    private final Rotate azimuthRotate = new Rotate(0, Rotate.Y_AXIS);

    public OrbitCameraController(PerspectiveCamera camera, Node eventNode) {
        this.camera = camera;
        configureCamera();
        hookEvents(eventNode);
    }

    private void configureCamera() {
        camera.setNearClip(0.5);
        camera.setFarClip(10000);
        camera.getTransforms().setAll(elevationRotate, azimuthRotate);
        updateCamera();

        azimuth.addListener((obs, oldVal, newVal) -> updateCamera());
        elevation.addListener((obs, oldVal, newVal) -> updateCamera());
        distance.addListener((obs, oldVal, newVal) -> updateCamera());
    }

    private void hookEvents(Node node) {
        node.setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                lastX = e.getSceneX();
                lastY = e.getSceneY();
            }
        });
        node.setOnMouseDragged(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                double dx = e.getSceneX() - lastX;
                double dy = e.getSceneY() - lastY;
                lastX = e.getSceneX();
                lastY = e.getSceneY();
                azimuth.set((azimuth.get() + dx * 0.3) % 360);
                elevation.set(clamp(elevation.get() + dy * 0.3, -85, -5));
            }
        });
        node.addEventFilter(ScrollEvent.SCROLL, e -> {
            double zoom = distance.get() + e.getDeltaY() * -2;
            distance.set(clamp(zoom, 300, 2500));
        });
    }

    private void updateCamera() {
        double azRad = Math.toRadians(azimuth.get());
        double elRad = Math.toRadians(elevation.get());
        double dist = distance.get();

        double x = dist * Math.cos(elRad) * Math.sin(azRad);
        double y = dist * Math.sin(elRad);
        double z = dist * Math.cos(elRad) * Math.cos(azRad);

        camera.setTranslateX(x);
        camera.setTranslateY(-y);
        camera.setTranslateZ(-z);

        elevationRotate.setAngle(-elevation.get());
        azimuthRotate.setAngle(-azimuth.get());
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public PerspectiveCamera getCamera() {
        return camera;
    }

    public DoubleProperty azimuthProperty() {
        return azimuth;
    }

    public DoubleProperty elevationProperty() {
        return elevation;
    }

    public DoubleProperty distanceProperty() {
        return distance;
    }
}
