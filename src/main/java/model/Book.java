package model;

public class Book {

    private String title;
    private String author;
    private int year;
    private String genre;
    private String status;

    public Book(String title, String author, int year, String genre, String status) {
        this.title = title;
        this.author = author;
        this.year = year;
        this.genre = genre;
        this.status = status;
    }

    public String getTitle() {
        return title;
    }
    public String getAuthor() {
        return author;
    }
    public int getYear() {
        return year;
    }
    public String getGenre() {
        return genre;
    }
    public String getStatus() {
        return status;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public void setAuthor(String author) {
        this.author = author;
    }
    public void setYear(int year) {
        this.year = year;
    }
    public void setGenre(String genre) {
        this.genre = genre;
    }
    public void setStatus(String status) {
        this.status = status;
    }
}
