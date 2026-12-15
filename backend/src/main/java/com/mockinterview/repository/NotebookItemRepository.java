package com.mockinterview.repository;

import com.mockinterview.entity.NotebookItem;
import com.mockinterview.entity.enums.NotebookItemType;
import com.mockinterview.exception.ErrorCode;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class NotebookItemRepository extends BaseRepository<NotebookItem> {

    private static final String FIELD_CREATED_AT = "createdAt";
    private static final String FIELD_DUE_AT = "dueAt";
    private static final String PARAM_NOW = "now";
    private static final String PARAM_TYPE = "type";
    private static final String PARAM_QUERY = "q";
    private static final String PARAM_BOX = "box";
    private static final String LIKE_WILDCARD = "%";
    private static final String QUERY_DUE = "dueAt <= :now";
    private static final String QUERY_MASTERED = "box >= :box";
    private static final String QUERY_ALL = "1 = 1";
    private static final String QUERY_TYPE = " and type = :type";
    private static final String QUERY_TEXT = " and (lower(text) like :q or lower(coalesce(meaning, '')) like :q"
            + " or lower(coalesce(wrongForm, '')) like :q)";

    @Override
    protected ErrorCode notFoundCode() {
        return ErrorCode.NOTEBOOK_ITEM_NOT_FOUND;
    }

    public Optional<NotebookItem> findByNormalizedText(String normalized) {
        return find("normalizedText", normalized).firstResultOptional();
    }

    public List<NotebookItem> findDue(Instant now, int limit) {
        return find(QUERY_DUE, Sort.ascending(FIELD_DUE_AT), Parameters.with(PARAM_NOW, now)).page(0, limit).list();
    }

    public long countDue(Instant now) {
        return count(QUERY_DUE, Parameters.with(PARAM_NOW, now));
    }

    public long countMastered(int masteredBox) {
        return count(QUERY_MASTERED, Parameters.with(PARAM_BOX, masteredBox));
    }

    public long countByType(NotebookItemType type) {
        return count(PARAM_TYPE, type);
    }

    /** Newest first; type and query (text, meaning or wrong form contains) are optional filters. */
    public List<NotebookItem> search(NotebookItemType type, String query, int limit) {
        StringBuilder hql = new StringBuilder(QUERY_ALL);
        Parameters params = new Parameters();
        if (type != null) {
            hql.append(QUERY_TYPE);
            params.and(PARAM_TYPE, type);
        }
        if (query != null && !query.isBlank()) {
            hql.append(QUERY_TEXT);
            params.and(PARAM_QUERY, LIKE_WILDCARD + query.trim().toLowerCase() + LIKE_WILDCARD);
        }
        return find(hql.toString(), Sort.descending(FIELD_CREATED_AT), params).page(0, limit).list();
    }

    public List<NotebookItem> findRecent(int limit) {
        return findAll(Sort.descending(FIELD_CREATED_AT)).page(0, limit).list();
    }
}
