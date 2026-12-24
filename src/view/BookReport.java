
package view;

import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import model.Book;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class BookReport {

    // Формирование и отображение отчёта
    public static void showReport(Window owner, List<Book> books) {

        // Подсчёт книг по жанрам
        Map<String, Long> genreStatistics = books.stream()
                .collect(Collectors.groupingBy(
                        Book::getGenre,
                        TreeMap::new,
                        Collectors.counting()
                ));

        // Подсчёт книг по авторам
        Map<String, Long> authorStatistics = books.stream()
                .collect(Collectors.groupingBy(
                        Book::getAuthor,
                        TreeMap::new,
                        Collectors.counting()
                ));

        // Формирование текста отчёта
        StringBuilder report = new StringBuilder();

        report.append("ОТЧЁТ ПО БАЗЕ ДАННЫХ КНИГ\n");

        // Общее количество книг
        report.append("Общее количество книг: ")
                .append(books.size())
                .append("\n\n");

        // Статистика по жанрам
        report.append("КОЛИЧЕСТВО КНИГ ПО ЖАНРАМ\n");

        if (genreStatistics.isEmpty()) {
            report.append("Нет данных\n");
        } else {
            genreStatistics.forEach((genre, count) ->
                    report.append(genre)
                            .append(": ")
                            .append(count)
                            .append("\n")
            );
        }

        report.append("\n");

        // Статистика по авторам
        report.append("КОЛИЧЕСТВО КНИГ ПО АВТОРАМ\n");

        if (authorStatistics.isEmpty()) {
            report.append("Нет данных\n");
        } else {
            authorStatistics.forEach((author, count) ->
                    report.append(author)
                            .append(": ")
                            .append(count)
                            .append("\n")
            );
        }

        // Окно отчёта
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Отчёты по книгам");
        alert.setHeaderText("Статистика книжной базы данных");

        if (owner != null) {
            alert.initOwner(owner);
        }

        TextArea textArea = new TextArea(report.toString());
        textArea.setEditable(false);
        textArea.setWrapText(false);
        textArea.setPrefWidth(450);
        textArea.setPrefHeight(400);

        alert.getDialogPane().setContent(
                new VBox(textArea)
        );

        alert.showAndWait();
    }
}

