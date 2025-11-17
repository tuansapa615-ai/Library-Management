package com.project_2;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class library_Controller {

    @FXML
    private TextField adress;

    @FXML
    private TextField name_thuvien;

    @FXML
    private TextField phone;
    private Connection connection;
    private Connect connect;
    private PreparedStatement pst;

    public library_Controller() {
        connect = new Connect();
    }

    @FXML
    void submit(ActionEvent event) throws IOException {
        String name = name_thuvien.getText();
        int phoneNumber = Integer.parseInt(phone.getText());
        String address = adress.getText();

        connection = connect.getCn();

        try {
            String updateQuery = "UPDATE library SET name = ?, phone = ?, adress = ?";
            pst = connection.prepareStatement(updateQuery);
            pst.setString(1, name);
            pst.setInt(2, phoneNumber);
            pst.setString(3, address);
            int rowsAffected = pst.executeUpdate();

            if (rowsAffected > 0) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText("Library information updated successfully!");
                alert.showAndWait();

                Stage currentStage = (Stage) adress.getScene().getWindow();
                currentStage.close();

                FXMLLoader loader = new FXMLLoader(getClass().getResource("dashboard.fxml"));
                Parent root = loader.load();

                Scene scene = new Scene(root);
                Stage loginStage = new Stage();
                loginStage.setScene(scene);
                loginStage.show();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText(null);
                alert.setContentText("Failed to update library information!");
                alert.showAndWait();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("An error occurred while updating library information!");
            alert.showAndWait();
        } finally {
            try {
                if (pst != null) {
                    pst.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
