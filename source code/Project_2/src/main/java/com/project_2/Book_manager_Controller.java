package com.project_2;

import java.io.IOException;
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
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class Book_manager_Controller {

    @FXML
    private ImageView Return_navbar;

    @FXML
    private Label lable_tb;

    @FXML
    private TextField author;

    @FXML
    private Button btn_add_book;

    @FXML
    private Button btn_cancel_book;

    @FXML
    private Button btn_delete_book;

    @FXML
    private Button btn_edit_book;

    @FXML
    private Button btn_update_book;

    @FXML
    private ComboBox<Category> cate;

    @FXML
    private TableColumn<Book, String> cl_author;

    @FXML
    private TableColumn<Book, String> cl_cate;

    @FXML
    private TableColumn<Book, Integer> cl_publish_year;

    @FXML
    private TableColumn<Book, String> cl_publisher;

    @FXML
    private TableColumn<Book, Integer> cl_quantity;

    @FXML
    private TableColumn<Book, String> cl_title;

    @FXML
    private TextField publisher;

    @FXML
    private TextField publishyear;

    @FXML
    private TextField quantity;

    @FXML
    private TextField search;

    @FXML
    private TableView<Book> tb_book;

    @FXML
    private TextField tile;

    private Connection connection;
    private Connect connect;
    private PreparedStatement pst;

    public void initialize() {
        loadBookData();
        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("SELECT * FROM categories"); ResultSet resultSet = pst.executeQuery()) {

            ObservableList<Category> categories = FXCollections.observableArrayList();
            while (resultSet.next()) {
                int categoryID = resultSet.getInt("CategoryID");
                String categoryName = resultSet.getString("CategoryName");
                Category category = new Category(categoryID, categoryName);
                categories.add(category);
            }

            cate.setItems(categories);
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    @FXML
    void bookAdd(ActionEvent event) {
        String title = tile.getText();
        String author = this.author.getText();
        String publisher = this.publisher.getText();
        int publishYear = Integer.parseInt(publishyear.getText());
        int quantity = Integer.parseInt(this.quantity.getText());
        Category selectedCategory = cate.getValue();

        // Kiểm tra dữ liệu đầu vào
        if (title.isEmpty() || author.isEmpty() || publisher.isEmpty() || publishyear.getText().isEmpty() || this.quantity.getText().isEmpty() || selectedCategory == null) {
            lable_tb.setText("Please fill in all information.");
            return;
        }

        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("INSERT INTO books (Title, Author, Publisher, PublishYear, Quantity, CategoryID) VALUES (?, ?, ?, ?, ?, ?)")) {
            pst.setString(1, title);
            pst.setString(2, author);
            pst.setString(3, publisher);
            pst.setInt(4, publishYear);
            pst.setInt(5, quantity);
            pst.setInt(6, selectedCategory.getCategoryID());

            int rowsAffected = pst.executeUpdate();
            if (rowsAffected > 0) {
                lable_tb.setText("Add books succesfully");
                btn_delete_book.setDisable(false);
                btn_edit_book.setDisable(false);
                btn_add_book.setDisable(false);
                btn_cancel_book.setDisable(false);
                btn_update_book.setDisable(true);
                loadBookData();
                clearFields();
            } else {
                lable_tb.setText("Add books unsuccesfully");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadBookData() {
        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("SELECT books.*, categories.CategoryName FROM books JOIN categories ON books.CategoryID = categories.CategoryID"); ResultSet resultSet = pst.executeQuery()) {
            ObservableList<Book> books = FXCollections.observableArrayList();
            while (resultSet.next()) {
                int bookID = resultSet.getInt("BookID");
                String title = resultSet.getString("Title");
                String author = resultSet.getString("Author");
                String publisher = resultSet.getString("Publisher");
                int publishYear = resultSet.getInt("PublishYear");
                int quantity = resultSet.getInt("Quantity");
                int categoryID = resultSet.getInt("CategoryID");
                String categoryName = resultSet.getString("CategoryName");
                Category category = new Category(categoryID, categoryName); // Create a Category object
                Book book = new Book(bookID, title, author, publisher, publishYear, quantity, categoryName, category); // Pass the Category object to the Book constructor
                books.add(book);
            }
            tb_book.setItems(books);
            cl_author.setCellValueFactory(new PropertyValueFactory<>("author"));
            cl_cate.setCellValueFactory(new PropertyValueFactory<>("categoryName")); // Use the "categoryName" property for the category column
            cl_publish_year.setCellValueFactory(new PropertyValueFactory<>("publishYear"));
            cl_publisher.setCellValueFactory(new PropertyValueFactory<>("publisher"));
            cl_quantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
            cl_title.setCellValueFactory(new PropertyValueFactory<>("title"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void clearFields() {
        tile.clear();
        this.author.clear();
        publisher.clear();
        publishyear.clear();
        this.quantity.clear();
        cate.getSelectionModel().clearSelection();
    }

    @FXML
    void BookDelete(ActionEvent event) {
        Book selectedBook = tb_book.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {     
            lable_tb.setText("Please select a book.");
            return;
        }

        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("DELETE FROM books WHERE BookID = ?")) {
            pst.setInt(1, selectedBook.getBookID());

            int rowsAffected = pst.executeUpdate();
            if (rowsAffected > 0) {
                lable_tb.setText("Delete books succesfully");
                btn_delete_book.setDisable(false);
                btn_edit_book.setDisable(false);
                btn_add_book.setDisable(false);
                btn_cancel_book.setDisable(true);
                btn_update_book.setDisable(true);
                loadBookData();
                clearFields();
            } else {
                lable_tb.setText("Delete books unsuccesfully");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void bookCancel(ActionEvent event) {
        clearFields();
        btn_delete_book.setDisable(false);
        btn_edit_book.setDisable(false);
        btn_add_book.setDisable(false);
        btn_cancel_book.setDisable(false);
        btn_update_book.setDisable(true);
    }

    @FXML
    void bookEdit(ActionEvent event) {

        Book selectedBook = tb_book.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {

            return;
        }

        tile.setText(selectedBook.getTitle());
        author.setText(selectedBook.getAuthor());
        publisher.setText(selectedBook.getPublisher());
        publishyear.setText(String.valueOf(selectedBook.getPublishYear()));
        quantity.setText(String.valueOf(selectedBook.getQuantity()));
        cate.setValue(selectedBook.getCategory());
        btn_delete_book.setDisable(true);
        btn_edit_book.setDisable(true);
        btn_add_book.setDisable(true);
        btn_cancel_book.setDisable(false);
        btn_update_book.setDisable(false);
    }

    @FXML
    void bookUpdate(ActionEvent event) {
        Book selectedBook = tb_book.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {
            return;
        }

        String title = tile.getText();
        String author = this.author.getText();
        String publisher = this.publisher.getText();
        int publishYear = Integer.parseInt(publishyear.getText());
        int quantity = Integer.parseInt(this.quantity.getText());
        Category selectedCategory = cate.getValue();
        if (title.isEmpty() || author.isEmpty() || publisher.isEmpty() || publishyear.getText().isEmpty() || this.quantity.getText().isEmpty() || selectedCategory == null) {
            return;
        }

        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("UPDATE books SET Title = ?, Author = ?, Publisher = ?, PublishYear = ?, Quantity = ?, CategoryID = ? WHERE BookID = ?")) {
            pst.setString(1, title);
            pst.setString(2, author);
            pst.setString(3, publisher);
            pst.setInt(4, publishYear);
            pst.setInt(5, quantity);
            pst.setInt(6, selectedCategory.getCategoryID());
            pst.setInt(7, selectedBook.getBookID());

            int rowsAffected = pst.executeUpdate();
            if (rowsAffected > 0) {
                btn_delete_book.setDisable(false);
                btn_edit_book.setDisable(false);
                btn_add_book.setDisable(false);
                btn_cancel_book.setDisable(false);
                btn_update_book.setDisable(true);
                loadBookData();
                clearFields();
            } else {
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handlereturn(MouseEvent event) throws IOException {
        Stage currentStage = (Stage) Return_navbar.getScene().getWindow();
        currentStage.hide();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("Navbar.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        Stage loginStage = new Stage();
        loginStage.setScene(scene);
        loginStage.show();
    }

    @FXML
    void searchBooks(ActionEvent event) {
        String keyword = search.getText().trim().toLowerCase();

        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement("SELECT books.*, categories.CategoryName FROM books JOIN categories ON books.CategoryID = categories.CategoryID WHERE LOWER(books.Title) LIKE ?")) {

            pst.setString(1, "%" + keyword + "%");

            ResultSet resultSet = pst.executeQuery();
            ObservableList<Book> searchedBooks = FXCollections.observableArrayList();

            while (resultSet.next()) {
                int bookID = resultSet.getInt("BookID");
                String title = resultSet.getString("Title");
                String author = resultSet.getString("Author");
                String publisher = resultSet.getString("Publisher");
                int publishYear = resultSet.getInt("PublishYear");
                int quantity = resultSet.getInt("Quantity");
                int categoryID = resultSet.getInt("CategoryID");
                String categoryName = resultSet.getString("CategoryName");
                Category category = new Category(categoryID, categoryName);
                Book book = new Book(bookID, title, author, publisher, publishYear, quantity, categoryName, category);
                searchedBooks.add(book);
            }

            tb_book.setItems(searchedBooks);
        } catch (SQLException e) {
            e.printStackTrace();
            lable_tb.setText("There was an error during the book search process.");

        }
    }
}
