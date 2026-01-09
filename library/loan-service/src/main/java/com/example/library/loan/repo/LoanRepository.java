package com.example.library.loan.repo;

import com.example.library.loan.model.LoanRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<LoanRecord, Long> {
    Page<LoanRecord> findByUserId(Long userId, Pageable pageable);
    Page<LoanRecord> findByBookId(Long bookId, Pageable pageable);
}
