package repository;
import model.Book;
import storage.JsonStorage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
public class BookRepository {
    private final List<Book> books = new ArrayList<>();
    private final JsonStorage storage = new JsonStorage();
    public BookRepository() {
        loadBooks();
    }
    public void addBook(Book book) {
        books.add(book);
        saveBooks();
    }
    public List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }
    public void removeBook(Book book) {
        books.remove(book);
        saveBooks();
    }
    public void updateBook(int index, Book updatedBook) {
        if (index >= 0 && index < books.size()) {
            books.set(index, updatedBook);
            saveBooks();
        }
    }
    public int getBookCount() {
        return books.size();
    }

    // Загрузка книг из файла
    private void loadBooks() {
        try {
            books.addAll(storage.loadBooks());
        } catch (IOException e) {
            System.out.println("Ошибка загрузки книг: " + e.getMessage());
        }
    }

    // Сохранение книг в файл
    private void saveBooks() {
        try {
            storage.saveBooks(books);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения книг: " + e.getMessage());
        }
    }
}