import javafx.application.Application;
import javafx.collections.*;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.*;

public class LibraryApp extends Application {
    private final ObservableList<Book> books =
            FXCollections.observableArrayList(FileHandler.loadBooks());
    private TableView<Book> table;
    private TextField idField, titleField, authorField, quantityField, searchField;
    private Label statusLabel;

    @Override
    public void start(Stage stage) {
        idField = new TextField(); idField.setPromptText("Book ID");
        titleField = new TextField(); titleField.setPromptText("Book title");
        authorField = new TextField(); authorField.setPromptText("Author");
        quantityField = new TextField(); quantityField.setPromptText("Quantity");

        Button addButton = new Button("Add Book");
        Button updateButton = new Button("Update Selected");
        Button deleteButton = new Button("Delete Selected");
        Button issueButton = new Button("Issue 1");
        Button returnButton = new Button("Return 1");

        HBox form = new HBox(8, idField, titleField, authorField, quantityField, addButton);
        form.setPadding(new Insets(12));

        searchField = new TextField();
        searchField.setPromptText("Search by ID, title or author...");
        table = createTable();

        FilteredList<Book> filtered = new FilteredList<>(books, b -> true);
        table.setItems(filtered);
        searchField.textProperty().addListener((obs, oldValue, value) -> {
            String q = value.toLowerCase().trim();
            filtered.setPredicate(b -> q.isEmpty() ||
                    b.getId().toLowerCase().contains(q) ||
                    b.getTitle().toLowerCase().contains(q) ||
                    b.getAuthor().toLowerCase().contains(q));
        });

        addButton.setOnAction(e -> addBook());
        updateButton.setOnAction(e -> updateBook());
        deleteButton.setOnAction(e -> deleteBook());
        issueButton.setOnAction(e -> changeQuantity(-1));
        returnButton.setOnAction(e -> changeQuantity(1));

        HBox actions = new HBox(8, updateButton, deleteButton, issueButton, returnButton);
        actions.setPadding(new Insets(10));
        statusLabel = new Label("Books: " + books.size());
        VBox root = new VBox(10, heading(), form, searchField, table, actions, statusLabel);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #f4f7fb; -fx-font-family: 'Arial';");

        stage.setTitle("Library Management System");
        stage.setScene(new Scene(root, 1000, 620));
        stage.show();
        refreshStatus();
    }

    private Label heading() {
        Label label = new Label("Library Management System");
        label.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #17365d;");
        return label;
    }

    private TableView<Book> createTable() {
        TableView<Book> t = new TableView<>();
        TableColumn<Book, String> id = new TableColumn<>("Book ID");
        id.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Book, String> title = new TableColumn<>("Title");
        title.setCellValueFactory(new PropertyValueFactory<>("title"));
        TableColumn<Book, String> author = new TableColumn<>("Author");
        author.setCellValueFactory(new PropertyValueFactory<>("author"));
        TableColumn<Book, Integer> qty = new TableColumn<>("Available Copies");
        qty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        t.getColumns().addAll(id, title, author, qty);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(new Label("No books found. Add a book to get started."));
        t.setPrefHeight(390);
        t.getSelectionModel().selectedItemProperty().addListener((obs, oldB, b) -> {
            if (b != null) {
                idField.setText(b.getId());
                titleField.setText(b.getTitle());
                authorField.setText(b.getAuthor());
                quantityField.setText(String.valueOf(b.getQuantity()));
            }
        });
        return t;
    }

    private void addBook() {
        try {
            String id = idField.getText().trim();
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            int qty = Integer.parseInt(quantityField.getText().trim());
            if (id.isEmpty() || title.isEmpty() || author.isEmpty() || qty < 0)
                throw new IllegalArgumentException();
            if (findBook(id) != null) {
                alert("A book with this ID already exists.");
                return;
            }
            books.add(new Book(id, title, author, qty));
            save();
            clearFields();
            refreshStatus();
        } catch (NumberFormatException ex) {
            alert("Quantity must be a whole number.");
        } catch (IllegalArgumentException ex) {
            alert("Enter all details. Quantity must be zero or greater.");
        }
    }

    private void updateBook() {
        Book selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { alert("Select a book first."); return; }
        try {
            String newId = idField.getText().trim();
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            int qty = Integer.parseInt(quantityField.getText().trim());
            Book duplicate = findBook(newId);
            if (newId.isEmpty() || title.isEmpty() || author.isEmpty() || qty < 0 ||
                    (duplicate != null && duplicate != selected)) throw new IllegalArgumentException();
            // Keep the selected record's ID unchanged to avoid accidental ID duplication.
            if (!newId.equals(selected.getId())) {
                alert("Book ID cannot be changed. Edit the other fields only.");
                return;
            }
            books.set(books.indexOf(selected), new Book(selected.getId(), title, author, qty));
            save(); refreshStatus();
        } catch (Exception ex) {
            alert("Enter a valid title, author and non-negative whole-number quantity.");
        }
    }

    private void deleteBook() {
        Book selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { alert("Select a book first."); return; }
        books.remove(selected);
        save(); clearFields(); refreshStatus();
    }

    private void changeQuantity(int change) {
        Book selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { alert("Select a book first."); return; }
        int next = selected.getQuantity() + change;
        if (next < 0) { alert("No copies are available to issue."); return; }
        selected.setQuantity(next);
        table.refresh();
        save(); refreshStatus();
    }

    private Book findBook(String id) {
        for (Book b : books) if (b.getId().equalsIgnoreCase(id)) return b;
        return null;
    }

    private void save() {
        try { FileHandler.saveBooks(books); }
        catch (RuntimeException ex) { alert(ex.getMessage()); }
    }

    private void clearFields() {
        idField.clear(); titleField.clear(); authorField.clear(); quantityField.clear();
        table.getSelectionModel().clearSelection();
    }

    private void refreshStatus() {
        int totalCopies = books.stream().mapToInt(Book::getQuantity).sum();
        statusLabel.setText("Book titles: " + books.size() + "     |     Available copies: " + totalCopies);
    }

    private void alert(String message) {
        new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK).showAndWait();
    }

    public static void main(String[] args) { launch(args); }
}