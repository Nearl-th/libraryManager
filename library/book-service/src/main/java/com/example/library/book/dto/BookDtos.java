package com.example.library.book.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class BookDtos {
    public record CreateBookRequest(
            @NotBlank @Size(max = 32) String isbn,
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 100) String author,
            @Size(max = 100) String publisher,
            @Size(max = 50) String category,
            @Min(0) Integer stock
    ) {}

    public record UpdateBookRequest(
            @Size(max = 200) String title,
            @Size(max = 100) String author,
            @Size(max = 100) String publisher,
            @Size(max = 50) String category,
            @Min(0) Integer stock
    ) {}
}
