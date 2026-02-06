package dao;

import java.sql.*;
import java.util.ArrayList;
import model.Book;
import util.DBConnection;

public class BookDAO {

    // Add a book safely
    public static void addBook(Book book) throws Exception {
        if (!isAuthorExists(book.getAuthorId())) {
            throw new Exception("Author ID " + book.getAuthorId() + " does not exist!");
        }
        if (!isCategoryExists(book.getCategoryId())) {
            throw new Exception("Category ID " + book.getCategoryId() + " does not exist!");
        }

        String sql = "INSERT INTO books(title, author_id, category_id, available) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setInt(2, book.getAuthorId());
            ps.setInt(3, book.getCategoryId());
            ps.setBoolean(4, book.isAvailable());
            ps.executeUpdate();
        }
    }

    // Get all books
    public static ArrayList<Book> getAllBooks() throws Exception {
        ArrayList<Book> list = new ArrayList<>();
        String sql = "SELECT * FROM books";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getInt("author_id"),
                        rs.getInt("category_id"),
                        rs.getBoolean("available")));
            }
        }
        return list;
    }

    // Update book safely
    public static void updateBook(Book book) throws Exception {
        if (!isAuthorExists(book.getAuthorId())) {
            throw new Exception("Author ID " + book.getAuthorId() + " does not exist!");
        }
        if (!isCategoryExists(book.getCategoryId())) {
            throw new Exception("Category ID " + book.getCategoryId() + " does not exist!");
        }

        String sql = "UPDATE books SET title=?, author_id=?, category_id=?, available=? WHERE book_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setInt(2, book.getAuthorId());
            ps.setInt(3, book.getCategoryId());
            ps.setBoolean(4, book.isAvailable());
            ps.setInt(5, book.getBookId());
            ps.executeUpdate();
        }
    }

    // Delete book
    public static void deleteBook(int id) throws Exception {
        String sql = "DELETE FROM books WHERE book_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Helper method: check if author exists
    public static boolean isAuthorExists(int authorId) throws Exception {
        String sql = "SELECT COUNT(*) FROM authors WHERE author_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Helper method: check if category exists
    public static boolean isCategoryExists(int categoryId) throws Exception {
        String sql = "SELECT COUNT(*) FROM categories WHERE category_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
}
