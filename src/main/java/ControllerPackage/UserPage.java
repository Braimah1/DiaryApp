package ControllerPackage;

import db.ConnectDb;
import db.DB;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;


public class UserPage {


    @FXML
    private DatePicker date;
    @FXML
    private TextArea notes;
    @FXML
    private Button save;
    @FXML
    private Button edit;
    @FXML
    private Button delete;
    @FXML
    private Button logout;
    @FXML
    private Button userinfo;
    @FXML
    private Text username;


    //important id for linking user

    private int userId;



    public void setUserId(int userId){
        this.userId = userId;
    }


    public void setUserName(String userName){
        username.setText(userName);
    }



    public void setDate(LocalDate today){
        date.setValue(today);
    }


    public void setNotes(String note){
        notes.setText(note);
    }

    //save button
    public void SaveLogic() throws SQLException {



        String sql1 = "SELECT 1 FROM userdata WHERE user_id = ? AND entry_date = ?";;
        PreparedStatement statement1 = ConnectDb.createStatement(DB.connect,sql1);
        statement1.setInt(1,userId);
        statement1.setDate(2,java.sql.Date.valueOf(date.getValue()));
        ResultSet rs = statement1.executeQuery();


        if(rs.next()){
            //update note

        String sql2 = "UPDATE userdata SET notes = ? WHERE user_id = ? AND entry_date = ?";
        PreparedStatement statement2 = ConnectDb.createStatement(DB.connect,sql2);
        statement2.setString(1,notes.getText());
        statement2.setInt(2,userId);
        statement2.setDate(3,java.sql.Date.valueOf(date.getValue()));

        int rowsAffected = statement2.executeUpdate();

        if(rowsAffected > 0){
            System.out.println("Your notes have been saved");
        }else{
            System.out.println("Failed to save notes");
        }


        }else {

            String sql = "INSERT INTO userdata(user_id,entry_date,notes) " +
                    "VALUES(?,?,?)";

            LocalDate selectedDate = date.getValue();
            java.sql.Date sqlDate = java.sql.Date.valueOf(selectedDate);

            PreparedStatement statement = ConnectDb.createStatement(DB.connect, sql);
            statement.setInt(1, userId);
            statement.setDate(2, sqlDate);
            statement.setString(3, notes.getText());

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Your notes have been saved");
            }
        }


    }


    public void DatePickLogic() throws SQLException {

        //user_id,entry_date
        String sql = "SELECT notes FROM userdata WHERE user_id = ? AND entry_date = ?";
        PreparedStatement statement = ConnectDb.createStatement(DB.connect, sql);
        statement.setInt(1, userId);
        statement.setDate(2,java.sql.Date.valueOf(date.getValue()));

        ResultSet rs = statement.executeQuery();
        if(rs.next()){
            notes.setText(rs.getString("notes"));
        }else{
            notes.setText("");
        }
    }

    //delete button
    public void DeleteLogic() throws SQLException{
        String sql = "DELETE FROM userdata WHERE user_id = ? AND entry_date = ?";
        PreparedStatement ps = ConnectDb.createStatement(DB.connect,sql);
        ps.setInt(1,userId);
        ps.setDate(2,java.sql.Date.valueOf(date.getValue()));
        int rowsAffected = ps.executeUpdate();
        if(rowsAffected > 0){
            notes.setText("");
            System.out.println("Note deleted");
        }else{
            System.out.println("No notes to delete");
        }
    }


    //logout button
    public void LogoutLogic(){
            System.out.println("Logging out, goodbye");
        new Thread(()->{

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


    //user info
    public void UserInfoLogic() throws SQLException {


        String sql = "SELECT * FROM loginsignup WHERE sUserName = ? ";
        PreparedStatement statement = ConnectDb.createStatement(DB.connect,sql);
        statement.setString(1, username.getText());

        ResultSet rs = statement.executeQuery();

        if(rs.next()){
            System.out.println("retrieving user info");
        }else{
            System.out.println("Error retrieving user info");
        }

        new Thread(()->{

            // simulate loading time (optional)
            try { Thread.sleep(1500); } catch (Exception ignored) {}

            Platform.runLater(() -> {
                try {
                    System.out.println("Switching to user info...");

                    FXMLLoader loader = new FXMLLoader(
                            getClass().getResource("/userInfo.fxml")
                    );

                    Parent root = loader.load();

                    UserInfo user = loader.getController();

                    user.setInfo(rs.getString("sFirstName"), rs.getString("sLastName"), rs.getString("sUserName"),rs.getString("sPassword"), userId);

                    Stage stage = (Stage) javafx.stage.Window.getWindows()
                            .filtered(Window::isShowing)
                            .get(0);

                    stage.setScene(new Scene(root));
                    stage.show();

                    System.out.println("Switched successfully");

                } catch (Exception e) {
                    System.out.println("USERINFO SCREEN FAILED");
                    e.printStackTrace();
                }
            });

        }).start();



    }































}
