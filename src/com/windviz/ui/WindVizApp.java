package com.windviz.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class WindVizApp extends Application {

    @Override
    public void start(Stage stage) {
        WindVizController controller = new WindVizController();
        Scene scene = new Scene(controller.getRoot(), 1400, 820);
        stage.setTitle("WindViz — городской ветровой симулятор");
        stage.setScene(scene);
        stage.show();
    }

    public static void launchApp(String[] args) {
        launch(args);
    }
}
