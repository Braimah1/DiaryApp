package ControllerPackage;

import db.ConnectDb;
import db.DB;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Properties;

public class SplashController {


    public SplashController(){

    }


    @FXML
    public void initialize() {

        System.out.println("This is running");

        new Thread(() -> {

            ConnectDb conn = new ConnectDb();
            conn.loadDriver();

            Properties props = new Properties();
            try {
                props.load(new FileInputStream("db.properties"));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            String url = props.getProperty("db.url");
            String username = props.getProperty("db.username");
            String password = props.getProperty("db.password");
            DB.connect = conn.connectToDb(url, username, password);

            System.out.println(DB.connect != null ? "Database Loaded!" : "Database failed");

            // simulate loading time (optional)
            try { Thread.sleep(1500); } catch (Exception ignored) {}

            Platform.runLater(() -> {
                try {
                    System.out.println("Switching to login...");

                    FXMLLoader loader = new FXMLLoader(
                            getClass().getResource("/loginController.fxml")
                    );

                    Parent root = loader.load();

                    Stage stage = (Stage) javafx.stage.Window.getWindows()
                            .filtered(Window::isShowing)
                            .get(0);

                    stage.setScene(new Scene(root));
                    stage.show();

                    System.out.println("Switched successfully");

                } catch (Exception e) {
                    System.out.println("LOGIN SCREEN FAILED");
                    e.printStackTrace();
                }
            });

        }).start();
    }
}
