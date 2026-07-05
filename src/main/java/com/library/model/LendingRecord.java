package com.library.model;

import com.library.model.enums.LendingStatus;
import java.time.LocalDate;

/**
 * Represents a lending transaction (issue/return) in the library system.
 */
public class LendingRecord {
    private String id;
    private String bookId;
    private String memberId;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private LendingStatus status;

    public LendingRecord(String id, String bookId, String memberId, LocalDate issueDate, int borrowDurationDays) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = issueDate.plusDays(borrowDurationDays);
        this.status = LendingStatus.ACTIVE;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
        this.status = LendingStatus.RETURNED;
    }

    public LendingStatus getStatus() {
        // Automatically check if active loan has passed its due date without being returned
        if (status == LendingStatus.ACTIVE && LocalDate.now().isAfter(dueDate)) {
            return LendingStatus.OVERDUE;
        }
        return status;
    }

    public void setStatus(LendingStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "LendingRecord{" +
                "id='" + id + '\'' +
                ", bookId='" + bookId + '\'' +
                ", memberId='" + memberId + '\'' +
                ", issueDate=" + issueDate +
                ", dueDate=" + dueDate +
                ", returnDate=" + returnDate +
                ", status=" + getStatus() +
                '}';
    }
}
