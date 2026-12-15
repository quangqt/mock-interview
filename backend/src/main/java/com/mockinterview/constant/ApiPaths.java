package com.mockinterview.constant;

/** All REST paths live here. Never hard-code a path in a resource class. */
public final class ApiPaths {

    public static final String API_ROOT = "/api/v1";
    public static final String SESSIONS = API_ROOT + "/sessions";
    public static final String META = API_ROOT + "/meta";
    public static final String NOTEBOOK = API_ROOT + "/notebook";
    public static final String REVIEWS = API_ROOT + "/reviews";
    public static final String READING = API_ROOT + "/reading";
    public static final String DASHBOARD = API_ROOT + "/dashboard";
    public static final String DIALOGS = API_ROOT + "/dialogs";
    public static final String COURSES = API_ROOT + "/courses";
    public static final String LESSON = "/{courseId}/lessons/{lessonId}";
    public static final String LESSON_COMPLETE = LESSON + "/complete";
    public static final String PATH_PARAM_COURSE = "courseId";
    public static final String PATH_PARAM_LESSON = "lessonId";
    public static final String TOPICS = "/topics";
    public static final String RANDOM = "/random";
    public static final String TRANSLATE = "/{id}/translate";
    public static final String QUERY_TOPIC = "topic";

    public static final String ID = "/{id}";
    public static final String START = ID + "/start";
    public static final String ANSWER = ID + "/answer";
    public static final String FINISH = ID + "/finish";
    public static final String REPORT = ID + "/report";
    public static final String OPTIONS = "/options";
    public static final String STATS = "/stats";
    public static final String DUE = "/due";
    public static final String CHECK_SENTENCE = "/check-sentence";
    public static final String QUERY_TYPE = "type";
    public static final String QUERY_SEARCH = "q";
    public static final String QUERY_LIMIT = "limit";
    public static final String HEALTH_LLM = "/llm";

    public static final String PATH_PARAM_ID = "id";

    private ApiPaths() {
    }
}
