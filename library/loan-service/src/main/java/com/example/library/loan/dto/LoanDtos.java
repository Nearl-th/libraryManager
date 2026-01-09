package com.example.library.loan.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public class LoanDtos {
    public record CreateLoanRequest(
            @NotNull Long userId,
            @NotNull Long bookId,
            @NotNull Instant dueAt
    ) {}

    public record ReturnLoanRequest(
            @NotNull Long loanId
    ) {}

    public record LoanView(
            Long id, Long userId, Long bookId, String status,
            Instant dueAt, Instant returnedAt, Instant createdAt
    ) {}
}
