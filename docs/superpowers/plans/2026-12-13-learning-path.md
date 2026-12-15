# Learning path Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Duolingo-style courses (Everyday English + IT English) with big one-task lesson screens, progress, XP and notebook hand-off.

**Architecture:** Curated course JSON in backend resources, served by CourseService; completions stored in `lesson_completion`. The browser builds the exercise sequence from the lesson data (pure `lessonBuilder`) and checks answers locally.

**Tech Stack:** Quarkus, Hibernate Panache, Jackson; React 18 + TS, react-i18next, vitest.

**Spec:** docs/superpowers/specs/2026-12-13-learning-path-design.md

## Global Constraints
- Conventions skill: layer by package, base classes, no hard-coded strings (EN+VI i18n, constants), AppException(ErrorCode) only.
- Two courses `daily` and `it`, 6 units x 3 lessons, 4-5 items + 3 sentences + 4-6 line dialogue per lesson.
- XP per run = 10 + number of exercises right on the first try.
- No LLM call anywhere in a lesson.
- `mvn verify` and `npm run build && npm test` green; PROGRESS.md + README updated.

## Review Focus
- Arrange-words: punctuation and capitalisation must not make a right answer wrong (normalise like the cloze check).
- Typing what you hear: apostrophes (don't / don’t) and extra spaces accepted.
- Mic unavailable / denied: speak screens can be skipped and do not count as wrong.
- Unknown course or lesson id: 404 with a localized message, not 500.
- Replaying a done lesson: notebook items not duplicated (existing unique key), XP added again, unlock unchanged.

---

### Task 1: Course content + loader
**Files:** Create `resources/course/daily.json`, `resources/course/it.json`, `dto/course/{CourseFile,CourseUnit,CourseLesson,LessonItem,LessonSentence,DialogueLine,Bilingual}.java`, `service/CourseCatalog.java`; Modify `PromptPaths` (COURSE_TEMPLATE), `ErrorCode` (COURSE_NOT_FOUND, LESSON_NOT_FOUND + bundles); Test `CourseCatalogTest`.
**Produces:** `CourseCatalog.courses(): List<CourseFile>`, `course(String id)`, `lesson(String courseId, String lessonId): CourseLesson`, `nextLesson(courseId, lessonId): Optional<CourseLesson>`.
- [ ] Test: both files load; 6 units x 3 lessons; ids unique across courses; every item has vi meaning and an example containing the item text (case-insensitive); every sentence and dialogue line has en+vi; unknown ids throw AppException with the right code.
- [ ] Write content (Claude), implement loader, run `mvn -Dtest=CourseCatalogTest test`.

### Task 2: Progress API
**Files:** Create `entity/LessonCompletion.java`, `repository/LessonCompletionRepository.java`, `service/CourseService.java`, `resource/CourseResource.java`, `dto/request/CompleteLessonRequest(correct,total)`, `dto/response/{CourseSummaryResponse,UnitSummaryResponse,LessonSummaryResponse,LessonResponse,LessonResultResponse}`, `entity/enums/LessonState`; Modify `ApiPaths` (COURSES, LESSON, COMPLETE), `DashboardService/Response` (+ totalXp, nextLesson; completions count as activity); Test `CourseFlowTest`.
- [ ] Test: GET /courses → first lesson OPEN, rest LOCKED; POST complete → xp = 10 + correct, items in notebook, next lesson OPEN; second complete → notebook count unchanged, xp summed; bad ids → 404; total > correct validation (correct ≤ total) → 400; dashboard totalXp and todayCount include it.
- [ ] Implement, run tests.

### Task 3: Lesson builder (frontend, pure)
**Files:** Create `models/course.ts`, `api/CourseApi.ts`, `utils/lessonBuilder.ts`, `utils/answerMatch.ts`; Test `lessonBuilder.test.ts`.
**Produces:** `buildLesson(lesson, seed?): Step[]` with Step kinds INTRO, MEANING, WORD, LISTEN_PICK, ARRANGE, TYPE_HEARD, GAP, SPEAK, DIALOGUE; `normalizeAnswer(s)`, `sameAnswer(a,b)`.
- [ ] Test: one INTRO per item before its first exercise; every item exercised at least twice; ARRANGE tiles = sentence words + 2-3 distractors; MEANING options 4, unique, contains the right one; DIALOGUE last; sameAnswer ignores case, punctuation, curly apostrophes, spaces.

### Task 4: Learn screens
**Files:** Create `screens/LearnScreen.tsx`, `screens/LessonScreen.tsx`, `components/lesson/*` (PathNode, CheckBar, ChoiceGrid, ArrangeTiles, TypeHeard, SpeakStep, DialogueStep, IntroCard, LessonDone); Modify routes, App, Sidebar, dashboard, i18n EN/VI, global.css.
- [ ] Wrong steps re-queued; Enter/1-4 keys; focus mode without sidebar; build + test; check in Chrome.

### Task 5: Bigger practice session screen + docs
**Files:** Modify SessionScreen/QuestionCard/AnswerBox CSS, base font 17px; PROGRESS.md, README, spec status.
- [ ] Build, tests, Chrome check of session screen.
