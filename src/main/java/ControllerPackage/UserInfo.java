package ControllerPackage;

import db.ConnectDb;
import db.DB;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class UserInfo {

    @FXML
    private Text firstName;
    @FXML
    private Text lastName;
    @FXML
    private Text userName;
    @FXML
    private TextField password;



    private int userId;
    private String oldPassword;




    //set info

    public void setInfo(String fName, String lName, String uName, String pword, int userId){
        firstName.setText(fName);
        lastName.setText(lName);
        userName.setText(uName);
        password.setText(pword);
        this.userId = userId;
        oldPassword = pword;
    }


//logic

    @FXML
    public void DeleteAccountLogic() throws SQLException {


        //use the user_id to delete every notes the user ever wrote
        String sql1 = "DELETE FROM userdata WHERE user_id = ?";
        PreparedStatement statement = ConnectDb.createStatement(DB.connect, sql1);
        statement.setInt(1,userId);

        int rowsAffected  = statement.executeUpdate();

        if(rowsAffected > 0){
            System.out.println("user's notes deleted");
        }


        String sql2 = "DELETE FROM loginsignup WHERE id = ?";

        PreparedStatement statement1 = ConnectDb.createStatement(DB.connect,sql2);
        statement1.setInt(1,userId);

        int rowsAffected1 = statement1.executeUpdate();
        if(rowsAffected1 > 0){
            System.out.println("User's Account successfully deleted");
        }

        new Thread(()-> {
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

    @FXML
    public void ChangePasswordLogic() throws SQLException{


        if(!password.getText().equals(oldPassword)) {

            String sql = "UPDATE loginsignup SET sPassword = ? WHERE sUserName = ?";
            PreparedStatement statement = ConnectDb.createStatement(DB.connect, sql);
            statement.setString(1, password.getText());
            statement.setString(2, userName.getText());

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Password has been changed");
            }
        }else{
            System.out.println("Password was not changed");
        }

    }


    @FXML
    public void GoBackLogic(){

        new Thread(() -> {

            // simulate loading time (optional)
            try {
                Thread.sleep(1500);
            } catch (Exception ignored) {
            }

            Platform.runLater(() -> {
                try {
                    System.out.println("Logging in");

                    //retrieve id

                    String sqlStatement = "SELECT id FROM loginsignup where sUserName = ?";

                    PreparedStatement ps = ConnectDb.createStatement(DB.connect, sqlStatement);
                    ps.setString(1,userName.getText().toLowerCase());

                    ResultSet result = ps.executeQuery();
                    int idIdentifier = 0;

                    if(result.next()){
                        idIdentifier = result.getInt("id");
                    }



                    FXMLLoader loader = new FXMLLoader(
                            getClass().getResource("/UserPage.fxml")
                    );

                    Parent root = loader.load();

                    UserPage user = loader.getController();
                    user.setUserId(idIdentifier);
                    user.setUserName(userName.getText().toLowerCase());
                    user.setDate(LocalDate.now());

                    String getNotes = "SELECT notes FROM userdata WHERE user_id = ? AND entry_date = ?";
                    PreparedStatement notes = ConnectDb.createStatement(DB.connect,getNotes);
                    notes.setInt(1,idIdentifier);
                    notes.setDate(2, Date.valueOf(LocalDate.now()));
                    ResultSet rSet = notes.executeQuery();

                    if(rSet.next()){
                        user.setNotes(rSet.getString("notes"));
                    }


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

