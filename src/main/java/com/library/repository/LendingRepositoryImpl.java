package com.library.repository;

import com.library.model.LendingRecord;
import com.library.model.enums.LendingStatus;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory thread-safe implementation of ILendingRepository.
 */
public class LendingRepositoryImpl implements ILendingRepository {
    private final Map<String, LendingRecord> records = new ConcurrentHashMap<>();

    @Override
    public void save(LendingRecord record) {
        if (record != null && record.getId() != null) {
            records.put(record.getId(), record);
        }
    }

    @Override
    public Optional<LendingRecord> findById(String id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(records.get(id));
    }

    @Override
    public List<LendingRecord> findAll() {
        return new ArrayList<>(records.values());
    }

    @Override
    public Optional<LendingRecord> findActiveByBookId(String bookId) {
        if (bookId == null) return Optional.empty();
        return records.values().stream()
                .filter(r -> r.getBookId().equals(bookId) && 
                        (r.getStatus() == LendingStatus.ACTIVE || r.getStatus() == LendingStatus.OVERDUE))
                .findFirst();
    }

    @Override
    public List<LendingRecord> findByMemberId(String memberId) {
        if (memberId == null) return new ArrayList<>();
        return records.values().stream()
                .filter(r -> r.getMemberId().equals(memberId))
                .collect(Collectors.toList());
    }
}
