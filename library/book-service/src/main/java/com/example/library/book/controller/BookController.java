package com.example.library.book.controller;

import com.example.library.book.dto.BookDtos;
import com.example.library.book.model.Book;
import com.example.library.book.service.BookService;
import com.example.library.common.api.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/books")
@Validated
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @PostMapping
    public ApiResponse<Book> create(@RequestBody @Valid BookDtos.CreateBookRequest req) {
        return ApiResponse.created(service.create(req), "Book created successfully");
    }

    @GetMapping("/{id}")
    public ApiResponse<Book> get(@PathVariable("id") Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @GetMapping
    public ApiResponse<Page<Book>> list(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size",defaultValue = "10") @Min(1) int size,
            @RequestParam(value = "q",required = false) String q
    ) {
        return ApiResponse.ok(service.list(page, size, q));
    }

    @PutMapping("/{id}")
    public ApiResponse<Book> update(@PathVariable("id") Long id, @RequestBody @Valid BookDtos.UpdateBookRequest req) {
        return ApiResponse.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ApiResponse.ok(null);
    }

    // internal endpoint for loan-service
    @PostMapping("/{id}/stock")
    public ApiResponse<Book> changeStock(@PathVariable("id") Long id, @RequestParam("delta") int delta) {
        return ApiResponse.ok(service.changeStock(id, delta));
    }
}
