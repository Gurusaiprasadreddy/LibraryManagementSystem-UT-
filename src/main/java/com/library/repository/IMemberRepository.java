package com.library.repository;

import com.library.model.Member;
import java.util.List;
import java.util.Optional;

/**
 * Interface for Member data operations.
 */
public interface IMemberRepository {
    void save(Member member);
    Optional<Member> findById(String id);
    List<Member> findAll();
    void deleteById(String id);
}
