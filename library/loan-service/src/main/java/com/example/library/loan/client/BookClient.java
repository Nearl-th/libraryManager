package com.example.library.loan.client;

import com.example.library.common.api.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "book-service", path = "/api/v1/books", fallback = BookClientFallback.class)
public interface BookClient {
    @PostMapping("/{id}/stock")
    ApiResponse<?> changeStock(@PathVariable("id") Long id, @RequestParam("delta") int delta);
}
