
package storage;

import model.Book;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvStorage {

    // Экспорт книг в CSV
    public void exportBooks(List<Book> books, Path filePath)
            throws IOException {

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath, StandardCharsets.UTF_8)) {

            // Заголовки столбцов
            writer.write("Название,Автор,Год,Жанр,Статус");
            writer.newLine();

            // Запись каждой книги
            for (Book book : books) {

                writer.write(
                        escape(book.getTitle()) + ","
                                + escape(book.getAuthor()) + ","
                                + book.getYear() + ","
                                + escape(book.getGenre()) + ","
                                + escape(book.getStatus())
                );

                writer.newLine();
            }
        }
    }

    // Импорт книг из CSV
    public List<Book> importBooks(Path filePath) throws IOException {

        List<Book> books = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(
                filePath, StandardCharsets.UTF_8)) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                // Пропуск заголовка
                if (lineNumber == 1) {
                    continue;
                }

                // Пропуск пустых строк
                if (line.isBlank()) {
                    continue;
                }

                List<String> fields = parseCsvLine(line);

                if (fields.size() != 5) {
                    throw new IOException(
                            "Ошибка в строке " + lineNumber
                                    + ": должно быть 5 полей."
                    );
                }

                try {
                    String title = fields.get(0);
                    String author = fields.get(1);
                    int year = Integer.parseInt(fields.get(2));
                    String genre = fields.get(3);
                    String status = fields.get(4);

                    Book book = new Book(
                            title,
                            author,
                            year,
                            genre,
                            status
                    );

                    books.add(book);

                } catch (NumberFormatException e) {
                    throw new IOException(
                            "Неверный год издания в строке " + lineNumber
                    );
                }
            }
        }

        return books;
    }

    // Подготовка текста для записи в CSV
    private String escape(String value) {

        if (value == null) {
            value = "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // Разделение строки CSV с учётом кавычек
    private List<String> parseCsvLine(String line)
            throws IOException {

        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char current = line.charAt(i);

            if (current == '"') {

                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    field.append('"');
                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (current == ',' && !insideQuotes) {

                fields.add(field.toString());
                field.setLength(0);

            } else {
                field.append(current);
            }
        }

        if (insideQuotes) {
            throw new IOException("Незакрытые кавычки в CSV-файле.");
        }

        fields.add(field.toString());

        return fields;
    }
}

