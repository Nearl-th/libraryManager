package com.example.library.loan.client;

import com.example.library.common.api.ApiResponse;
import org.springframework.stereotype.Component;

@Component
public class BookClientFallback implements BookClient {
    @Override
    public ApiResponse<?> changeStock(Long id, int delta) {
        return ApiResponse.fail(503, "book-service unavailable (fallback)");
    }
}
