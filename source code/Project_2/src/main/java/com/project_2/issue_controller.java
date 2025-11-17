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
import java.time.LocalDate;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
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
public class issue_controller {

    @FXML
    private TableColumn<Book, CheckBox> cl_select;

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
    private TextField search;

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
    private DatePicker ip_date_return;

    @FXML
    private DatePicker ip_issue_date;

    @FXML
    private TextField ip_member_id;

    @FXML
    private Button submit_issue;

    @FXML
    private Button update_issue;

    @FXML
    private Button edit_issue;

    @FXML
    private Button issue_cancel;

    @FXML
    private Label lable_tb;

    @FXML
    private TableView<Book> tb_book;

    public void initialize() {
        loadBookData();
        loadLoanData();
        tb_book.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        search.setOnAction(this::searchBooks);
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
                Category category = new Category(categoryID, categoryName);
                Book book = new Book(bookID, title, author, publisher, publishYear, quantity, categoryName, category);
                books.add(book);
            }

            tb_book.setItems(books);
            cl_author.setCellValueFactory(new PropertyValueFactory<>("author"));
            cl_cate.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
            cl_publish_year.setCellValueFactory(new PropertyValueFactory<>("publishYear"));
            cl_publisher.setCellValueFactory(new PropertyValueFactory<>("publisher"));
            cl_quantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
            cl_title.setCellValueFactory(new PropertyValueFactory<>("title"));
            cl_select.setCellValueFactory(param -> {
                CheckBox checkBox = new CheckBox();
                Book book = param.getValue();
                checkBox.setOnAction(event -> {
                    book.setSelected(checkBox.isSelected());
                });
                return new SimpleObjectProperty<>(checkBox);
            });

            books.addListener((ListChangeListener<Book>) change -> {
                while (change.next()) {
                    if (change.wasAdded() || change.wasRemoved()) {
                        for (Book book : change.getAddedSubList()) {
                            book.selectedProperty().addListener((observable, oldValue, newValue) -> {
                                if (newValue) {
                                    System.out.println("Selected book: " + book.getTitle());
                                } else {
                                    System.out.println("Deselected book: " + book.getTitle());
                                }
                            });
                        }
                    }
                }
            });
        } catch (SQLException e) {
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
    void handle_submit_issue(ActionEvent event) {

        int memberID;
        LocalDate issueDate = ip_issue_date.getValue();
        LocalDate returnDate = ip_date_return.getValue();
        ObservableList<Book> selectedBooks = tb_book.getItems().filtered(Book::isSelected);

        if (selectedBooks.isEmpty()) {
            lable_tb.setText("Please select at least one book to borrow.");
            return;
        }

        if (ip_member_id.getText().isEmpty() || issueDate == null || returnDate == null) {
            lable_tb.setText("Please enter complete information.");
            return;
        }

        try {
            memberID = Integer.parseInt(ip_member_id.getText());
        } catch (NumberFormatException e) {
            lable_tb.setText("Invalid member ID.");
            return;
        }

        if (!isMemberIDExists(memberID)) {
            lable_tb.setText("Member ID does not exist.");
            return;
        }
//        if (!isMemberIDAvailable(memberID)) {
//            lable_tb.setText("Member ID has already borrowed a book.");
//            return;
//        }

        LocalDate currentDate = LocalDate.now();
        if (issueDate.isAfter(currentDate)) {
            lable_tb.setText("Issue date cannot be in the future.");
            return;
        }

        if (returnDate.isBefore(issueDate)) {
            lable_tb.setText("Return date must be after issue date.");
            return;
        }

        try (Connection connection = new Connect().getCn()) {
            String insertLoansQuery = "INSERT INTO loans (MemberID, LoanDate, Return_Date) VALUES (?, ?, ?)";
            PreparedStatement insertLoansStmt = connection.prepareStatement(insertLoansQuery, PreparedStatement.RETURN_GENERATED_KEYS);
            insertLoansStmt.setInt(1, memberID);
            insertLoansStmt.setDate(2, Date.valueOf(issueDate));
            insertLoansStmt.setDate(3, Date.valueOf(returnDate));
            insertLoansStmt.executeUpdate();
            ResultSet generatedKeys = insertLoansStmt.getGeneratedKeys();
            int loanID = 0;
            if (generatedKeys.next()) {
                loanID = generatedKeys.getInt(1);
            }
            String insertLoanDetailsQuery = "INSERT INTO loandetails (LoanID, BookID) VALUES (?, ?)";
            PreparedStatement insertLoanDetailsStmt = connection.prepareStatement(insertLoanDetailsQuery);
            for (Book book : selectedBooks) {
                insertLoanDetailsStmt.setInt(1, loanID);
                insertLoanDetailsStmt.setInt(2, book.getBookID());
                insertLoanDetailsStmt.executeUpdate();

                String updateBooksQuery = "UPDATE books SET Quantity = Quantity - 1 WHERE BookID = ?";
                PreparedStatement updateBooksStmt = connection.prepareStatement(updateBooksQuery);
                updateBooksStmt.setInt(1, book.getBookID());
                updateBooksStmt.executeUpdate();
            }

            lable_tb.setText("The borrowing information has been successfully saved!");
            loadLoanData();
            loadBookData();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean isMemberIDExists(int memberID) {
        try (Connection connection = new Connect().getCn()) {
            String query = "SELECT COUNT(*) FROM members WHERE MemberID = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, memberID);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                int count = resultSet.getInt(1);
                return count > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

//    private boolean isMemberIDAvailable(int memberID) {
//        try (Connection connection = new Connect().getCn()) {
//            String query = "SELECT COUNT(*) FROM loans WHERE MemberID = ?";
//            PreparedStatement statement = connection.prepareStatement(query);
//            statement.setInt(1, memberID);
//            ResultSet resultSet = statement.executeQuery();
//            if (resultSet.next()) {
//                int count = resultSet.getInt(1);
//                return count == 0;
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        return false;
//    }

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
        }
    }

    @FXML
    void handle_edit_issue(ActionEvent event) {
        loans selectedLoan = Issue.getSelectionModel().getSelectedItem();

        if (selectedLoan == null) {
            lable_tb.setText("Please select a loan to edit.");
            return;
        }

        int loanID = selectedLoan.getLoanId();
        int memberID = selectedLoan.getMemberId();
        Date loanDate = selectedLoan.getLoanDate();
        Date returnDate = selectedLoan.getReturnDate();

        // Load the loan details
        ObservableList<Book> loanBooks = FXCollections.observableArrayList();
        try (Connection connection = new Connect().getCn(); PreparedStatement pst = connection.prepareStatement(
                "SELECT books.*, categories.CategoryName "
                + "FROM books "
                + "JOIN loandetails ON books.BookID = loandetails.BookID "
                + "JOIN categories ON books.CategoryID = categories.CategoryID "
                + "WHERE loandetails.LoanID = ?")) {

            pst.setInt(1, loanID);
            ResultSet resultSet = pst.executeQuery();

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
                loanBooks.add(book);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        tb_book.getSelectionModel().clearSelection();

        ip_member_id.setText(String.valueOf(memberID));
        ip_issue_date.setValue(loanDate.toLocalDate());
        ip_date_return.setValue(returnDate.toLocalDate());

        for (Book loanBook : loanBooks) {
            for (Book book : tb_book.getItems()) {
                if (loanBook.getBookID() == book.getBookID()) {
                    tb_book.getSelectionModel().select(book);
                    break;
                }
            }
        }

        submit_issue.setDisable(true);
        update_issue.setDisable(false);
        lable_tb.setText("Editing loan ID: " + loanID);
    }

    @FXML
    void handle_update_issue(ActionEvent event) {
        loans selectedLoan = Issue.getSelectionModel().getSelectedItem();

        if (selectedLoan == null) {
            lable_tb.setText("Please select a loan to update.");
            return;
        }

        LocalDate returnDate = ip_date_return.getValue();

        if (returnDate == null) {
            lable_tb.setText("Please select a return date.");
            return;
        }

        if (returnDate.isBefore(selectedLoan.getLoanDate().toLocalDate())) {
            lable_tb.setText("Return date must be after the loan date.");
            return;
        }

        try (Connection connection = new Connect().getCn()) {
            String updateQuery = "UPDATE loans SET Return_Date = ? WHERE LoanID = ?";
            PreparedStatement updateStmt = connection.prepareStatement(updateQuery);
            updateStmt.setDate(1, Date.valueOf(returnDate));
            updateStmt.setInt(2, selectedLoan.getLoanId());
            updateStmt.executeUpdate();

            lable_tb.setText("The loan information has been successfully updated!");
            loadLoanData();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handle_cancel_issue(ActionEvent event) {
        clearFields();
    }

    private void clearFields() {
        ip_date_return.setValue(null);
        ip_issue_date.setValue(null);
        ip_member_id.clear();
        lable_tb.setText("");
        loadBookData();
        loadLoanData();
        submit_issue.setDisable(false);
        update_issue.setDisable(true);
    }
}
