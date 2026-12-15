package com.mockinterview.repository;

import com.mockinterview.entity.SampleDialog;
import com.mockinterview.entity.enums.DialogTopic;
import com.mockinterview.exception.ErrorCode;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@ApplicationScoped
public class SampleDialogRepository extends BaseRepository<SampleDialog> {

    private static final String FIELD_TOPIC = "topic";
    private static final String QUERY_COUNT_BY_TOPIC = "select d.topic, count(d) from SampleDialog d group by d.topic";
    private static final String QUERY_SOURCE_IDS = "select d.sourceId from SampleDialog d";

    @Override
    protected ErrorCode notFoundCode() {
        return ErrorCode.DIALOG_NOT_FOUND;
    }

    public Map<DialogTopic, Long> countByTopic() {
        Map<DialogTopic, Long> counts = new EnumMap<>(DialogTopic.class);
        getEntityManager().createQuery(QUERY_COUNT_BY_TOPIC, Object[].class).getResultStream()
                .forEach(r -> counts.put((DialogTopic) r[0], (Long) r[1]));
        return counts;
    }

    /** The dialogue at a given position within a topic (callers pick a random position). */
    public Optional<SampleDialog> findByTopicAt(DialogTopic topic, int position) {
        return find(FIELD_TOPIC, topic).range(position, position).firstResultOptional();
    }

    public Set<String> allSourceIds() {
        return new HashSet<>(getEntityManager().createQuery(QUERY_SOURCE_IDS, String.class).getResultList());
    }
}
