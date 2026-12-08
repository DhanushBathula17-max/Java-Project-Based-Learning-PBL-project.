# Library Management System

A small JavaFX desktop micro-project using CSV file handling (no database).

## Features
- Add, update and delete books
- Search by book ID, title or author
- Issue one copy and return one copy
- Save and reload book data using `books.csv`

## Requirements
- JDK 17 or 21
- Matching JavaFX SDK
- IntelliJ IDEA

## Run in IntelliJ IDEA
1. Create/open a Java project and copy `src/Book.java`, `src/FileHandler.java` and `src/LibraryApp.java` into the source folder.
2. Add the JavaFX SDK `lib` folder: File > Project Structure > Libraries > + > Java.
3. Open Run > Edit Configurations and add VM options:
   `--module-path "C:\\javafx-sdk-21\\lib" --add-modules javafx.controls`
4. Replace the path with the location of your JavaFX SDK, then run `LibraryApp`.

The `books.csv` file is created in the application's working directory after the first save.
