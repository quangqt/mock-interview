package com.mockinterview.repository;

import com.mockinterview.entity.PracticeTurn;
import com.mockinterview.exception.ErrorCode;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class PracticeTurnRepository extends BaseRepository<PracticeTurn> {

    private static final String QUERY_BANK_COUNTS =
            "select t.bankQuestionId, count(t) from PracticeTurn t where t.bankQuestionId in :ids group by t.bankQuestionId";
    private static final String PARAM_IDS = "ids";
    private static final String QUERY_ANSWERED_SINCE = "select t.answeredAt from PracticeTurn t where t.answeredAt >= :since";
    private static final String PARAM_SINCE = "since";

    @Override
    protected ErrorCode notFoundCode() {
        return ErrorCode.SESSION_NOT_FOUND;
    }

    /** How many times each bank question was asked, over all sessions (missing = never). */
    public Map<String, Long> countByBankQuestion(List<String> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        return getEntityManager().createQuery(QUERY_BANK_COUNTS, Object[].class).setParameter(PARAM_IDS, ids)
                .getResultStream().collect(Collectors.toMap(r -> (String) r[0], r -> (Long) r[1]));
    }

    /** When answers were given since the given time (for the activity calendar). */
    public List<Instant> answeredSince(Instant since) {
        return getEntityManager().createQuery(QUERY_ANSWERED_SINCE, Instant.class).setParameter(PARAM_SINCE, since).getResultList();
    }
}
