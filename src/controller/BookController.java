package controller;

import dao.BookDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.Book;

public class BookController {

    @FXML private TextField titleField;
    @FXML private TextField authorField;   // Enter author ID
    @FXML private TextField categoryField; // Enter category ID

    @FXML private TableView<Book> bookTable;
    @FXML private TableColumn<Book, Integer> idColumn;
    @FXML private TableColumn<Book, String> titleColumn;
    @FXML private TableColumn<Book, Integer> authorColumn;
    @FXML private TableColumn<Book, Integer> categoryColumn;
    @FXML private TableColumn<Book, Boolean> availableColumn;

    private ObservableList<Book> bookList = FXCollections.observableArrayList();

    // Initialize TableView
    @FXML
    public void initialize() throws Exception {
        // Set up columns
        idColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getBookId()).asObject());
        titleColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getTitle()));
        authorColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getAuthorId()).asObject());
        categoryColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getCategoryId()).asObject());
        availableColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleBooleanProperty(data.getValue().isAvailable()).asObject());

        // Load books into table
        loadBooks();
    }

    // Add book safely
    public void addBook() {
        try {
            String title = titleField.getText().trim();
            String authorText = authorField.getText().trim();
            String categoryText = categoryField.getText().trim();

            // Check empty fields
            if (title.isEmpty() || authorText.isEmpty() || categoryText.isEmpty()) {
                showAlert("Error", "All fields must be filled!");
                return;
            }

            // Parse IDs
            int authorId, categoryId;
            try {
                authorId = Integer.parseInt(authorText);
                categoryId = Integer.parseInt(categoryText);
            } catch (NumberFormatException e) {
                showAlert("Error", "Author ID and Category ID must be numbers!");
                return;
            }

            // Check if author exists
            if (!BookDAO.isAuthorExists(authorId)) {
                showAlert("Error", "Author ID does not exist!");
                return;
            }

            // Check if category exists
            if (!BookDAO.isCategoryExists(categoryId)) {
                showAlert("Error", "Category ID does not exist!");
                return;
            }

            // Add book
            Book book = new Book(0, title, authorId, categoryId, true);
            BookDAO.addBook(book);

            showAlert("Success", "Book added successfully!");
            clearFields();
            loadBooks(); // Refresh table

        } catch (Exception e) {
            showAlert("Error", "An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Update book safely
    public void updateBook() {
        try {
            // Get selected book from table
            Book selected = bookTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Error", "Select a book from the table to update!");
                return;
            }

            String title = titleField.getText().trim();
            int authorId = Integer.parseInt(authorField.getText().trim());
            int categoryId = Integer.parseInt(categoryField.getText().trim());

            if (!BookDAO.isAuthorExists(authorId)) {
                showAlert("Error", "Author ID does not exist!");
                return;
            }

            if (!BookDAO.isCategoryExists(categoryId)) {
                showAlert("Error", "Category ID does not exist!");
                return;
            }

            // Update book
            Book book = new Book(selected.getBookId(), title, authorId, categoryId, true);
            BookDAO.updateBook(book);

            showAlert("Success", "Book updated successfully!");
            clearFields();
            loadBooks();

        } catch (NumberFormatException e) {
            showAlert("Error", "Author ID and Category ID must be numbers!");
        } catch (Exception e) {
            showAlert("Error", "An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Delete book safely
    public void deleteBook() {
        try {
            // Get selected book from table
            Book selected = bookTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Error", "Select a book from the table to delete!");
                return;
            }

            BookDAO.deleteBook(selected.getBookId());
            showAlert("Success", "Book deleted successfully!");
            loadBooks();
            clearFields();

        } catch (Exception e) {
            showAlert("Error", "An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Load all books from DB into TableView
    private void loadBooks() throws Exception {
        bookList.clear();
        bookList.addAll(BookDAO.getAllBooks());
        bookTable.setItems(bookList);
    }

    // Helper method to show alert
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Clear input fields
    private void clearFields() {
        titleField.clear();
        authorField.clear();
        categoryField.clear();
    }
}
