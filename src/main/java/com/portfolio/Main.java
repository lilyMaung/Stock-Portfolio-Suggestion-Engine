package com.portfolio;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        Dashboard dashboard = new Dashboard();

        Scene scene = new Scene(
                dashboard.createView(), 1200, 800);

        scene.getStylesheets().add(
                getClass().getResource("/style.css")
                        .toExternalForm());

        stage.setTitle("Stock Portfolio Suggestion Engine");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
