/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.project_2;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.stage.Stage;

/**
 *
 * @author acer
 */
public class Navbar_Controller {

    @FXML
    private Button Issue_book;

    @FXML
    private Label label_name;

    @FXML
    private Button Book_management;

    @FXML
    private Button Borrow_return;

    @FXML
    private Button Category_management;

    @FXML
    private Button Manage_member;

    @FXML
    private Button logout_Btn;

    private Connection connection;
    private Connect connect;
    private PreparedStatement pst;
    

    public void initialize() {
        connect = new Connect();
        connection = connect.getCn();

        try {
            String query = "SELECT FullName FROM users WHERE UserID = ?";

            pst = connection.prepareStatement(query);
            pst.setInt(1, SharedData.getUserID());
            ResultSet resultSet = pst.executeQuery();
            if (resultSet.next()) {
                String fullName = resultSet.getString("FullName");
                label_name.setText(fullName);
            }

            pst.close();
            connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void Book_management(ActionEvent event) throws IOException {
        Stage currentStage = (Stage) Book_management.getScene().getWindow();
        currentStage.hide();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("Book_manager.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        Stage loginStage = new Stage();
        loginStage.setScene(scene);
        loginStage.show();
    }

    @FXML
    void Category_management(ActionEvent event) throws IOException {
        Stage currentStage = (Stage) Book_management.getScene().getWindow();
        currentStage.hide();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("Category_manager.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        Stage loginStage = new Stage();
        loginStage.setScene(scene);
        loginStage.show();
    }

    @FXML
    void Manage_member(ActionEvent event) throws IOException {
        Stage currentStage = (Stage) Book_management.getScene().getWindow();
        currentStage.hide();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("member_manger.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        Stage loginStage = new Stage();
        loginStage.setScene(scene);
        loginStage.show();
    }

    @FXML
    void handleLogout(ActionEvent event) throws IOException {
        Stage currentStage = (Stage) logout_Btn.getScene().getWindow();
        currentStage.hide();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("login.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        Stage loginStage = new Stage();
        loginStage.setScene(scene);
        loginStage.show();
    }

    @FXML
    void Issue_book(ActionEvent event) throws IOException {
        Stage currentStage = (Stage) Book_management.getScene().getWindow();
        currentStage.hide();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("issue_books.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        Stage loginStage = new Stage();
        loginStage.setScene(scene);
        loginStage.show();
    }

    @FXML
    void returnBook_management(ActionEvent event) throws IOException {
        Stage currentStage = (Stage) Book_management.getScene().getWindow();
        currentStage.hide();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("return_book.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        Stage loginStage = new Stage();
        loginStage.setScene(scene);
        loginStage.show();
    }

    @FXML
    void dashboard(ActionEvent event) throws IOException {
        Stage currentStage = (Stage) Book_management.getScene().getWindow();
        currentStage.hide();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("dashboard.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        Stage loginStage = new Stage();
        loginStage.setScene(scene);
        loginStage.show();
    }

    @FXML
    void TB_returns(ActionEvent event) throws IOException {
        Stage currentStage = (Stage) Book_management.getScene().getWindow();
        currentStage.hide();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("returns.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        Stage loginStage = new Stage();
        loginStage.setScene(scene);
        loginStage.show();
    }
}
