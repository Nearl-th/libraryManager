package com.example.library.loan.controller;

import com.example.library.common.api.ApiResponse;
import com.example.library.loan.dto.LoanDtos;
import com.example.library.loan.model.LoanRecord;
import com.example.library.loan.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/loans")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @PostMapping
    public ApiResponse<LoanRecord> create(@RequestBody @Valid LoanDtos.CreateLoanRequest req) {
        return ApiResponse.created(service.create(req), "Loan created successfully");
    }

    @GetMapping("/{id}")
    public ApiResponse<LoanRecord> get(@PathVariable("id") Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping("/{id}/return")
    public ApiResponse<LoanRecord> returnBook(@PathVariable("id") Long id) {
        return ApiResponse.ok(service.returnBook(id));
    }
}
