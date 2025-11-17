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
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

/**
 *
 * @author acer
 */
public class dashboard_Controller {

    @FXML
    private ImageView Return_navbar;

    @FXML
    private Label dashboard_Member;

    @FXML
    private Label dashboard_Total;

    @FXML
    private Label dashboard_Total_Day;

    @FXML
    private AreaChart<?, ?> dashboard_incomeChart;

    @FXML
    private Label dashboard_totalbook;

    @FXML
    private Button edit;

    @FXML
    private Label name_thuvien;

    @FXML
    private Label adress;

    @FXML
    private Label phone;

    @FXML
    void edit(ActionEvent event) throws IOException {
        Stage currentStage = (Stage) Return_navbar.getScene().getWindow();
        currentStage.hide();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("library.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        Stage loginStage = new Stage();
        loginStage.setScene(scene);
        loginStage.show();
    }

    public void initialize() {
        String sql = "SELECT COUNT(MemberID) FROM members";
        Connection connection = new Connect().getCn();
        dashboardIncomeChart();
        dashboard_Member();
        dashboard_Total();
        dashboard_totalbook();
        display_library();
    }

    public void display_library() {
        Connection connection = new Connect().getCn();
        try {
            String query = "SELECT * FROM library";

            PreparedStatement pst = connection.prepareStatement(query);
            ResultSet resultSet = pst.executeQuery();

            if (resultSet.next()) {
                String name = resultSet.getString("name");
                int phones = resultSet.getInt("phone");
                String address = resultSet.getString("adress");


                name_thuvien.setText(name);
                phone.setText(String.valueOf(phones));
                adress.setText(address);
            }

            pst.close();
            connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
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

    public void dashboardIncomeChart() {
        dashboard_incomeChart.getData().clear();

        String sql = "SELECT ReturnDate, SUM(FineAmount) FROM returns GROUP BY ReturnDate ORDER BY TIMESTAMP(ReturnDate)";
        Connection connection = new Connect().getCn();
        XYChart.Series chart = new XYChart.Series();
        try {
            PreparedStatement pst = connection.prepareStatement(sql);
            ResultSet resultSet = pst.executeQuery();

            while (resultSet.next()) {
                chart.getData().add(new XYChart.Data<>(resultSet.getString(1), resultSet.getFloat(2)));
            }

            dashboard_incomeChart.getData().add(chart);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void dashboard_Member() {

        String sql = "SELECT COUNT(MemberID) FROM members";
        Connection connection = new Connect().getCn();

        try {
            int mb = 0;
            PreparedStatement pst = connection.prepareStatement(sql);
            ResultSet resultSet = pst.executeQuery();

            if (resultSet.next()) {
                mb = resultSet.getInt("COUNT(MemberID)");
            }
            dashboard_Member.setText(String.valueOf(mb));
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void dashboard_TotalDay() {
        java.util.Date currentDate = new java.util.Date();
        java.sql.Date sqlDate = new java.sql.Date(currentDate.getTime());

        String sql = "SELECT SUM(FineAmount) FROM returns WHERE ReturnDate = ?";

        Connection connection = new Connect().getCn();

        try {
            double totalAmount = 0;
            PreparedStatement pst = connection.prepareStatement(sql);
            pst.setDate(1, sqlDate);
            ResultSet resultSet = pst.executeQuery();

            if (resultSet.next()) {
                totalAmount = resultSet.getDouble(1);
            }

            dashboard_Total_Day.setText("$" + totalAmount);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void dashboard_Total() {
        String sql = "SELECT SUM(FineAmount) FROM returns";

        Connection connection = new Connect().getCn();

        try {
            float ti = 0;
            PreparedStatement pst = connection.prepareStatement(sql);
            ResultSet resultSet = pst.executeQuery();

            if (resultSet.next()) {
                ti = resultSet.getFloat("SUM(FineAmount)");
            }
            dashboard_Total.setText("$" + ti);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void dashboard_totalbook() {

        String sql = "SELECT COUNT(Quantity) FROM books";

        Connection connection = new Connect().getCn();

        try {
            int q = 0;
            PreparedStatement pst = connection.prepareStatement(sql);
            ResultSet resultSet = pst.executeQuery();

            if (resultSet.next()) {
                q = resultSet.getInt("COUNT(Quantity)");
            }
            dashboard_totalbook.setText(String.valueOf(q));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
