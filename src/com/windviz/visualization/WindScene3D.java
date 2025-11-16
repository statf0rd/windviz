package com.windviz.visualization;

import com.windviz.geo.Building;
import com.windviz.geo.RegionModel;
import com.windviz.simulation.SimulationResult;
import com.windviz.simulation.WindField;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.Cylinder;
import javafx.scene.transform.Rotate;

/**
 * 3D сцена с визуализацией зданий и поля ветра.
 */
public class WindScene3D {

    private final StackPane view = new StackPane();
    private final Group root3D = new Group();
    private final Group groundGroup = new Group();
    private final Group buildingsGroup = new Group();
    private final Group windGroup = new Group();
    private final Box slicePlane = new Box(800, 2, 800);
    private final PerspectiveCamera camera = new PerspectiveCamera(true);
    private final OrbitCameraController cameraController;
    private final DoubleProperty sliceHeight = new SimpleDoubleProperty(40);

    public WindScene3D() {
        root3D.getChildren().addAll(groundGroup, buildingsGroup, windGroup, slicePlane);
        SubScene subScene = new SubScene(root3D, 1000, 800, true, SceneAntialiasing.BALANCED);
        subScene.setFill(Color.rgb(8, 12, 22));
        subScene.setCamera(camera);
        view.getChildren().add(subScene);
        view.setStyle("-fx-background-color: linear-gradient(#040b16, #0b1726);");

        subScene.widthProperty().bind(view.widthProperty());
        subScene.heightProperty().bind(view.heightProperty());

        cameraController = new OrbitCameraController(camera, view);

        setupLights();
        configureSlicePlane();
    }

    private void setupLights() {
        AmbientLight ambient = new AmbientLight(Color.color(0.4, 0.4, 0.5));
        PointLight sun = new PointLight(Color.WHITE);
        sun.setTranslateX(-600);
        sun.setTranslateY(-600);
        sun.setTranslateZ(-400);
        PointLight fill = new PointLight(Color.color(0.5, 0.6, 0.8));
        fill.setTranslateX(600);
        fill.setTranslateY(-300);
        fill.setTranslateZ(400);
        root3D.getChildren().addAll(ambient, sun, fill);
    }

    private void configureSlicePlane() {
        slicePlane.setMaterial(new PhongMaterial(Color.rgb(255, 255, 255, 0.08)));
        slicePlane.getTransforms().add(new Rotate(0, Rotate.Y_AXIS));
        slicePlane.setTranslateY(-sliceHeight.get());
        sliceHeight.addListener((obs, oldVal, newVal) -> slicePlane.setTranslateY(-newVal.doubleValue()));
    }

    public void displaySimulation(SimulationResult result) {
        RegionModel region = result.region();
        slicePlane.setWidth(region.getRadius() * 2);
        slicePlane.setDepth(region.getRadius() * 2);
        buildGround(region);
        buildBuildings(region);
        buildWindVectors(result);
    }

    private void buildGround(RegionModel region) {
        groundGroup.getChildren().clear();
        double size = region.getRadius() * 2;
        Box ground = new Box(size, 2, size);
        ground.setTranslateY(-region.getBaseElevation());
        ground.setMaterial(new PhongMaterial(Color.rgb(30, 60, 80)));
        groundGroup.getChildren().add(ground);
    }

    private void buildBuildings(RegionModel region) {
        buildingsGroup.getChildren().clear();
        double centerX = region.getCenterX();
        double centerY = region.getCenterY();

        for (Building b : region.getBuildings()) {
            Box box = new Box(b.getWidth(), b.getHeight(), b.getDepth());
            double translateX = b.getX() - centerX;
            double translateZ = b.getY() - centerY;
            box.setTranslateX(translateX);
            box.setTranslateZ(translateZ);
            box.setTranslateY(-(region.getBaseElevation() + b.getHeight() / 2));
            double hue = 190 + (b.getFloors() * 4);
            Color base = Color.hsb(hue, 0.5, 0.8);
            box.setMaterial(new PhongMaterial(base));
            buildingsGroup.getChildren().add(box);
        }
    }

    private void buildWindVectors(SimulationResult result) {
        windGroup.getChildren().clear();
        WindField field = result.field();
        double centerX = result.region().getCenterX();
        double centerY = result.region().getCenterY();
        double sliceY = sliceHeight.get();
        double baseSpeed = result.source().getSpeed();
        double min = 0;
        double max = Math.max(baseSpeed * 1.4, baseSpeed + 2);

        int step = Math.max(1, field.getGridSize() / 30);
        for (int x = 0; x < field.getGridSize(); x += step) {
            for (int y = 0; y < field.getGridSize(); y += step) {
                double speed = field.valueAt(x, y);
                if (Double.isNaN(speed)) {
                    continue;
                }
                Node arrow = createWindArrow(speed, min, max);
                double worldX = field.getOriginX() + x * field.getCellSize() - centerX;
                double worldZ = field.getOriginY() + y * field.getCellSize() - centerY;
                arrow.setTranslateX(worldX);
                arrow.setTranslateZ(worldZ);
                arrow.setTranslateY(-sliceY);
                double yaw = 180 - result.source().getDirection();
                arrow.getTransforms().add(new Rotate(yaw, Rotate.Y_AXIS));
                windGroup.getChildren().add(arrow);
            }
        }
    }

    private Node createWindArrow(double speed, double min, double max) {
        double length = 40 + speed * 6;
        double radius = 3 + Math.max(0, speed - min) * 0.4;
        Cylinder shaft = new Cylinder(radius, length * 0.7);
        shaft.getTransforms().add(new Rotate(90, Rotate.X_AXIS));
        PhongMaterial material = ColorPalette.materialForSpeed(speed, min, max);
        shaft.setMaterial(material);

        Cylinder head = new Cylinder(radius * 1.4, length * 0.3);
        head.getTransforms().add(new Rotate(90, Rotate.X_AXIS));
        head.setTranslateZ(length * 0.4);
        head.setMaterial(material);

        Group group = new Group(shaft, head);
        return group;
    }

    public StackPane getView() {
        return view;
    }

    public OrbitCameraController getCameraController() {
        return cameraController;
    }

    public DoubleProperty sliceHeightProperty() {
        return sliceHeight;
    }

    public WritableImage snapshot() {
        return view.snapshot(null, null);
    }
}
