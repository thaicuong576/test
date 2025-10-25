package com.mycompany.mycoffeeshop;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        Parent root = loadFXML("Login_Win"); 
        scene = new Scene(root);
        
        stage.setTitle("MyCoffeeShop Management");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        Parent root = loadFXML(fxml);
        scene.setRoot(root);
        
        Stage stage = (Stage) scene.getWindow();

        if ("Main_Win".equals(fxml)) {

            stage.setMaximized(true); 
            stage.setResizable(true);
        } else {
            
            stage.setMaximized(false);
            stage.setResizable(false);
            stage.sizeToScene();
            stage.centerOnScreen(); 
        }
    }

    private static Parent loadFXML(String fxml) throws IOException {
        
        String fxmlPath = "/com/mycompany/mycoffeeshop/fxml/" + fxml + ".fxml";
        System.out.println("Loading FXML from: " + fxmlPath);
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxmlPath));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch(args);
    }
}