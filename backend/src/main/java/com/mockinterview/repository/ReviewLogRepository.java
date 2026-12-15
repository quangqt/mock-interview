package com.mockinterview.repository;

import com.mockinterview.entity.ReviewLog;
import com.mockinterview.exception.ErrorCode;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ReviewLogRepository extends BaseRepository<ReviewLog> {

    private static final String QUERY_BY_ITEM = "item.id";
    private static final String QUERY_REVIEWED_SINCE = "select r.createdAt from ReviewLog r where r.createdAt >= :since";
    private static final String PARAM_SINCE = "since";

    /** When reviews were done since the given time (for the activity calendar). */
    public List<Instant> reviewedSince(Instant since) {
        return getEntityManager().createQuery(QUERY_REVIEWED_SINCE, Instant.class).setParameter(PARAM_SINCE, since).getResultList();
    }

    @Override
    protected ErrorCode notFoundCode() {
        return ErrorCode.NOTEBOOK_ITEM_NOT_FOUND;
    }

    public long deleteByItem(UUID itemId) {
        return delete(QUERY_BY_ITEM, itemId);
    }
}
