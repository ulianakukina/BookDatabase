
package view;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Book;
import repository.BookRepository;
import storage.CsvStorage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Comparator;

public class BookView extends Application {

    private final BookRepository repository = new BookRepository();
    private final CsvStorage csvStorage = new CsvStorage();

    @Override
    public void start(Stage stage) {

        // Создание таблицы книг
        TableView<Book> table = new TableView<>();

        // Список всех книг
        ObservableList<Book> allBooks =
                FXCollections.observableArrayList(repository.getAllBooks());

        // Список для поиска и фильтрации
        FilteredList<Book> filteredBooks =
                new FilteredList<>(allBooks, book -> true);

        // Список для сортировки
        SortedList<Book> sortedBooks = new SortedList<>(filteredBooks);

        // Колонка с названием
        TableColumn<Book, String> titleColumn = new TableColumn<>("Название");
        titleColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getTitle()));

        // Колонка с автором
        TableColumn<Book, String> authorColumn = new TableColumn<>("Автор");
        authorColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getAuthor()));

        // Колонка с годом
        TableColumn<Book, Integer> yearColumn = new TableColumn<>("Год");
        yearColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getYear()));

        // Колонка с жанром
        TableColumn<Book, String> genreColumn = new TableColumn<>("Жанр");
        genreColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getGenre()));

        // Колонка со статусом
        TableColumn<Book, String> statusColumn = new TableColumn<>("Статус");
        statusColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getStatus()));

        table.getColumns().addAll(
                titleColumn,
                authorColumn,
                yearColumn,
                genreColumn,
                statusColumn
        );

        titleColumn.setPrefWidth(220);
        authorColumn.setPrefWidth(180);
        yearColumn.setPrefWidth(80);
        genreColumn.setPrefWidth(130);
        statusColumn.setPrefWidth(150);

        table.setItems(sortedBooks);

        // Основной контейнер окна
        BorderPane root = new BorderPane();
        root.setCenter(table);

        // Поле поиска
        TextField searchField = new TextField();
        searchField.setPromptText("Поиск по названию или автору");

        // Фильтр по жанру
        ComboBox<String> genreFilter = new ComboBox<>();
        genreFilter.setPromptText("Жанр");
        genreFilter.setPrefWidth(130);

        // Фильтр по статусу
        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.setPromptText("Статус");
        statusFilter.setPrefWidth(130);

        // Выбор поля сортировки
        ComboBox<String> sortField = new ComboBox<>();
        sortField.getItems().addAll(
                "Без сортировки",
                "Название",
                "Автор",
                "Год"
        );
        sortField.setValue("Без сортировки");
        sortField.setPrefWidth(140);

        // Направление сортировки
        ComboBox<String> sortDirection = new ComboBox<>();
        sortDirection.getItems().addAll(
                "По возрастанию",
                "По убыванию"
        );
        sortDirection.setValue("По возрастанию");
        sortDirection.setPrefWidth(150);

        // Обновление вариантов фильтрации
        Runnable updateFilterOptions = () -> {

            genreFilter.getItems().setAll("Все жанры");

            allBooks.stream()
                    .map(Book::getGenre)
                    .filter(genre -> genre != null && !genre.isBlank())
                    .distinct()
                    .sorted()
                    .forEach(genre -> genreFilter.getItems().add(genre));

            statusFilter.getItems().setAll("Все статусы");

            allBooks.stream()
                    .map(Book::getStatus)
                    .filter(status -> status != null && !status.isBlank())
                    .distinct()
                    .sorted()
                    .forEach(status -> statusFilter.getItems().add(status));

            if (genreFilter.getValue() == null
                    || !genreFilter.getItems().contains(genreFilter.getValue())) {
                genreFilter.setValue("Все жанры");
            }

            if (statusFilter.getValue() == null
                    || !statusFilter.getItems().contains(statusFilter.getValue())) {
                statusFilter.setValue("Все статусы");
            }
        };

        // Применение поиска и фильтров
        Runnable applyFilters = () -> {

            String searchText = searchField.getText().toLowerCase().trim();

            String selectedGenre = genreFilter.getValue();
            String selectedStatus = statusFilter.getValue();

            filteredBooks.setPredicate(book -> {

                boolean matchesSearch =
                        book.getTitle().toLowerCase().contains(searchText)
                                || book.getAuthor().toLowerCase().contains(searchText);

                boolean matchesGenre =
                        selectedGenre == null
                                || selectedGenre.equals("Все жанры")
                                || selectedGenre.equals(book.getGenre());

                boolean matchesStatus =
                        selectedStatus == null
                                || selectedStatus.equals("Все статусы")
                                || selectedStatus.equals(book.getStatus());

                return matchesSearch && matchesGenre && matchesStatus;
            });
        };

        // Применение сортировки
        Runnable applySorting = () -> {

            String selectedField = sortField.getValue();
            String selectedDirection = sortDirection.getValue();

            if (selectedField == null
                    || selectedField.equals("Без сортировки")) {
                sortedBooks.setComparator(null);
                return;
            }

            Comparator<Book> comparator;

            switch (selectedField) {

                case "Название":
                    comparator = Comparator.comparing(
                            Book::getTitle,
                            String.CASE_INSENSITIVE_ORDER
                    );
                    break;

                case "Автор":
                    comparator = Comparator.comparing(
                            Book::getAuthor,
                            String.CASE_INSENSITIVE_ORDER
                    );
                    break;

                case "Год":
                    comparator = Comparator.comparingInt(Book::getYear);
                    break;

                default:
                    comparator = null;
            }

            if (comparator != null) {
                if ("По убыванию".equals(selectedDirection)) {
                    comparator = comparator.reversed();
                }

                sortedBooks.setComparator(comparator);
            }
        };

        updateFilterOptions.run();

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters.run()
        );

        genreFilter.setOnAction(event -> applyFilters.run());
        statusFilter.setOnAction(event -> applyFilters.run());

        sortField.setOnAction(event -> applySorting.run());
        sortDirection.setOnAction(event -> applySorting.run());

        // Кнопки управления книгами
        Button addButton = new Button("Добавить книгу");
        Button editButton = new Button("Редактировать книгу");
        Button deleteButton = new Button("Удалить книгу");

        // Кнопки CSV
        Button exportButton = new Button("Экспорт CSV");
        Button importButton = new Button("Импорт CSV");

        // Кнопка отчётов
        Button reportButton = new Button("Отчёты");

        // Панель управления
        HBox buttonPanel = new HBox(10);
        buttonPanel.getChildren().addAll(
                searchField,
                genreFilter,
                statusFilter,
                sortField,
                sortDirection,
                addButton,
                editButton,
                deleteButton,
                exportButton,
                importButton,
                reportButton
        );

        // Обновление таблицы и фильтров
        Runnable refreshTable = () -> {
            allBooks.setAll(repository.getAllBooks());
            updateFilterOptions.run();
            applyFilters.run();
            applySorting.run();
        };

        // Удаление книги
        deleteButton.setOnAction(event -> {

            Book selectedBook = table.getSelectionModel().getSelectedItem();

            if (selectedBook != null) {
                repository.removeBook(selectedBook);
                refreshTable.run();
            }
        });

        // Добавление книги
        addButton.setOnAction(event -> {

            Dialog<Book> dialog = new Dialog<>();
            dialog.setTitle("Добавление книги");

            TextField titleField = new TextField();
            TextField authorField = new TextField();
            TextField yearField = new TextField();
            TextField genreField = new TextField();
            TextField statusField = new TextField();

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);

            grid.add(new Label("Название:"), 0, 0);
            grid.add(titleField, 1, 0);

            grid.add(new Label("Автор:"), 0, 1);
            grid.add(authorField, 1, 1);

            grid.add(new Label("Год:"), 0, 2);
            grid.add(yearField, 1, 2);

            grid.add(new Label("Жанр:"), 0, 3);
            grid.add(genreField, 1, 3);

            grid.add(new Label("Статус:"), 0, 4);
            grid.add(statusField, 1, 4);

            dialog.getDialogPane().setContent(grid);

            dialog.getDialogPane().getButtonTypes().addAll(
                    ButtonType.OK,
                    ButtonType.CANCEL
            );


            dialog.setResultConverter(button -> {

                if (button == ButtonType.OK) {

                    if (titleField.getText().isBlank()
                            || authorField.getText().isBlank()
                            || yearField.getText().isBlank()
                            || genreField.getText().isBlank()
                            || statusField.getText().isBlank()) {

                        showError(
                                "Ошибка ввода",
                                "Заполните все поля перед добавлением книги."
                        );

                        return null;
                    }

                    try {
                        int year = Integer.parseInt(yearField.getText().trim());

                        if (year <= 0 || year > 2026) {
                            showError(
                                    "Ошибка ввода",
                                    "Введите корректный год издания."
                            );
                            return null;
                        }

                        return new Book(
                                titleField.getText().trim(),
                                authorField.getText().trim(),
                                year,
                                genreField.getText().trim(),
                                statusField.getText().trim()
                        );

                    } catch (NumberFormatException e) {
                        showError(
                                "Ошибка ввода",
                                "Год издания должен быть целым числом."
                        );
                        return null;
                    }
                }

                return null;
            });

            dialog.showAndWait().ifPresent(book -> {
                repository.addBook(book);
                refreshTable.run();
            });
        });


// Редактирование книги
        editButton.setOnAction(event -> {

            Book selectedBook = table.getSelectionModel().getSelectedItem();

            if (selectedBook == null) {
                return;
            }

            int selectedIndex =
                    repository.getAllBooks().indexOf(selectedBook);

            if (selectedIndex == -1) {
                return;
            }

            Dialog<Book> dialog = new Dialog<>();
            dialog.setTitle("Редактирование книги");

            TextField titleField = new TextField(selectedBook.getTitle());
            TextField authorField = new TextField(selectedBook.getAuthor());
            TextField yearField = new TextField(
                    String.valueOf(selectedBook.getYear()));
            TextField genreField = new TextField(selectedBook.getGenre());
            TextField statusField = new TextField(selectedBook.getStatus());

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);

            grid.add(new Label("Название:"), 0, 0);
            grid.add(titleField, 1, 0);
            grid.add(new Label("Автор:"), 0, 1);
            grid.add(authorField, 1, 1);
            grid.add(new Label("Год:"), 0, 2);
            grid.add(yearField, 1, 2);
            grid.add(new Label("Жанр:"), 0, 3);
            grid.add(genreField, 1, 3);
            grid.add(new Label("Статус:"), 0, 4);
            grid.add(statusField, 1, 4);

            dialog.getDialogPane().setContent(grid);
            dialog.getDialogPane().getButtonTypes().addAll(
                    ButtonType.OK,
                    ButtonType.CANCEL
            );

            dialog.setResultConverter(button -> {
                if (button == ButtonType.OK) {

                    if (titleField.getText().isBlank()
                            || authorField.getText().isBlank()
                            || yearField.getText().isBlank()
                            || genreField.getText().isBlank()
                            || statusField.getText().isBlank()) {

                        showError("Ошибка ввода",
                                "Заполните все поля перед сохранением.");
                        return null;
                    }

                    try {
                        int year = Integer.parseInt(yearField.getText().trim());

                        if (year <= 0 || year > 2026) {
                            showError("Ошибка ввода",
                                    "Введите корректный год издания.");
                            return null;
                        }

                        return new Book(
                                titleField.getText().trim(),
                                authorField.getText().trim(),
                                year,
                                genreField.getText().trim(),
                                statusField.getText().trim()
                        );

                    } catch (NumberFormatException e) {
                        showError("Ошибка ввода",
                                "Год издания должен быть целым числом.");
                        return null;
                    }
                }

                return null;
            });

            dialog.showAndWait().ifPresent(updatedBook -> {
                repository.updateBook(selectedIndex, updatedBook);
                refreshTable.run();
            });


        dialog.showAndWait().ifPresent(updatedBook -> {
                repository.updateBook(selectedIndex, updatedBook);
                refreshTable.run();
            });
        });

        // Экспорт книг в CSV
        exportButton.setOnAction(event -> {

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Сохранение CSV-файла");
            fileChooser.setInitialFileName("books.csv");

            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter(
                            "CSV файлы (*.csv)", "*.csv")
            );

            File file = fileChooser.showSaveDialog(stage);

            if (file != null) {
                try {
                    csvStorage.exportBooks(
                            repository.getAllBooks(),
                            file.toPath()
                    );

                    showMessage(
                            "Экспорт завершён",
                            "Книги успешно сохранены в CSV-файл."
                    );

                } catch (IOException e) {
                    showError("Ошибка экспорта", e.getMessage());
                }
            }
        });

        // Импорт книг из CSV
        importButton.setOnAction(event -> {

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Выбор CSV-файла");

            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter(
                            "CSV файлы (*.csv)", "*.csv")
            );

            File file = fileChooser.showOpenDialog(stage);

            if (file != null) {
                try {
                    Path filePath = file.toPath();

                    java.util.List<Book> importedBooks =
                            csvStorage.importBooks(filePath);

                    int addedCount = 0;
                    int duplicateCount = 0;

                    for (Book book : importedBooks) {
                        boolean exists = repository.getAllBooks().stream()
                                .anyMatch(existing ->
                                        existing.getTitle().equalsIgnoreCase(book.getTitle())
                                                && existing.getAuthor().equalsIgnoreCase(book.getAuthor())
                                                && existing.getYear() == book.getYear()
                                                && existing.getGenre().equalsIgnoreCase(book.getGenre())
                                                && existing.getStatus().equalsIgnoreCase(book.getStatus())
                                );

                        if (!exists) {
                            repository.addBook(book);
                            addedCount++;
                        } else {
                            duplicateCount++;
                        }
                    }

                    refreshTable.run();

                    showMessage(
                            "Импорт завершён",
                            "Добавлено книг: " + addedCount
                                    + "\nПропущено дубликатов: " + duplicateCount
                    );

                } catch (IOException e) {
                    showError("Ошибка импорта", e.getMessage());
                }
            }
        });

        // Открытие отчётов
        reportButton.setOnAction(event -> {
            BookReport.showReport(stage, repository.getAllBooks());
        });

        // Размещение панели сверху
        root.setTop(buttonPanel);

        // Создание окна
        Scene scene = new Scene(root, 1600, 550);

        stage.setTitle("База данных книг");
        stage.setScene(scene);
        stage.setMinWidth(1100);
        stage.setMinHeight(400);
        stage.show();
    }

    // Информационное сообщение
    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Сообщение об ошибке
    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
