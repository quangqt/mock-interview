package com.mockinterview;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

@QuarkusTest
class CourseFlowTest {

    private static final String COURSES = "/api/v1/courses";
    private static final String IT_LESSON = COURSES + "/it/lessons/";

    /** Uses the IT course only: other tests never touch it, so its state is known here. */
    @Test
    void finishingALessonUnlocksTheNextOneAndFillsTheNotebook() {
        given().get(COURSES).then().statusCode(200).body("$", hasSize(2))
                .body("[1].id", equalTo("it")).body("[1].totalLessons", equalTo(18))
                .body("[1].currentLessonId", equalTo("t1-1"))
                .body("[1].units[0].lessons[0].state", equalTo("OPEN"))
                .body("[1].units[0].lessons[1].state", equalTo("LOCKED"));
        given().get(IT_LESSON + "t1-1").then().statusCode(200)
                .body("lesson.items", hasSize(5)).body("unitTitle.vi", equalTo("Họp daily standup"))
                .body("state", equalTo("OPEN"));
        long notebookBefore = notebookTotal();
        int xpBefore = given().get(COURSES).then().extract().path("[1].xp");

        given().contentType(ContentType.JSON).body("{\"correct\":12,\"total\":15}").post(IT_LESSON + "t1-1/complete")
                .then().statusCode(200).body("xp", equalTo(22)).body("accuracy", equalTo(80))
                .body("itemsAdded", equalTo(5)).body("nextLessonId", equalTo("t1-2"));
        given().get(COURSES).then().body("[1].units[0].lessons[0].state", equalTo("DONE"))
                .body("[1].units[0].lessons[0].bestAccuracy", equalTo(80))
                .body("[1].units[0].lessons[1].state", equalTo("OPEN"));

        given().contentType(ContentType.JSON).body("{\"correct\":15,\"total\":15}").post(IT_LESSON + "t1-1/complete")
                .then().statusCode(200).body("itemsAdded", equalTo(0)).body("xp", equalTo(25));
        given().get(COURSES).then().body("[1].xp", equalTo(xpBefore + 47)).body("[1].units[0].lessons[0].bestAccuracy", equalTo(100));
        given().get("/api/v1/notebook/stats").then().body("total", equalTo((int) notebookBefore + 5));
        given().get("/api/v1/dashboard").then().statusCode(200).body("totalXp", greaterThanOrEqualTo(47))
                .body("todayCount", greaterThanOrEqualTo(2)).body("nextLesson.lessonId", equalTo("t1-2"))
                .body("nextLesson.courseId", equalTo("it"));
    }

    private static long notebookTotal() {
        return given().get("/api/v1/notebook/stats").then().extract().<Number>path("total").longValue();
    }

    @Test
    void lastLessonHasNoNextAndBadInputIsRejected() {
        given().contentType(ContentType.JSON).body("{\"correct\":3,\"total\":3}").post(IT_LESSON + "t6-3/complete")
                .then().statusCode(200).body("nextLessonId", nullValue());
        given().contentType(ContentType.JSON).body("{\"correct\":5,\"total\":3}").post(IT_LESSON + "t6-2/complete")
                .then().statusCode(400).body("code", equalTo("LESSON_RESULT_INVALID"));
        given().contentType(ContentType.JSON).body("{\"correct\":1,\"total\":0}").post(IT_LESSON + "t6-2/complete")
                .then().statusCode(400);
        given().header("Accept-Language", "vi").get(IT_LESSON + "nope").then().statusCode(404)
                .body("code", equalTo("LESSON_NOT_FOUND")).body("message", notNullValue());
        given().get(COURSES + "/nope/lessons/d1-1").then().statusCode(404).body("code", equalTo("COURSE_NOT_FOUND"));
    }
}
