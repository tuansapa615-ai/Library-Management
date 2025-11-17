package com.project_2;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class SignUp_Controller {

    @FXML
    private Hyperlink su_btn_login;

    @FXML
    private Button su_btn_regis;

    @FXML
    private PasswordField su_password;

    @FXML
    private TextField su_username;

    @FXML
    private TextField email;

    @FXML
    private TextField fullname;

    @FXML
    private ComboBox<String> role;

    private Connection connection;
    private Connect connect;
    private PreparedStatement pst;

    public void initialize() {
        connect = new Connect();
        ObservableList<String> roles = FXCollections.observableArrayList();
        role.setItems(roles);
    }

    @FXML
    void handleLoginAction(ActionEvent actionEvent) throws IOException {
        su_btn_regis.getScene().getWindow().hide();
        Stage login = new Stage();
        Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
        Scene scene = new Scene(root);
        login.setScene(scene);
        login.show();
    }

    @FXML
    void handleSignupAction(ActionEvent event) {
        String name_text = fullname.getText();
        String username_text = su_username.getText();
        String password_text = su_password.getText();
        String email_text = email.getText();
//        roles.add("Admin");
//        roles.add("User");
//        String role_text = role.getValue();

        assert name_text != null;
        assert username_text != null;
        assert password_text != null;
        assert email_text != null;
//        assert role_text != null;

        connection = connect.getCn();

        try {
            String checkUserQuery = "SELECT * FROM users WHERE Username = ?";
            pst = connection.prepareStatement(checkUserQuery);
            pst.setString(1, username_text);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Đăng ký không thành công");
                alert.setHeaderText(null);
                alert.setContentText("Username already exists. Please choose another username.");
                alert.showAndWait();
            } else {
                String hashedPassword = hashPassword(password_text);
                if (hashedPassword != null) {
//                    String insertQuery = "INSERT INTO users (FullName, Username, Password, Email, Role) VALUES (?, ?, ?, ?, ?)";
                    String insertQuery = "INSERT INTO users (FullName, Username, Password, Email) VALUES (?, ?, ?, ?)";
                    pst = connection.prepareStatement(insertQuery);
                    pst.setString(1, name_text);
                    pst.setString(2, username_text);
                    pst.setString(3, hashedPassword);
                    pst.setString(4, email_text);
//                    pst.setString(5, role_text);
                    pst.executeUpdate();
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Đăng ký thành công");
                    alert.setHeaderText(null);
                    alert.setContentText("You have successfully registered. Please log in.");
                    alert.showAndWait();

                    su_btn_regis.getScene().getWindow().hide();
                    Stage login = new Stage();
                    Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
                    Scene scene = new Scene(root);
                    login.setScene(scene);
                    login.show();
                } else {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Lỗi");
                    alert.setHeaderText(null);
                    alert.setContentText("An error occurred while encrypting the password. Please try again later.");
                    alert.showAndWait();
                }
            }

            rs.close();
            pst.close();
            connection.close();
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] hashedBytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(Integer.toString((b & 0xff) + 0x100, 16).substring(1));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return null;
    }

}
