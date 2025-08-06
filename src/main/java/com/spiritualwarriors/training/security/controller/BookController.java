package com.spiritualwarriors.training.security.controller;

import com.spiritualwarriors.training.security.model.Book;
import com.spiritualwarriors.training.security.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/book")
public class BookController {

    @Autowired
    private BookService bookService;

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_libros.write')")
    public Book createBook(@RequestBody Book book, Authentication authentication) {
        validateCategory(book.getCategory(), authentication);
        return bookService.save(book);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_libros.write')")
    public void deleteBook(@PathVariable String id, Authentication authentication) {
        Book book = bookService.findById(id);
        if (book != null) {
            validateCategory(book.getCategory(), authentication);
            bookService.delete(id);
        }
    }

    @GetMapping("/title/{title}")
    @PreAuthorize("hasAuthority('SCOPE_libros.read')")
    public Book getBookByTitle(@PathVariable String title, Authentication authentication) {
        Book book = bookService.findByTitle(title);
        if (book != null) {
            validateCategory(book.getCategory(), authentication);
        }
        return book;
    }

    @GetMapping("/author/{author}")
    @PreAuthorize("hasAuthority('SCOPE_libros.read')")
    public List<Book> getBooksByAuthor(@PathVariable String author, Authentication authentication) {
        List<Book> books = bookService.findByAuthor(author);
        books.forEach(book -> validateCategory(book.getCategory(), authentication));
        return books;
    }

    @SuppressWarnings("unchecked")
    private void validateCategory(String category, Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken) {
            JwtAuthenticationToken jwtToken = (JwtAuthenticationToken) authentication;
            Map<String, Object> claims = jwtToken.getToken().getClaims();
            if (claims.containsKey("categorias")) {
                List<String> allowedCategories = (List<String>) claims.get("categorias");
                if (!allowedCategories.contains(category)) {
                    throw new SecurityException("User does not have access to category: " + category);
                }
            }
        }
    }
}