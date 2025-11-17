package com.project_2;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class Login_Controller {

    @FXML
    private Button btn_login;

    @FXML
    private Hyperlink btn_regis;

    @FXML
    private PasswordField password;

    @FXML
    private TextField username;

    private Connection connection;
    private Connect connect;
    private PreparedStatement pst;

    public void initialize() {
        connect = new Connect();
    }

    @FXML
    public void handleSignupButton(javafx.event.ActionEvent actionEvent) throws IOException {
        btn_login.getScene().getWindow().hide();
        Stage signup = new Stage();
        Parent root = FXMLLoader.load(getClass().getResource("SignUp.fxml"));
        Scene scene = new Scene(root);
        signup.setScene(scene);
        signup.show();
    }

    @FXML
    void handleLoginButton(ActionEvent event) throws IOException {
        connection = connect.getCn();
        String query = "SELECT * FROM users WHERE Username = ? AND Password = sha1(?)";

        try {
            pst = connection.prepareStatement(query);
            pst.setString(1, username.getText());
            pst.setString(2, password.getText());
            ResultSet rs = pst.executeQuery();
//            int count = 0;
//            while (rs.next()) {
//                String role = rs.getString("role");
//                switch (role) {
//                    case "Admin":
//                        count = 1;
//                        break;
//                    case "user":
//                        count = 2;
//                        break;
//                    default:
//                        System.out.println("If you do not have the correct authority, you will not be able to access!!");
//                        break;
//                }
//            }
//
//            if (count == 1) {
//                btn_login.getScene().getWindow().hide();
//                Stage adminHome = new Stage();
//                Parent root = FXMLLoader.load(getClass().getResource("Navbar.fxml"));
//                Scene scene = new Scene(root);
//                adminHome.setScene(scene);
//                adminHome.show();
//            } else if (count == 2) {
//                btn_login.getScene().getWindow().hide();
//                Stage userHome = new Stage();
//                Parent root = FXMLLoader.load(getClass().getResource("muonsach.fxml"));
//                Scene scene = new Scene(root);
//                userHome.setScene(scene);
//                userHome.show();
//            } else {
//                OptionPane("Username or Password is not Correct", "Error Message");
//            }
            if (rs.next()) {
                int userID = rs.getInt("UserID");
                SharedData.setUserID(userID);
                btn_login.getScene().getWindow().hide();
                Stage adminHome = new Stage();
                Parent root = FXMLLoader.load(getClass().getResource("Navbar.fxml"));
                Scene scene = new Scene(root);
                adminHome.setScene(scene);
                adminHome.show();
            } else {
                OptionPane("Username or Password is not Correct", "Error Message");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void OptionPane(String message, String title) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initStyle(StageStyle.UTILITY);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
