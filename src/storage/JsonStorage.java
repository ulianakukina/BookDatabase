package storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import model.Book;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JsonStorage {

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private final Path filePath = Path.of("books.json");

    // Сохранение списка книг в файл
    public void saveBooks(List<Book> books) throws IOException {
        String json = gson.toJson(books);
        Files.writeString(filePath, json);
    }

    // Загрузка книг из файла
    public List<Book> loadBooks() throws IOException {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        String json = Files.readString(filePath);

        Type bookListType = new TypeToken<List<Book>>() {}.getType();

        List<Book> books = gson.fromJson(json, bookListType);

        if (books == null) {
            return new ArrayList<>();
        }

        return books;
    }
}