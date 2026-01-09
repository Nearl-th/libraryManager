package com.example.library.loan.mq;

import java.time.Instant;

public class LoanEvents {
    public record LoanCreatedEvent(Long loanId, Long userId, Long bookId, Instant createdAt) {}
    public record LoanReturnedEvent(Long loanId, Long userId, Long bookId, Instant returnedAt) {}
}
