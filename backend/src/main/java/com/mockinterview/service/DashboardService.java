package com.mockinterview.service;

import com.mockinterview.constant.AppConstants;
import com.mockinterview.dto.response.ActivityDayResponse;
import com.mockinterview.dto.response.DashboardResponse;
import com.mockinterview.repository.LessonCompletionRepository;
import com.mockinterview.repository.PracticeTurnRepository;
import com.mockinterview.repository.ReviewLogRepository;
import com.mockinterview.util.ActivityUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/** Builds the home screen. Days are counted in the server time zone (the app runs on the learner's machine). */
@ApplicationScoped
public class DashboardService {

    @Inject
    SessionService sessionService;

    @Inject
    PracticeTurnRepository turnRepository;

    @Inject
    ReviewLogRepository logRepository;

    @Inject
    NotebookService notebookService;

    @Inject
    CourseService courseService;

    @Inject
    LessonCompletionRepository completionRepository;

    @Transactional
    public DashboardResponse build() {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);
        LocalDate first = today.minusDays(AppConstants.ACTIVITY_DAYS - 1L);
        Map<LocalDate, Long> perDay = activity(first.atStartOfDay(zone).toInstant(), zone);
        var inProgress = sessionService.latestInProgress().orElse(null);
        var recent = sessionService.recent(AppConstants.DASHBOARD_RECENT_SESSIONS);
        return new DashboardResponse(ActivityUtils.streak(perDay, today), perDay.getOrDefault(today, 0L),
                days(first, perDay), notebookService.stats(), inProgress, recent,
                courseService.totalXp(), courseService.nextLesson().orElse(null));
    }

    private Map<LocalDate, Long> activity(Instant since, ZoneId zone) {
        List<Instant> events = new ArrayList<>(turnRepository.answeredSince(since));
        events.addAll(logRepository.reviewedSince(since));
        events.addAll(completionRepository.completedSince(since));
        return ActivityUtils.countByDay(events, zone);
    }

    /** One entry per day from `first` to today, zero when nothing happened. */
    private List<ActivityDayResponse> days(LocalDate first, Map<LocalDate, Long> perDay) {
        return IntStream.range(0, AppConstants.ACTIVITY_DAYS).mapToObj(first::plusDays)
                .map(d -> new ActivityDayResponse(d, perDay.getOrDefault(d, 0L))).toList();
    }
}
