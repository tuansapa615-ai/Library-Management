package com.project_2;

import java.io.IOException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;

import java.sql.*;
import java.time.LocalDate;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class returns_Controller {

    @FXML
    private ImageView Return_navbar;

    @FXML
    private TableColumn<returns, Integer> loanDetailID;

    @FXML
    private TableColumn<returns, Integer> lateDate;

    @FXML
    private TableColumn<returns, Float> price;

    @FXML
    private TableColumn<returns, Date> returnDate;

    @FXML
    private TableColumn<returns, Integer> returnID;

    @FXML
    private TableView<returns> rereturnsTable;

    @FXML
    private DatePicker searchDATE;
    
    @FXML
    private Button Cancel;

    public void initialize() {
        // Retrieve data from the database and populate the table
        loadDataFromDatabase();
    }

    @FXML
    void handlereturn(MouseEvent event) {
        try {
            Stage currentStage = (Stage) Return_navbar.getScene().getWindow();
            currentStage.hide();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("Navbar.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            Stage loginStage = new Stage();
            loginStage.setScene(scene);
            loginStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void searchDATE(ActionEvent event) {
        LocalDate selectedDate = searchDATE.getValue();
        if (selectedDate != null) {
            try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("SELECT * FROM returns WHERE ReturnDate = ?")) {
                pst.setDate(1, Date.valueOf(selectedDate));
                ResultSet resultSet = pst.executeQuery();

                ObservableList<returns> returnList = FXCollections.observableArrayList();
                while (resultSet.next()) {
                    int returnID = resultSet.getInt("ReturnID");
                    Float fineAmount = resultSet.getFloat("FineAmount");
                    int lateDays = resultSet.getInt("LateDays");
                    int loanDetailID = resultSet.getInt("LoanDetailID");
                    Date returnDate = resultSet.getDate("ReturnDate");

                    returns returnItem = new returns(returnID, fineAmount, lateDays, returnDate, loanDetailID);
                    returnList.add(returnItem);
                }

                rereturnsTable.setItems(returnList);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            loadDataFromDatabase();
        }
    }

    private void loadDataFromDatabase() {
        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("SELECT * FROM returns"); ResultSet resultSet = pst.executeQuery()) {
            ObservableList<returns> returnList = FXCollections.observableArrayList();

            while (resultSet.next()) {
                int returnID = resultSet.getInt("ReturnID");
                Float fineAmount = resultSet.getFloat("FineAmount");
                int lateDays = resultSet.getInt("LateDays");
                int loanDetailID = resultSet.getInt("LoanDetailID");
                Date returnDate = resultSet.getDate("ReturnDate");

                returns returnItem = new returns(returnID, fineAmount, lateDays, returnDate, loanDetailID);
                returnList.add(returnItem);
            }

            rereturnsTable.setItems(returnList);
            returnID.setCellValueFactory(new PropertyValueFactory<>("returnID"));
            returnDate.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
            price.setCellValueFactory(new PropertyValueFactory<>("fineAmount"));
            lateDate.setCellValueFactory(new PropertyValueFactory<>("lateDays"));
            loanDetailID.setCellValueFactory(new PropertyValueFactory<>("loanDetailID"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    @FXML
    void Cancel(ActionEvent event) {
        loadDataFromDatabase();
        rereturnsTable.getSelectionModel().clearSelection();
    }
  
}
