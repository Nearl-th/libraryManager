package com.example.library.loan.service;

import com.example.library.common.exception.ApiException;
import com.example.library.loan.client.BookClient;
import com.example.library.loan.dto.LoanDtos;
import com.example.library.loan.model.LoanRecord;
import com.example.library.loan.mq.LoanEvents;
import com.example.library.loan.mq.LoanPublisher;
import com.example.library.loan.repo.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class LoanService {

    private final LoanRepository repo;
    private final BookClient bookClient;
    private final LoanPublisher publisher;

    public LoanService(LoanRepository repo, BookClient bookClient, LoanPublisher publisher) {
        this.repo = repo;
        this.bookClient = bookClient;
        this.publisher = publisher;
    }

    @Transactional
    public LoanRecord create(LoanDtos.CreateLoanRequest req) {
        // 1) 扣减库存（delta=-1）
        var resp = bookClient.changeStock(req.bookId(), -1);
        if (resp.code() != 200) {
            throw ApiException.badRequest("cannot borrow book: " + resp.message());
        }

        // 2) 创建借阅记录
        var loan = new LoanRecord();
        loan.setUserId(req.userId());
        loan.setBookId(req.bookId());
        loan.setStatus("BORROWED");
        loan.setDueAt(req.dueAt());
        repo.save(loan);

        // 3) 发送事件（可选）
        publisher.publishCreated(new LoanEvents.LoanCreatedEvent(loan.getId(), loan.getUserId(), loan.getBookId(), Instant.now()));
        return loan;
    }

    public LoanRecord get(Long id) {
        return repo.findById(id).orElseThrow(() -> ApiException.notFound("loan not found"));
    }

    @Transactional
    public LoanRecord returnBook(Long loanId) {
        var loan = get(loanId);
        if ("RETURNED".equals(loan.getStatus())) {
            return loan;
        }
        // 增加库存（delta=+1）
        var resp = bookClient.changeStock(loan.getBookId(), +1);
        if (resp.code() != 200) {
            throw ApiException.badRequest("cannot return book: " + resp.message());
        }

        loan.setStatus("RETURNED");
        loan.setReturnedAt(Instant.now());
        repo.save(loan);

        publisher.publishReturned(new LoanEvents.LoanReturnedEvent(loan.getId(), loan.getUserId(), loan.getBookId(), loan.getReturnedAt()));
        return loan;
    }
}
