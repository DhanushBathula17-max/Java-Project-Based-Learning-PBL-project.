import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FileHandler {
    private static final Path FILE = Paths.get("books.csv");

    public static List<Book> loadBooks() {
        List<Book> books = new ArrayList<>();
        if (!Files.exists(FILE)) return books;

        try (BufferedReader reader = Files.newBufferedReader(FILE)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split(",", -1);
                if (p.length == 4) {
                    try {
                        books.add(new Book(p[0], p[1], p[2], Integer.parseInt(p[3])));
                    } catch (NumberFormatException ignored) { }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not read books.csv: " + e.getMessage());
        }
        return books;
    }

    public static void saveBooks(List<Book> books) {
        try (BufferedWriter writer = Files.newBufferedWriter(FILE)) {
            for (Book b : books) {
                writer.write(b.getId() + "," + clean(b.getTitle()) + "," +
                             clean(b.getAuthor()) + "," + b.getQuantity());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not save books.csv: " + e.getMessage());
        }
    }

    private static String clean(String value) {
        return value.replace(",", " ").replace("\n", " ").trim();
    }
}