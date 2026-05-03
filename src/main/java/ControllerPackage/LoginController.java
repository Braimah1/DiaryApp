package ControllerPackage;


import db.ConnectDb;
import db.DB;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;


public class LoginController {

    //sign up fields
    @FXML
    private TextField firstName;
    @FXML
    private TextField lastName;
    @FXML
    private TextField userName;
    @FXML
    private PasswordField password;
    @FXML
    private Button signUp;
    @FXML
    private Text signUpErrorMessage;


    //sign in fields
    @FXML
    private TextField sUserName;
    @FXML
    private PasswordField sPassword;
    @FXML
    private Text signInErrorMessage;
    @FXML
    private Button signIn;


    //String getters for sign up

    @FXML
    public String getFirstName() {
        return firstName.getText();
    }

    @FXML
    public String getLastName() {
        return lastName.getText();
    }

    @FXML
    public String getUserName() {
        return userName.getText();
    }

    @FXML
    public String getPassword() {
        return password.getText();
    }

    //setters for sign up
    @FXML
    public void setFirstName(String fName) {
        firstName.setText(fName);
    }

    @FXML
    public void setLastName(String lName) {
        lastName.setText(lName);
    }


    @FXML
    public void setUserName(String uName) {
        userName.setText(uName);
    }

    @FXML
    public void setPassword(String pWord) {
        password.setText(pWord);
    }


    //getters for Sign in

    public String getsUserName() {
        return sUserName.getText();
    }

    public String getsPassword() {
        return sPassword.getText();
    }

    //sign up logic
    @FXML
    public void SignUpLogic() throws SQLException {

        if (getFirstName().isEmpty() ||
                getLastName().isEmpty() ||
                getUserName().isEmpty() ||
                getPassword().isEmpty()) {
            signUpErrorMessage.setText("Please fill in the missing information");

        } else if (getPassword().length() < 8) {
            signUpErrorMessage.setText("Password should be 7+ characters long");
        } else {

            String sql = "SELECT 1 FROM loginsignup WHERE sUserName = ?";

            PreparedStatement ps = ConnectDb.createStatement(DB.connect, sql);
            ps.setString(1, getUserName().toLowerCase());
            ResultSet k = ps.executeQuery();


            boolean userNameExists = k.next();
            if (userNameExists) {
                signUpErrorMessage.setText("User name is taken, try a different one");
            } else {

                System.out.println("user name is available");
                sql = "INSERT INTO loginsignup(sFirstName,sLastName,sUserName,sPassword) " +
                        "VALUES(?,?,?,?);";
                PreparedStatement ps1 = ConnectDb.createStatement(DB.connect, sql);


                ps1.setString(1,getFirstName().toLowerCase());
                ps1.setString(2,getLastName().toLowerCase());
                ps1.setString(3,getUserName().toLowerCase());
                ps1.setString(4, getPassword());

                int row = ps1.executeUpdate();

                if (row == 1) {
                    System.out.println("Account has been created sucessfully");
                    setFirstName("");
                    setLastName("");
                    setUserName("");
                    setPassword("");
                    signUpErrorMessage.setText("Account successfully created");
                } else {
                    System.out.println("Account has not been created");
                }


            }
        }
    }


    //sign in logic


    @FXML
    public void SignInLogic() throws SQLException {

        if (getsUserName().isEmpty() || getsPassword().isEmpty()) {
            signInErrorMessage.setText("Please enter your credentials");
        } else {


            String sql = "SELECT * FROM loginsignup WHERE sUserName = ? AND sPassword = ?";
            PreparedStatement statement = ConnectDb.createStatement(DB.connect, sql);

            statement.setString(1, getsUserName().toLowerCase());
            statement.setString(2,getsPassword());

            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                signInErrorMessage.setFill(Color.GREEN);
                signInErrorMessage.setText("Login successful");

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
                            ps.setString(1,getsUserName().toLowerCase());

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
                            user.setUserName(getsUserName().toLowerCase());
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

            } else {
                signInErrorMessage.setText("Username or password is incorrect");
            }
        }

    }
}










