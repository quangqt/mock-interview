package com.mockinterview.repository;

import com.mockinterview.entity.PracticeSession;
import com.mockinterview.entity.enums.SessionStatus;
import com.mockinterview.exception.ErrorCode;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PracticeSessionRepository extends BaseRepository<PracticeSession> {

    private static final String FIELD_CREATED_AT = "createdAt";

    @Override
    protected ErrorCode notFoundCode() {
        return ErrorCode.SESSION_NOT_FOUND;
    }

    public Optional<PracticeSession> findLatestInProgress() {
        return find("status", Sort.descending(FIELD_CREATED_AT), SessionStatus.IN_PROGRESS).firstResultOptional();
    }

    public List<PracticeSession> findRecent(int limit) {
        return findAll(Sort.descending(FIELD_CREATED_AT)).page(0, limit).list();
    }
}
