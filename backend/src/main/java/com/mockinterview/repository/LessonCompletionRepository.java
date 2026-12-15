package com.mockinterview.repository;

import com.mockinterview.entity.LessonCompletion;
import com.mockinterview.exception.ErrorCode;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class LessonCompletionRepository extends BaseRepository<LessonCompletion> {

    private static final String QUERY_BEST = "select c.lessonId, max(c.correct * 100 / c.total) from LessonCompletion c"
            + " where c.courseId = :course group by c.lessonId";
    private static final String QUERY_XP = "select coalesce(sum(c.xp), 0) from LessonCompletion c";
    private static final String QUERY_COURSE_XP = QUERY_XP + " where c.courseId = :course";
    private static final String QUERY_SINCE = "select c.createdAt from LessonCompletion c where c.createdAt >= :since";
    private static final String QUERY_LATEST = "from LessonCompletion order by createdAt desc";
    private static final String PARAM_COURSE = "course";
    private static final String PARAM_SINCE = "since";

    @Override
    protected ErrorCode notFoundCode() {
        return ErrorCode.LESSON_NOT_FOUND;
    }

    /** Best accuracy (0-100) per completed lesson of a course; a lesson missing from the map was never done. */
    public Map<String, Integer> bestAccuracy(String courseId) {
        Map<String, Integer> best = new HashMap<>();
        getEntityManager().createQuery(QUERY_BEST, Object[].class).setParameter(PARAM_COURSE, courseId)
                .getResultList().forEach(row -> best.put((String) row[0], ((Number) row[1]).intValue()));
        return best;
    }

    public long totalXp() {
        return getEntityManager().createQuery(QUERY_XP, Number.class).getSingleResult().longValue();
    }

    public long courseXp(String courseId) {
        return getEntityManager().createQuery(QUERY_COURSE_XP, Number.class).setParameter(PARAM_COURSE, courseId)
                .getSingleResult().longValue();
    }

    /** When lessons were finished since the given time (for the activity calendar). */
    public List<Instant> completedSince(Instant since) {
        return getEntityManager().createQuery(QUERY_SINCE, Instant.class).setParameter(PARAM_SINCE, since).getResultList();
    }

    public Optional<LessonCompletion> latest() {
        return find(QUERY_LATEST).firstResultOptional();
    }
}
