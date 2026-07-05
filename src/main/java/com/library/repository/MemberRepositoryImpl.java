package com.library.repository;

import com.library.model.Member;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory thread-safe implementation of IMemberRepository.
 */
public class MemberRepositoryImpl implements IMemberRepository {
    private final Map<String, Member> members = new ConcurrentHashMap<>();

    @Override
    public void save(Member member) {
        if (member != null && member.getId() != null) {
            members.put(member.getId(), member);
        }
    }

    @Override
    public Optional<Member> findById(String id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(members.get(id));
    }

    @Override
    public List<Member> findAll() {
        return new ArrayList<>(members.values());
    }

    @Override
    public void deleteById(String id) {
        if (id != null) {
            members.remove(id);
        }
    }
}
