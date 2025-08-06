package com.spiritualwarriors.training.security.service;

import com.spiritualwarriors.training.security.model.Book;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class BookService {

    private final ConcurrentHashMap<String, Book> books = new ConcurrentHashMap<>();

    @PostConstruct
    public void initializeData() {
        // Libros de Fiction
        Book book1 = new Book(UUID.randomUUID().toString(), "El Quijote", "Miguel de Cervantes", 863, "Fiction", "En un lugar de la Mancha...");

        // Libros de Non-Fiction
        Book book5 = new Book(UUID.randomUUID().toString(), "El arte de la guerra", "Sun Tzu", 273, "Non-Fiction", "Sun Tzu dijo: La guerra es de vital importancia...");
        
        // Libros de Science
        Book book7 = new Book(UUID.randomUUID().toString(), "Breve historia del tiempo", "Stephen Hawking", 256, "Science", "No sabemos por qué el universo existe...");

        books.put(book1.getId(), book1);
        books.put(book5.getId(), book5);
        books.put(book7.getId(), book7);
        
        System.out.println("Datos de ejemplo cargados: " + books.size() + " libros");
    }

    public Book save(Book book) {
        String id = UUID.randomUUID().toString();
        book.setId(id);
        books.put(id, book);
        return book;
    }

    public void delete(String id) {
        books.remove(id);
    }

    public Book findByTitle(String title) {
        return books.values().stream()
                .filter(book -> book.getTitle().equalsIgnoreCase(title))
                .findFirst()
                .orElse(null);
    }

    public List<Book> findByAuthor(String author) {
        return books.values().stream()
                .filter(book -> book.getAuthor().equalsIgnoreCase(author))
                .collect(Collectors.toList());
    }

    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    public Book findById(String id) {
        return books.get(id);
    }
}