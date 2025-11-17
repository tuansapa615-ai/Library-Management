/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.project_2;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

/**
 *
 * @author acer
 */
public class return_controller {

    @FXML
    private TableView<loans> Issue;

    @FXML
    private TableColumn<loans, Integer> IssueID;

    @FXML
    private TableColumn<loans, Integer> memberID;

    @FXML
    private TableColumn<loans, Date> date_issue;

    @FXML
    private TableColumn<loans, Date> date_return;
    @FXML
    private ImageView Return_navbar;

    @FXML
    private TableView<loandetails> details;

    @FXML
    private TableColumn<loandetails, Integer> LoanID;

    @FXML
    private TableColumn<loandetails, Integer> bookid;

    @FXML
    private TableColumn<loandetails, String> bookname;

    @FXML
    private Button handleSubmit;

    @FXML
    private Label loan_return_date;

    @FXML
    private Label member_ID;

    @FXML
    private Label price;

    @FXML
    private DatePicker return_date;

    private int bookID;
    private int loanID;

    public void initialize() {
        loadLoanData();
        Issue.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        Issue.setOnMouseClicked(this::handleIssueSelection);
        return_date.setOnAction(this::handleReturnDateSelection);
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

    private void loadLoanData() {
        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("SELECT * FROM loans"); ResultSet resultSet = pst.executeQuery()) {
            ObservableList<loans> loanList = FXCollections.observableArrayList();

            while (resultSet.next()) {
                int loanID = resultSet.getInt("LoanID");
                int memberID = resultSet.getInt("MemberID");
                Date loanDate = resultSet.getDate("LoanDate");
                Date returnDate = resultSet.getDate("Return_Date");

                loans loan = new loans(loanID, memberID, loanDate, returnDate);
                loanList.add(loan);
            }

            Issue.setItems(loanList);
            IssueID.setCellValueFactory(new PropertyValueFactory<>("loanId"));
            memberID.setCellValueFactory(new PropertyValueFactory<>("memberId"));
            date_issue.setCellValueFactory(new PropertyValueFactory<>("loanDate"));
            date_return.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleIssueSelection(MouseEvent event) {
        loans selectedLoan = Issue.getSelectionModel().getSelectedItem();
        int loanID = selectedLoan.getLoanId();
        int memberID = selectedLoan.getMemberId();
        member_ID.setText(String.valueOf(memberID));

        loadLoanDetailsData(loanID);
    }

    private void loadLoanDetailsData(int loanID) {
        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("SELECT ld.LoanDetailID, ld.BookID, b.Title FROM loandetails ld INNER JOIN books b ON ld.BookID = b.BookID WHERE ld.LoanID = ? AND ld.Returned = 0")) {
            pst.setInt(1, loanID);
            ResultSet resultSet = pst.executeQuery();

            ObservableList<loandetails> loanDetailsList = FXCollections.observableArrayList();

            while (resultSet.next()) {
                int loanDetailID = resultSet.getInt("LoanDetailID");
                int bookID = resultSet.getInt("BookID");
                String bookTitle = resultSet.getString("Title");

                loandetails loanDetail = new loandetails(loanDetailID, loanID, bookID, bookTitle);
                loanDetailsList.add(loanDetail);
            }

            details.setItems(loanDetailsList);
            LoanID.setCellValueFactory(new PropertyValueFactory<>("loanDetailId"));
            bookid.setCellValueFactory(new PropertyValueFactory<>("bookId"));
            bookname.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleSubmit(ActionEvent event) {
        ObservableList<loandetails> selectedDetails = details.getSelectionModel().getSelectedItems();
        if (selectedDetails.isEmpty()) {
            System.out.println("null");
            return;
        }

        for (loandetails loanDetail : selectedDetails) {
            int loanID = loanDetail.getLoanId();
            int loanDetailID = loanDetail.getLoanDetailId();
            int bookID = loanDetail.getBookId();
            Date returnDate = getReturnDate(loanID);
            Date actualReturnDate = Date.valueOf(return_date.getValue());

            if (returnDate != null) {
                int lateDays = calculateLateDays(returnDate, actualReturnDate);
                int fineAmount = calculateFineAmount(lateDays);
                loan_return_date.setText(String.valueOf(lateDays));
                price.setText(String.valueOf(fineAmount));
                saveReturnInfo(loanDetailID, actualReturnDate, lateDays, fineAmount, bookID);
                loadLoanDetailsData(loanID);
                clearFields();
            } else {
                System.out.println("" + loanID);
            }
        }
    }

    private Date getReturnDate(int loanID) {
        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("SELECT Return_Date FROM loans WHERE LoanID = ?")) {
            pst.setInt(1, loanID);
            ResultSet resultSet = pst.executeQuery();

            if (resultSet.next()) {
                return resultSet.getDate("Return_Date");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private int calculateLateDays(Date returnDate, Date actualReturnDate) {
    int lateDays = (int) ChronoUnit.DAYS.between(returnDate.toLocalDate(), actualReturnDate.toLocalDate());
    if (lateDays < 0) {
        lateDays = 0;
    }
    return lateDays;
}

    private int calculateFineAmount(int lateDays) {
        return lateDays * 3000;
    }

    private boolean isLoanDetailIdValid(int loanDetailId) {
        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("SELECT LoanDetailID FROM loandetails WHERE LoanDetailID = ?")) {
            pst.setInt(1, loanDetailId);
            ResultSet resultSet = pst.executeQuery();
            return resultSet.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void saveReturnInfo(int loanDetailId, Date returnDate, int lateDays, int fineAmount, int bookID) {
        if (isLoanDetailIdValid(loanDetailId)) {
            try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("INSERT INTO returns (LoanDetailID, ReturnDate, LateDays, FineAmount) VALUES (?, ?, ?, ?)")) {
                pst.setInt(1, loanDetailId);
                pst.setDate(2, returnDate);
                pst.setInt(3, lateDays);
                pst.setInt(4, fineAmount);
                pst.executeUpdate();

                markBookAsReturned(bookID);
                updateBookQuantity(bookID);
//                loadLoanDetailsData(loanID);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
//            System.out.println("" + loanDetailId);
        }
    }

    private void markBookAsReturned(int bookID) {
        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("UPDATE loandetails SET Returned = 1 WHERE BookID = ?")) {
            pst.setInt(1, bookID);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateBookQuantity(int bookID) {
        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("UPDATE books SET Quantity = Quantity + 1 WHERE BookID = ?")) {
            pst.setInt(1, bookID);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void clearFields() {
        return_date.setValue(null);
        member_ID.setText("");
        loan_return_date.setText("");
        price.setText("");
    }

    @FXML
    void handleReturnDateSelection(ActionEvent event) {
        ObservableList<loandetails> selectedDetails = details.getSelectionModel().getSelectedItems();
        if (selectedDetails.isEmpty()) {
            System.out.println("null");
            return;
        }

        Date returnDate = getReturnDate(selectedDetails.get(0).getLoanId());
        Date actualReturnDate = Date.valueOf(return_date.getValue());

        if (returnDate != null) {
            int lateDays = calculateLateDays(returnDate, actualReturnDate);
            int fineAmount = calculateFineAmount(lateDays);
            loan_return_date.setText(String.valueOf(lateDays));
            price.setText(String.valueOf(fineAmount));
        }
    }
}
