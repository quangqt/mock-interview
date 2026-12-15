package com.mockinterview;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class SessionFlowTest {

    private static final String BASE = "/api/v1/sessions";
    private static final String CV_PAYLOAD = """
            {"mode":"CV_INTERVIEW","candidateName":"Quang","targetRole":"Java Developer","seniority":"SENIOR",
             "language":"EN","showTranslation":true,"totalTurns":4,"experienceNote":"7 years Quarkus"}""";
    private static final String DOMAIN_PAYLOAD = """
            {"mode":"DOMAIN_INTERVIEW","targetRole":"Backend Engineer","seniority":"MIDDLE","focus":"Kafka, PostgreSQL",
             "language":"VI","level":"B2","feedbackLanguage":"VI","totalTurns":3}""";
    private static final String DOMAIN_JAVA_PAYLOAD = """
            {"mode":"DOMAIN_INTERVIEW","targetRole":"Backend Engineer","seniority":"MIDDLE","programmingLanguage":"JAVA",
             "level":"B2","totalTurns":5}""";
    private static final String CHAT_PAYLOAD = """
            {"mode":"DAILY_CONVERSATION","topic":"Ordering coffee","level":"A2","totalTurns":3}""";

    @Inject
    StubLlmGateway stub;

    @Test
    void cvInterviewFlow() throws Exception {
        String id = createWithCv(CV_PAYLOAD, TestFiles.pdfCv("Senior Java developer with Quarkus and Kafka at MoMo"));
        start(id).body("currentTurn.stage", equalTo("OPENING"))
                .body("currentTurn.messageTranslation", equalTo("Câu hỏi 1"))
                .body("languageFeedback", equalTo(false));

        answer(id, "I am Quang", false).body("currentTurn.stage", equalTo("OPENING"));
        answer(id, "I like Quarkus", false).body("currentTurn.stage", equalTo("CV_DEEP_DIVE"));
        answer(id, "I designed the Kafka outbox", false).body("currentTurn.stage", equalTo("FOLLOW_UP"));
        answer(id, "Because of exactly-once needs", false)
                .body("currentTurn", nullValue())
                .body("readyToFinish", equalTo(true))
                .body("history", hasSize(4))
                .body("history[0].languageFeedback", nullValue());

        assertTrue(stub.lastQuestionPrompt().transcript().contains("I designed the Kafka outbox"));
        assertTrue(stub.lastQuestionPrompt().background().contains("Quarkus"));

        given().post(BASE + "/" + id + "/finish").then().statusCode(202).body("status", equalTo("EVALUATING"));
        awaitCompleted(id)
                .body("mode", equalTo("CV_INTERVIEW"))
                .body("overallScore", equalTo(StubLlmGateway.STUB_SCORE))
                .body("passed", equalTo(true))
                .body("strengths", hasSize(2))
                .body("turns", hasSize(4))
                .body("turns[0].suggestedAnswer", notNullValue())
                .body("turns[0].suggestedAnswerTranslation", equalTo("Gợi ý"));
    }

    @Test
    void domainInterviewIsEnglishWithFeedbackCards() {
        String id = create(DOMAIN_PAYLOAD);
        start(id).body("language", equalTo("EN"))
                .body("languageFeedback", equalTo(true))
                .body("title", equalTo("Backend Engineer"));
        assertTrue(stub.lastQuestionPrompt().background().contains("Kafka, PostgreSQL"));

        answer(id, "I go to work", true)
                .body("history[0].spoken", equalTo(true))
                .body("history[0].languageFeedback.corrected", equalTo("Fixed: I go to work"))
                .body("history[0].languageFeedback.mistakes[0].correction", equalTo("I went"))
                .body("history[0].languageFeedback.highlights[0].type", equalTo("PHRASE"));
        assertTrue(stub.lastReviewPrompt().inputMethod().startsWith("SPEECH"));
        assertTrue(stub.lastReviewPrompt().situation().contains("MIDDLE Backend Engineer"));

        answer(id, "Kafka keeps order per partition", false).body("currentTurn.stage", equalTo("DOMAIN_QUESTION"));
        assertEquals("TYPED", stub.lastReviewPrompt().inputMethod());
    }

    @Test
    void javaInterviewMixesBankTheoryAiTheoryAndPracticalQuestions() throws Exception {
        String id = create(DOMAIN_JAVA_PAYLOAD);
        start(id).body("currentTurn.stage", equalTo("OPENING"));
        // Plan for 5 questions: opening, theory (bank), practical, theory (AI), practical.
        String bankQuestion = answer(id, "I build APIs", false)
                .body("currentTurn.stage", equalTo("LANGUAGE_THEORY")).extract().path("currentTurn.message");
        assertFalse(bankQuestion.startsWith("Question "), "second question should come from the bank");
        answer(id, "A hash map uses buckets", false).body("currentTurn.stage", equalTo("DOMAIN_QUESTION"));
        assertTrue(stub.lastQuestionPrompt().languageFocus().startsWith("Java (core topics:"));
        answer(id, "I would add an index", false)
                .body("currentTurn.stage", equalTo("LANGUAGE_THEORY"))
                .body("currentTurn.message", equalTo("Question 4 LANGUAGE_THEORY"));
        answer(id, "volatile gives visibility", false).body("currentTurn.stage", equalTo("DOMAIN_QUESTION"));
        answer(id, "Use a queue", false).body("readyToFinish", equalTo(true));

        given().post(BASE + "/" + id + "/finish").then().statusCode(202);
        awaitCompleted(id)
                .body("turns[1].keyPoints.size()", greaterThan(1))
                .body("turns[2].keyPoints.size()", equalTo(0))
                .body("turns[0].technical", nullValue())
                .body("turns[2].technical", nullValue())
                .body("turns[1].technical.curated", equalTo(true))
                .body("turns[1].technical.verdict", equalTo("PARTLY_CORRECT"))
                .body("turns[1].technical.mistakes[0].claim", equalTo("A hash map uses buckets"))
                .body("turns[1].technical.correctAnswer", not(equalTo("Reference answer")))
                .body("turns[1].technical.sources[0]", startsWith("https://"))
                .body("turns[3].technical.curated", equalTo(false))
                .body("turns[3].technical.correctAnswer", equalTo("Reference answer"))
                .body("turns[3].technical.correctAnswerTranslation", equalTo("Đáp án tham khảo"))
                .body("turns[3].keyPoints", hasSize(2))
                .body("turns[3].technical.sources[0]", startsWith("https://docs.oracle.com"));
        assertTrue(stub.evaluationPrompts().stream().anyMatch(p -> !"none".equals(p.referencePoints())));
        assertTrue(stub.evaluationPrompts().stream().anyMatch(p -> "Reference answer".equals(p.referenceAnswer())));
        assertTrue(stub.evaluationPrompts().stream().anyMatch(p -> p.referenceAnswer().length() > 100), "bank answer");
    }

    @Test
    void conversationFlowScoresEnglishOnly() throws Exception {
        String id = create(CHAT_PAYLOAD);
        start(id).body("currentTurn.stage", equalTo("CONVERSATION"))
                .body("currentTurn.message", equalTo("Reply 1 about Ordering coffee"))
                .body("title", equalTo("Ordering coffee"));
        stub.failNextReview();
        answer(id, "A latte please", false).body("history[0].languageFeedback", nullValue());
        answer(id, "Large one", true).body("history[1].languageFeedback.score", equalTo(StubLlmGateway.STUB_LANGUAGE_SCORE));
        answer(id, "Thanks", false).body("readyToFinish", equalTo(true));

        given().post(BASE + "/" + id + "/finish").then().statusCode(202);
        awaitCompleted(id)
                .body("passed", nullValue())
                .body("overallScore", equalTo(StubLlmGateway.STUB_LANGUAGE_SCORE))
                .body("summary", equalTo("Good chat about Ordering coffee"))
                .body("turns[0].languageFeedback", notNullValue())
                .body("turns[0].suggestedAnswer", nullValue());
    }

    @Test
    void finishEarlyDropsUnansweredTurn() throws Exception {
        String id = createWithCv(CV_PAYLOAD, TestFiles.pdfCv("Mobile developer Flutter"));
        start(id);
        answer(id, "Hello", false);
        given().post(BASE + "/" + id + "/finish").then().statusCode(202);
        awaitCompleted(id).body("turns", hasSize(1));
    }

    @Test
    void cannotAnswerBeforeStart() {
        String id = create(CHAT_PAYLOAD);
        given().contentType(ContentType.JSON).body("{\"answer\":\"x\"}")
                .post(BASE + "/" + id + "/answer").then().statusCode(409)
                .body("code", equalTo("SESSION_INVALID_STATE"));
    }

    @Test
    void modeSpecificFieldsAreRequired() {
        given().multiPart("payload", "{\"mode\":\"DAILY_CONVERSATION\"}", "application/json")
                .post(BASE).then().statusCode(400).body("code", equalTo("TOPIC_REQUIRED"));
        given().multiPart("payload", "{\"mode\":\"DOMAIN_INTERVIEW\"}", "application/json")
                .post(BASE).then().statusCode(400).body("code", equalTo("ROLE_REQUIRED"));
        given().multiPart("payload", CV_PAYLOAD, "application/json")
                .post(BASE).then().statusCode(400).body("code", equalTo("CV_REQUIRED"));
    }

    @Test
    void errorsAreLocalized() {
        given().header("Accept-Language", "vi").get(BASE + "/" + UUID.randomUUID()).then().statusCode(404)
                .body("code", equalTo("SESSION_NOT_FOUND"))
                .body("message", equalTo("Không tìm thấy buổi luyện tập."));
    }

    @Test
    void rejectsUnsupportedFile() throws Exception {
        Path txt = Files.writeString(Files.createTempFile("cv", ".txt"), "hello");
        given().multiPart("payload", CV_PAYLOAD, "application/json").multiPart("file", txt.toFile())
                .post(BASE).then().statusCode(400).body("code", equalTo("CV_UNSUPPORTED_TYPE"));
    }

    @Test
    void optionsListAndLlmStatus() {
        given().get("/api/v1/meta/options").then().statusCode(200)
                .body("languages", hasSize(2)).body("modes", hasSize(3)).body("levels", hasSize(4));
        given().get("/api/v1/meta/llm").then().statusCode(200).body("reachable", equalTo(true));
        create(CHAT_PAYLOAD);
        given().get(BASE).then().statusCode(200).body("find { it.mode == 'DAILY_CONVERSATION' }.title", equalTo("Ordering coffee"));
    }

    @Test
    void dashboardShowsTodayActivityAndUnfinishedSession() {
        String id = create(CHAT_PAYLOAD);
        start(id);
        answer(id, "Hello there", false);
        given().get("/api/v1/dashboard").then().statusCode(200)
                .body("streakDays", org.hamcrest.Matchers.greaterThanOrEqualTo(1))
                .body("todayCount", org.hamcrest.Matchers.greaterThanOrEqualTo(1))
                .body("activity", hasSize(84))
                .body("inProgress.id", equalTo(id))
                .body("inProgress.answeredCount", equalTo(1))
                .body("recentSessions.size()", org.hamcrest.Matchers.lessThanOrEqualTo(5))
                .body("notebook.total", notNullValue());
    }

    private String create(String payload) {
        return given().multiPart("payload", payload, "application/json")
                .post(BASE).then().statusCode(201).body("status", equalTo("CREATED")).extract().path("id");
    }

    private String createWithCv(String payload, Path cv) {
        return given().multiPart("payload", payload, "application/json").multiPart("file", cv.toFile())
                .post(BASE).then().statusCode(201).body("status", equalTo("CREATED")).extract().path("id");
    }

    private ValidatableResponse start(String id) {
        return given().post(BASE + "/" + id + "/start").then().statusCode(200).body("status", equalTo("IN_PROGRESS"));
    }

    private ValidatableResponse answer(String id, String text, boolean spoken) {
        return given().contentType(ContentType.JSON).body("{\"answer\":\"" + text + "\",\"spoken\":" + spoken + "}")
                .post(BASE + "/" + id + "/answer").then().statusCode(200);
    }

    private ValidatableResponse awaitCompleted(String id) throws InterruptedException {
        for (int i = 0; i < 50; i++) {
            String status = given().get(BASE + "/" + id + "/report").then().extract().path("status");
            if ("COMPLETED".equals(status)) {
                return given().get(BASE + "/" + id + "/report").then().statusCode(200);
            }
            assertEquals(false, "EVALUATION_FAILED".equals(status), "evaluation failed");
            Thread.sleep(100);
        }
        throw new AssertionError("evaluation did not complete");
    }
}
