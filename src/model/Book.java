package model;

public class Book {
    private int bookId;
    private String title;
    private int authorId;
    private int categoryId;
    private boolean available;

    public Book(int bookId, String title, int authorId, int categoryId, boolean available) {
        this.bookId = bookId;
        this.title = title;
        this.authorId = authorId;
        this.categoryId = categoryId;
        this.available = available;
    }

    public int getBookId() { return bookId; }
    public String getTitle() { return title; }
    public int getAuthorId() { return authorId; }
    public int getCategoryId() { return categoryId; }
    public boolean isAvailable() { return available; }
}
