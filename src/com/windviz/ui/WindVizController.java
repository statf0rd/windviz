package com.windviz.ui;

import com.windviz.geo.CityModel;
import com.windviz.geo.CityModelLoader;
import com.windviz.geo.MeteoRepository;
import com.windviz.geo.RegionModel;
import com.windviz.geo.RegionModelBuilder;
import com.windviz.geo.WindFieldSource;
import com.windviz.simulation.FastCfdModel;
import com.windviz.simulation.SimulationResult;
import com.windviz.simulation.WindComputationService;
import com.windviz.visualization.MiniMapView;
import com.windviz.visualization.WindScene3D;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javax.imageio.ImageIO;

/**
 * Главный контроллер приложения: связывает карту, управление и визуализацию.
 */
public class WindVizController {

    private final BorderPane root = new BorderPane();
    private final MapPane mapPane = new MapPane();
    private final WindScene3D windScene = new WindScene3D();
    private final MiniMapView miniMapView = new MiniMapView();
    private final Label statusLabel = new Label("Выберите точку на карте");

    private final Slider radiusSlider = new Slider(400, 1000, 600);
    private final Slider directionSlider = new Slider(0, 360, 210);
    private final Slider speedSlider = new Slider(2, 15, 7);
    private final Slider sliceSlider = new Slider(5, 120, 35);

    private final ComboBox<MeteoRepository.WindPreset> presetComboBox = new ComboBox<>();

    private CityModel cityModel;
    private final RegionModelBuilder regionBuilder = new RegionModelBuilder();
    private final WindFieldSource windSource = new WindFieldSource(speedSlider.getValue(), directionSlider.getValue(), "User", 10);
    private final WindComputationService computationService = new WindComputationService(new FastCfdModel(80, 20));
    private SimulationResult lastResult;

    public WindVizController() {
        statusLabel.setPadding(new Insets(6));
        statusLabel.setTextAlignment(TextAlignment.LEFT);
        statusLabel.setStyle("-fx-background-color: #101728; -fx-text-fill: white;");

        root.setLeft(buildLeftPane());
        root.setCenter(buildScenePane());
        root.setRight(buildControlPanel());
        root.setBottom(statusLabel);

        mapPane.setOnSelectionChanged(this::onMapSelection);
        miniMapView.setSelection(0, 0);

        bindControls();
        loadCityModel();
        loadPresets();
    }

    private Parent buildLeftPane() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        Label title = new Label("Карта Санкт-Петербурга");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 16;");
        StackPane mapWrapper = new StackPane(mapPane);
        mapWrapper.setPrefSize(420, 420);
        mapWrapper.setStyle("-fx-background-color: #141b2c; -fx-padding: 6; -fx-border-color: #233554;");

        Button randomBtn = new Button("Случайная точка");
        randomBtn.setOnAction(e -> {
            double x = (Math.random() - 0.5) * 1800;
            double y = (Math.random() - 0.5) * 1800;
            Point2D world = new Point2D(x, y);
            mapPane.setSelection(world);
            onMapSelection(world);
        });

        VBox presetBox = new VBox(6);
        presetBox.getChildren().addAll(new Label("Метеосценарии"), presetComboBox);

        box.getChildren().addAll(title, mapWrapper, randomBtn, presetBox);
        VBox.setVgrow(mapWrapper, Priority.ALWAYS);
        box.setStyle("-fx-background-color: #0d1320;");
        return box;
    }

    private Parent buildScenePane() {
        StackPane center = new StackPane(windScene.getView());
        center.setPadding(new Insets(6));
        return center;
    }

    private Parent buildControlPanel() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: #0f1626;");

        VBox radius = labeledSlider("Радиус области, м", radiusSlider);
        VBox dir = labeledSlider("Направление ветра, °", directionSlider);
        VBox speed = labeledSlider("Скорость ветра, м/с", speedSlider);
        VBox slice = labeledSlider("Высота среза, м", sliceSlider);

        Button calcButton = new Button("Пересчитать поле");
        calcButton.setMaxWidth(Double.MAX_VALUE);
        calcButton.setOnAction(e -> runSimulation());

        Button exportButton = new Button("Экспорт PNG");
        exportButton.setMaxWidth(Double.MAX_VALUE);
        exportButton.setOnAction(e -> exportSnapshot());

        box.getChildren().addAll(radius, dir, speed, slice, calcButton, exportButton, new Label("Мини-карта"), miniMapView);
        return box;
    }

    private VBox labeledSlider(String label, Slider slider) {
        slider.setShowTickMarks(true);
        slider.setShowTickLabels(true);
        slider.setBlockIncrement(20);
        Label title = new Label(label);
        title.setStyle("-fx-text-fill: white;");
        VBox box = new VBox(4, title, slider);
        return box;
    }

    private void bindControls() {
        radiusSlider.valueProperty().addListener((obs, o, n) -> {
            mapPane.setSelectionRadius(n.doubleValue());
            miniMapView.setRegionRadius(n.doubleValue());
        });
        directionSlider.valueProperty().addListener((obs, o, n) -> {
            windSource.setDirection(n.doubleValue());
            if (lastResult != null) {
                runSimulation();
            }
        });
        speedSlider.valueProperty().addListener((obs, o, n) -> {
            windSource.setSpeed(n.doubleValue());
            if (lastResult != null) {
                runSimulation();
            }
        });
        windScene.sliceHeightProperty().bind(sliceSlider.valueProperty());

        windScene.getCameraController().azimuthProperty().addListener((obs, o, n) -> miniMapView.setCameraAzimuth(n.doubleValue()));
    }

    private void loadCityModel() {
        CityModelLoader loader = new CityModelLoader();
        cityModel = loader.loadCityModel(null);
        mapPane.setCityModel(cityModel);
        statusLabel.setText("Модель загружена: " + cityModel.getBuildings().size() + " зданий");
        Point2D center = new Point2D(0, 0);
        mapPane.setSelection(center);
        onMapSelection(center);
    }

    private void loadPresets() {
        MeteoRepository repo = new MeteoRepository();
        List<MeteoRepository.WindPreset> presets = repo.listPresets();
        presetComboBox.getItems().setAll(presets);
        presetComboBox.setCellFactory(list -> new MeteoCell());
        presetComboBox.setButtonCell(new MeteoCell());
        if (!presets.isEmpty()) {
            presetComboBox.getSelectionModel().selectFirst();
        }
        presetComboBox.setOnAction(e -> applyPreset(presetComboBox.getValue()));
    }

    private void applyPreset(MeteoRepository.WindPreset preset) {
        if (preset == null) {
            return;
        }
        windSource.setSpeed(preset.getSpeed());
        windSource.setDirection(preset.getDirection());
        windSource.setSourceName(preset.getStation().getName());
        directionSlider.setValue(preset.getDirection());
        speedSlider.setValue(preset.getSpeed());
        statusLabel.setText("Загружен сценарий: " + preset.getStation().getName() + " (" + preset.getSpeed() + " м/с)");
    }

    private void onMapSelection(Point2D point) {
        if (point == null) {
            return;
        }
        miniMapView.setSelection(point.getX(), point.getY());
        mapPane.setSelectionRadius(radiusSlider.getValue());
        runSimulation();
    }

    private void runSimulation() {
        Point2D selection = mapPane.getSelection();
        if (selection == null || cityModel == null) {
            statusLabel.setText("Сначала выберите точку на карте.");
            return;
        }

        RegionModel region = regionBuilder.buildRegion(cityModel, selection.getX(), selection.getY(), radiusSlider.getValue());
        lastResult = computationService.computeRegionField(region, windSource);
        windScene.displaySimulation(lastResult);
        statusLabel.setText("Построено " + region.getBuildings().size() + " зданий. Минимум/максимум скорости: " +
            String.format(Locale.US, "%.1f / %.1f м/с", minSpeed(lastResult.field()), maxSpeed(lastResult.field())));
    }

    private double minSpeed(com.windviz.simulation.WindField field) {
        double min = Double.MAX_VALUE;
        for (double[] row : field.getSpeeds()) {
            for (double v : row) {
                if (v < min) {
                    min = v;
                }
            }
        }
        return min;
    }

    private double maxSpeed(com.windviz.simulation.WindField field) {
        double max = -Double.MAX_VALUE;
        for (double[] row : field.getSpeeds()) {
            for (double v : row) {
                if (v > max) {
                    max = v;
                }
            }
        }
        return max;
    }

    private void exportSnapshot() {
        try {
            WritableImage image = windScene.snapshot();
            Path dir = Path.of("exports");
            Files.createDirectories(dir);
            String fileName = "windviz-" + System.currentTimeMillis() + ".png";
            File file = dir.resolve(fileName).toFile();
            ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", file);
            statusLabel.setText("Изображение сохранено: " + file.getAbsolutePath());
        } catch (IOException ex) {
            statusLabel.setText("Ошибка экспорта: " + ex.getMessage());
        }
    }

    public Parent getRoot() {
        return root;
    }

    /**
     * Пользовательская отрисовка элементов ComboBox.
     */
    private static class MeteoCell extends ListCell<MeteoRepository.WindPreset> {
        @Override
        protected void updateItem(MeteoRepository.WindPreset item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
            } else {
                String ts = DateTimeFormatter.ofPattern("dd MMM HH:mm").format(item.getTimestamp());
                setText(item.getStation().getName() + " • " + ts +
                    String.format(" • %.1f м/с • %.0f°", item.getSpeed(), item.getDirection()));
            }
        }
    }
}
