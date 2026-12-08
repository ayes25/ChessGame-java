package gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ChessBoardApp extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws Exception {

        System.out.println("CHESS APP STARTED");

        Parent root = loadFXML("main_menu");

        scene = new Scene(root, 560, 680);

        stage.setTitle("Chess Game");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();

        System.out.println("CHESS WINDOW DISPLAYED");
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(
            ChessBoardApp.class.getResource("/gui/" + fxml + ".fxml")
        );
        return loader.load();
    }

    public static void main(String[] args) {
        launch(args);
    }
}