package com.mockinterview.dto.response;

import java.util.List;

/**
 * Home screen: what to do now (next lesson, due reviews, unfinished session) and how the habit is going.
 * inProgress and nextLesson may be null.
 */
public record DashboardResponse(int streakDays, long todayCount, List<ActivityDayResponse> activity,
                                NotebookStatsResponse notebook, SessionListItemResponse inProgress,
                                List<SessionListItemResponse> recentSessions,
                                long totalXp, NextLessonResponse nextLesson) {
}
