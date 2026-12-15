package com.mockinterview.service;

import com.mockinterview.constant.AppConstants;
import com.mockinterview.dto.course.CourseFile;
import com.mockinterview.dto.course.CourseLesson;
import com.mockinterview.dto.course.CourseUnit;
import com.mockinterview.dto.course.LessonItem;
import com.mockinterview.dto.request.CompleteLessonRequest;
import com.mockinterview.dto.request.SaveNotebookItemRequest;
import com.mockinterview.dto.response.CourseSummaryResponse;
import com.mockinterview.dto.response.LessonResponse;
import com.mockinterview.dto.response.LessonResultResponse;
import com.mockinterview.dto.response.LessonSummaryResponse;
import com.mockinterview.dto.response.NextLessonResponse;
import com.mockinterview.dto.response.UnitSummaryResponse;
import com.mockinterview.entity.LessonCompletion;
import com.mockinterview.entity.enums.LessonState;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import com.mockinterview.repository.LessonCompletionRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Learning path: lesson states from completions, finishing a lesson (XP + notebook hand-off). */
@ApplicationScoped
public class CourseService extends BaseService<LessonCompletion, LessonCompletionRepository> {

    @Inject
    LessonCompletionRepository completionRepository;

    @Inject
    CourseCatalog catalog;

    @Inject
    NotebookService notebookService;

    @Override
    protected LessonCompletionRepository repository() {
        return completionRepository;
    }

    @Transactional
    public List<CourseSummaryResponse> courses() {
        return catalog.courses().stream().map(this::summary).toList();
    }

    @Transactional
    public LessonResponse lesson(String courseId, String lessonId) {
        CourseLesson lesson = catalog.lesson(courseId, lessonId);
        LessonState state = states(catalog.course(courseId)).get(lessonId);
        return new LessonResponse(courseId, catalog.unitOf(courseId, lessonId).title(), lesson, state);
    }

    @Transactional
    public LessonResultResponse complete(String courseId, String lessonId, CompleteLessonRequest result) {
        CourseLesson lesson = catalog.lesson(courseId, lessonId);
        if (result.correct() > result.total()) {
            throw new AppException(ErrorCode.LESSON_RESULT_INVALID);
        }
        int xp = AppConstants.LESSON_BASE_XP + result.correct();
        save(LessonCompletion.of(courseId, lessonId, result.correct(), result.total(), xp));
        int added = (int) lesson.items().stream().filter(item -> addToNotebook(item)).count();
        String next = catalog.nextLesson(courseId, lessonId).map(CourseLesson::id).orElse(null);
        return new LessonResultResponse(xp, accuracy(result.correct(), result.total()), completionRepository.totalXp(), added, next);
    }

    /** The first lesson not done in the course last studied (the first course when nothing was done yet). */
    @Transactional
    public Optional<NextLessonResponse> nextLesson() {
        String courseId = completionRepository.latest().map(LessonCompletion::getCourseId)
                .filter(AppConstants.COURSE_IDS::contains).orElse(AppConstants.COURSE_IDS.get(0));
        CourseFile course = catalog.course(courseId);
        Map<String, LessonState> states = states(course);
        return course.lessonsInOrder().stream().filter(l -> states.get(l.id()) == LessonState.OPEN).findFirst()
                .map(l -> new NextLessonResponse(courseId, course.title(), l.id(), l.title()));
    }

    @Transactional
    public long totalXp() {
        return completionRepository.totalXp();
    }

    private CourseSummaryResponse summary(CourseFile course) {
        Map<String, Integer> best = completionRepository.bestAccuracy(course.id());
        Map<String, LessonState> states = states(course, best);
        List<UnitSummaryResponse> units = course.units().stream().map(u -> unit(u, states, best)).toList();
        String current = course.lessonsInOrder().stream().map(CourseLesson::id)
                .filter(id -> states.get(id) == LessonState.OPEN).findFirst().orElse(null);
        return new CourseSummaryResponse(course.id(), course.title(), course.description(), course.level(), units,
                best.size(), course.lessonsInOrder().size(), completionRepository.courseXp(course.id()), current);
    }

    private UnitSummaryResponse unit(CourseUnit unit, Map<String, LessonState> states, Map<String, Integer> best) {
        return new UnitSummaryResponse(unit.id(), unit.title(), unit.lessons().stream()
                .map(l -> new LessonSummaryResponse(l.id(), l.title(), states.get(l.id()), l.items().size(), best.get(l.id())))
                .toList());
    }

    private Map<String, LessonState> states(CourseFile course) {
        return states(course, completionRepository.bestAccuracy(course.id()));
    }

    /** DONE when finished once; OPEN for the first lesson and any lesson right after a DONE one; else LOCKED. */
    private static Map<String, LessonState> states(CourseFile course, Map<String, Integer> done) {
        Map<String, LessonState> states = new java.util.LinkedHashMap<>();
        boolean previousDone = true;
        for (CourseLesson lesson : course.lessonsInOrder()) {
            boolean isDone = done.containsKey(lesson.id());
            states.put(lesson.id(), isDone ? LessonState.DONE : previousDone ? LessonState.OPEN : LessonState.LOCKED);
            previousDone = isDone;
        }
        return states;
    }

    private boolean addToNotebook(LessonItem item) {
        var request = new SaveNotebookItemRequest(item.type(), item.text(), null, item.meaning().vi(),
                item.example().en(), null, null, null);
        return notebookService.save(request).created();
    }

    private static int accuracy(int correct, int total) {
        return Math.round(correct * 100f / total);
    }
}
