package com.example.library.book.service;

import com.example.library.book.dto.BookDtos;
import com.example.library.book.model.Book;
import com.example.library.book.repo.BookRepository;
import com.example.library.common.exception.ApiException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    private final BookRepository repo;

    public BookService(BookRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Book create(BookDtos.CreateBookRequest req) {
        if (repo.findByIsbn(req.isbn()).isPresent()) {
            throw ApiException.badRequest("isbn already exists");
        }
        Book b = new Book();
        b.setIsbn(req.isbn());
        b.setTitle(req.title());
        b.setAuthor(req.author());
        b.setPublisher(req.publisher());
        b.setCategory(req.category());
        b.setStock(req.stock() == null ? 0 : req.stock());
        return repo.save(b);
    }

    public Book get(Long id) {
        return repo.findById(id).orElseThrow(() -> ApiException.notFound("book not found"));
    }

    public Page<Book> list(int page, int size, String q) {
        size = Math.min(Math.max(size, 1), 200);
        var pageable = PageRequest.of(Math.max(page, 0), size);
        if (q == null || q.isBlank()) {
            return repo.findAll(pageable);
        }
        return repo.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrIsbnContainingIgnoreCase(
                q, q, q, pageable
        );
    }

    @Transactional
    public Book update(Long id, BookDtos.UpdateBookRequest req) {
        Book b = get(id);
        if (req.title() != null) b.setTitle(req.title());
        if (req.author() != null) b.setAuthor(req.author());
        if (req.publisher() != null) b.setPublisher(req.publisher());
        if (req.category() != null) b.setCategory(req.category());
        if (req.stock() != null) b.setStock(req.stock());
        return repo.save(b);
    }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) throw ApiException.notFound("book not found");
        repo.deleteById(id);
    }

    @Transactional
    public Book changeStock(Long id, int delta) {
        Book b = get(id);
        int newStock = b.getStock() + delta;
        if (newStock < 0) throw ApiException.badRequest("insufficient stock");
        b.setStock(newStock);
        return repo.save(b);
    }
}
