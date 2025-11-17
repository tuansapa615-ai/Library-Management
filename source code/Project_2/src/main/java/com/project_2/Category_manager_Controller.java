package com.project_2;

import java.io.IOException;
import java.sql.Connection;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class Category_manager_Controller {

    private Connection connection;
    private Connect connect;
    private PreparedStatement pst;

    public static final ObservableList<Category> category = FXCollections.observableArrayList();
    public static final List<Category> CateList = new ArrayList<>();

    @FXML
    private TextField CategoryName;

    @FXML
    private Label lable_tb;
    
    @FXML
    private GridPane cate_id;

    @FXML
    private ImageView Return_navbar;

    @FXML
    private Button btn_add;

    @FXML
    private Button btn_delete;

    @FXML
    private Button btn_edit;

    @FXML
    private Button btn_cancel;

    @FXML
    private Button btn_update;

    @FXML
    private TableColumn<Category, Integer> id_cate;

    @FXML
    private TextField CategoryID;

    @FXML
    private TableColumn<Category, String> cate;

    @FXML
    private TableView<Category> tb_cate;

    public void initialize() {
        connect = new Connect();
        id_cate.setCellValueFactory(new PropertyValueFactory<>("categoryID"));
        cate.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        loadDataFromDatabase(true);
        btn_cancel.setDisable(true);
        btn_update.setDisable(true);
    }

    @FXML
    void cateAdd(ActionEvent event) {
       

        if (CategoryName.getText().isEmpty()) {
              lable_tb.setText("Please enter a category name.");
            return;
        }

        for (Category category : CateList) {
            if (category.getCategoryName().equals(CategoryName)) {
                lable_tb.setText("Category name already exists.");
                return;
            }
        }

        String query = "INSERT INTO categories (CategoryID, CategoryName) VALUES (?,?)";
        try {
            connection = connect.getCn();
            pst = connection.prepareStatement(query);
            pst.setString(1, CategoryID.getText());
            pst.setString(2, CategoryName.getText());
            int rowsAffected = pst.executeUpdate();

            if (rowsAffected > 0) {
                lable_tb.setText("Category added successfully.");
                CategoryID.clear();
                CategoryName.clear();
                loadDataFromDatabase(true);
                btn_delete.setDisable(false);
                btn_edit.setDisable(false);
                btn_add.setDisable(false);
                btn_cancel.setDisable(true);
                btn_update.setDisable(true);

            } else {
                lable_tb.setText("Failed to add Category.");
            }
            pst.close();
          
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadDataFromDatabase(boolean clearExistingData) {
        if (clearExistingData) {
            CateList.clear();
        }
        try {
            connection = connect.getCn();
            String query = "SELECT categories.*, books.CategoryID FROM categories LEFT JOIN books ON categories.CategoryID = books.CategoryID GROUP BY categories.CategoryID";
            pst = connection.prepareStatement(query);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                int categoryID = rs.getInt("CategoryID");
                String categoryName = rs.getString("CategoryName");
                Category category = new Category(categoryID, categoryName);
                CateList.add(category);
            }
            tb_cate.setItems(FXCollections.observableArrayList(CateList));
            rs.close();
            pst.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    

    @FXML
    void cateDelete(ActionEvent event) {
        Category selectedCategory = tb_cate.getSelectionModel().getSelectedItem();
        if (selectedCategory == null) {
            lable_tb.setText("Please select a category to delete.");
            return;
        }

        String query = "DELETE FROM categories WHERE CategoryID = ?";
        try {
            connection = connect.getCn();
            pst = connection.prepareStatement(query);
            pst.setInt(1, selectedCategory.getCategoryID());
            int rowsAffected = pst.executeUpdate();

            if (rowsAffected > 0) {
                lable_tb.setText("Category deleted successfully.");
                loadDataFromDatabase(true);
                btn_delete.setDisable(false);
                btn_edit.setDisable(false);
                btn_add.setDisable(false);
                btn_cancel.setDisable(true);
                btn_update.setDisable(true);
            } else {
                lable_tb.setText("Failed to delete category.");
            }
            pst.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void cateEdit(ActionEvent event) {
        Category selectedCategory = tb_cate.getSelectionModel().getSelectedItem();
        if (selectedCategory == null) {
            lable_tb.setText("Please select a category to edit.");
            return;
        }

        CategoryID.setText(String.valueOf(selectedCategory.getCategoryID()));
        CategoryName.setText(selectedCategory.getCategoryName());
        btn_delete.setDisable(true);
        btn_edit.setDisable(true);
        btn_add.setDisable(true);
        cate_id.setDisable(true);
        btn_cancel.setDisable(false);
        btn_update.setDisable(false);
    }

    @FXML
    void cateUpdate(ActionEvent event) {
        String categoryName = CategoryName.getText();

        if (categoryName.isEmpty()) {
            lable_tb.setText("Please enter a category name.");
            return;
        }

        Category selectedCategory = tb_cate.getSelectionModel().getSelectedItem();

        if (selectedCategory == null) {
            lable_tb.setText("Please select a category to update.");
            return;
        }

        for (Category category : CateList) {
            if (category.getCategoryName().equals(categoryName) && category.getCategoryID() != selectedCategory.getCategoryID()) {
                lable_tb.setText("Category name already exists.");
                return;
            }
        }

        String query = "UPDATE categories SET CategoryName = ? WHERE CategoryID = ?";
        try {
            connection = connect.getCn();
            pst = connection.prepareStatement(query);
            pst.setString(1, categoryName);
            pst.setInt(2, selectedCategory.getCategoryID());
            int rowsAffected = pst.executeUpdate();

            if (rowsAffected > 0) {
                lable_tb.setText("Category updated successfully.");
                loadDataFromDatabase(true);
                tb_cate.getSelectionModel().clearSelection();
                CategoryID.clear();
                CategoryName.clear();
                btn_delete.setDisable(false);
                btn_edit.setDisable(false);
                btn_add.setDisable(false);
                btn_cancel.setDisable(true);
                btn_update.setDisable(true);
                cate_id.setDisable(false);
            } else {
                lable_tb.setText("Failed to update category.");
            }
            pst.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void cateCancel(ActionEvent event) {
        CategoryID.clear();
        CategoryName.clear();
        btn_delete.setDisable(false);
        btn_edit.setDisable(false);
        btn_add.setDisable(false);
        btn_cancel.setDisable(true);
        btn_update.setDisable(true);
    }

    @FXML
    void handlereturn_cate(MouseEvent event) {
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

}
