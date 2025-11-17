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
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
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
public class member_manager_controller {

    @FXML
    private Label lable_tb;

    @FXML
    private ImageView Return_navbar;

    @FXML
    private TextField adress;

    @FXML
    private Button btn_add_member;

    @FXML
    private Button btn_cancel_member;

    @FXML
    private Button btn_delete_member;

    @FXML
    private Button btn_edit_member;

    @FXML
    private Button btn_update_member;

    @FXML
    private TextField email;

    @FXML
    private TextField fullname;

    @FXML
    private TableView<Member> member;

    @FXML
    private TableColumn<Member, String> member_address;

    @FXML
    private TableColumn<Member, String> member_fullname;

    @FXML
    private TableColumn<Member, String> member_mail;

    @FXML
    private TableColumn<Member, Date> member_regis_date;

    @FXML
    private TableColumn<Member, Integer> Member_ID;

    @FXML
    private DatePicker regis_date;

    @FXML
    private TextField search_member;
    private Connection connection;
    private Connect connect;
    private PreparedStatement pst;

    public ObservableList<Member> memberList = FXCollections.observableArrayList();
    public List<Member> MemberList = new ArrayList<>();

    public void initialize() {
        connect = new Connect();
        Member_ID.setCellValueFactory(new PropertyValueFactory<>("memberID"));
        member_fullname.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        member_address.setCellValueFactory(new PropertyValueFactory<>("address"));
        member_mail.setCellValueFactory(new PropertyValueFactory<>("email"));
        member_regis_date.setCellValueFactory(new PropertyValueFactory<>("registrationDate"));
        loadData();
        btn_add_member.setDisable(false);
        btn_delete_member.setDisable(false);
        btn_edit_member.setDisable(false);
        btn_update_member.setDisable(true);
        btn_cancel_member.setDisable(true);
    }

    public void loadData() {
        try {
            String query = "SELECT * FROM members";
            connection = connect.getCn();
            pst = connection.prepareStatement(query);
            ResultSet rs = pst.executeQuery();
            MemberList.clear();
            while (rs.next()) {
                Integer memberID = rs.getInt("MemberID");
                String fullName = rs.getString("FullName");
                String address = rs.getString("Address");
                String email = rs.getString("Email");
                Date registrationDate = rs.getDate("RegistrationDate");

                Member member = new Member();
                member.setMemberID(memberID);
                member.setFullName(fullName);
                member.setAddress(address);
                member.setEmail(email);
                member.setRegistrationDate(registrationDate);

                MemberList.add(member);
            }

            member.setItems(FXCollections.observableArrayList(MemberList));
            rs.close();
            pst.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handlereturn_member(MouseEvent event) {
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
    void memberAdd(ActionEvent event) {
        if (fullname.getText().isEmpty()) {
            lable_tb.setText("Please enter a full name.");
            return;
        }

        String emailInput = email.getText();
        if (!isValidEmail(emailInput)) {
            lable_tb.setText("Invalid email format.");
            return;
        }

        for (Member member : MemberList) {
            if (member.getEmail().equals(emailInput)) {
                lable_tb.setText("Email already exists.");
                return;
            }
        }
        Date currentDate = new Date(System.currentTimeMillis());
        Date registrationDateValue = Date.valueOf(regis_date.getValue());
        if (registrationDateValue.after(currentDate)) {
            lable_tb.setText("Registration date cannot be in the future.");
            return;
        }

        String query = "INSERT INTO members (FullName, Address, Email, RegistrationDate) VALUES (?, ?, ?, ?)";
        try {
            connection = connect.getCn();
            pst = connection.prepareStatement(query);
            pst.setString(1, fullname.getText());
            pst.setString(2, adress.getText());
            pst.setString(3, emailInput);
            pst.setDate(4, registrationDateValue);
            int rowsAffected = pst.executeUpdate();

            if (rowsAffected > 0) {
                lable_tb.setText("Member added successfully.");
                fullname.clear();
                adress.clear();
                email.clear();
                regis_date.setValue(null);
                loadData();
            } else {
                lable_tb.setText("Failed to add member.");
            }
            pst.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return email.matches(emailRegex);
    }

    @FXML
    void memberEdit(ActionEvent event) {
        Member selectedMember = member.getSelectionModel().getSelectedItem();
        if (selectedMember != null) {
            fullname.setText(selectedMember.getFullName());
            adress.setText(selectedMember.getAddress());
            email.setText(selectedMember.getEmail());
            regis_date.setValue(selectedMember.getRegistrationDate().toLocalDate());

            btn_add_member.setDisable(true);
            btn_update_member.setDisable(false);
            btn_cancel_member.setDisable(false);
        }
    }

    @FXML
    void memberUpdate(ActionEvent event) {

        Member selectedMember = member.getSelectionModel().getSelectedItem();
        if (selectedMember != null) {
            String fullNameValue = fullname.getText();
            String addressValue = adress.getText();
            String emailValue = email.getText();
            String emailInput = email.getText();
            if (!isValidEmail(emailInput)) {
                lable_tb.setText("Invalid email format.");
                return;
            }
            Date registrationDateValue = Date.valueOf(regis_date.getValue());
            Date currentDate = new Date(System.currentTimeMillis());

            if (registrationDateValue.after(currentDate)) {
                lable_tb.setText("Registration date cannot be in the future.");
                return;
            }

            try {
                String query = "UPDATE members SET FullName=?, Address=?, Email=?, RegistrationDate=? WHERE MemberID=?";
                connection = connect.getCn();
                pst = connection.prepareStatement(query);
                pst.setString(1, fullNameValue);
                pst.setString(2, addressValue);
                pst.setString(3, emailValue);
                pst.setDate(4, registrationDateValue);
                pst.setInt(5, selectedMember.getMemberID());

                pst.executeUpdate();

                selectedMember.setFullName(fullNameValue);
                selectedMember.setAddress(addressValue);
                selectedMember.setEmail(emailValue);
                selectedMember.setRegistrationDate(registrationDateValue);

                member.refresh();
                clearFields();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    void memberDelete(ActionEvent event) {
        System.out.println("deleete");
        Member selectedMember = member.getSelectionModel().getSelectedItem();
        if (selectedMember == null) {
            return;
        }

        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("DELETE FROM members WHERE MemberID = ?")) {
            System.out.println(selectedMember.getMemberID());
            pst.setInt(1, selectedMember.getMemberID());
            int rowsAffected = pst.executeUpdate();
            System.out.println(rowsAffected);
            if (rowsAffected > 0) {
                btn_delete_member.setDisable(false);
                btn_edit_member.setDisable(false);
                btn_add_member.setDisable(false);
                btn_cancel_member.setDisable(true);
                btn_update_member.setDisable(true);

                loadData();
                clearFields();
            } else {

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void memberCancel(ActionEvent event) {
        clearFields();
    }

    private void clearFields() {
        fullname.clear();
        adress.clear();
        email.clear();
        regis_date.setValue(null);

        btn_add_member.setDisable(false);
        btn_update_member.setDisable(true);
        btn_cancel_member.setDisable(true);

        member.getSelectionModel().clearSelection();
    }

    @FXML
    void search_member(ActionEvent event) {
        String searchInput = search_member.getText();
        if (searchInput.isEmpty()) {
            loadData(); 
        } else {
            try {
                String query = "SELECT * FROM members WHERE FullName LIKE ?";
                connection = connect.getCn();
                pst = connection.prepareStatement(query);
                pst.setString(1, "%" + searchInput + "%");
                ResultSet rs = pst.executeQuery();

                MemberList.clear();
                while (rs.next()) {
                    Integer memberID = rs.getInt("MemberID");
                    String fullName = rs.getString("FullName");
                    String address = rs.getString("Address");
                    String email = rs.getString("Email");
                    Date registrationDate = rs.getDate("RegistrationDate");

                    Member member = new Member();
                    member.setMemberID(memberID);
                    member.setFullName(fullName);
                    member.setAddress(address);
                    member.setEmail(email);
                    member.setRegistrationDate(registrationDate);

                    MemberList.add(member);
                }

                member.setItems(FXCollections.observableArrayList(MemberList));
                rs.close();
                pst.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
