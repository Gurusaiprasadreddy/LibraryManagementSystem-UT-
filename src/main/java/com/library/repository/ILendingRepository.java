package com.library.repository;

import com.library.model.LendingRecord;
import java.util.List;
import java.util.Optional;

/**
 * Interface for Lending Transaction data operations.
 */
public interface ILendingRepository {
    void save(LendingRecord record);
    Optional<LendingRecord> findById(String id);
    List<LendingRecord> findAll();
    Optional<LendingRecord> findActiveByBookId(String bookId);
    List<LendingRecord> findByMemberId(String memberId);
}
