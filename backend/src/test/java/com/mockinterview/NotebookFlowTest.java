package com.mockinterview;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class NotebookFlowTest {

    private static final String NOTEBOOK = "/api/v1/notebook";
    private static final String REVIEWS = "/api/v1/reviews";

    @Test
    void saveIsIdempotentAndItemIsDueRightAway() {
        String body = item("PHRASE", "Look forward to " + UUID.randomUUID(), null);
        String id = given().contentType(ContentType.JSON).body(body).post(NOTEBOOK).then().statusCode(201)
                .body("box", equalTo(0)).body("mastered", equalTo(false)).extract().path("id");
        given().contentType(ContentType.JSON).body(body.replace("Look forward", "  look FORWARD")).post(NOTEBOOK)
                .then().statusCode(200).body("id", equalTo(id));
        given().get(REVIEWS + "/due?limit=100").then().statusCode(200).body("id", hasItem(id));
    }

    @Test
    void mistakeWithSameCorrectionButDifferentWrongFormIsANewItem() {
        String text = "I went " + UUID.randomUUID();
        String first = given().contentType(ContentType.JSON).body(item("MISTAKE", text, "I go")).post(NOTEBOOK)
                .then().statusCode(201).extract().path("id");
        given().contentType(ContentType.JSON).body(item("MISTAKE", text, "I goes")).post(NOTEBOOK)
                .then().statusCode(201).body("id", not(equalTo(first))).body("wrongForm", equalTo("I goes"));
    }

    @Test
    void reviewMovesItemOutOfTheDueList() {
        String id = save("VOCABULARY", "resilient " + UUID.randomUUID());
        given().contentType(ContentType.JSON).body(review(id, "GOOD")).post(REVIEWS).then().statusCode(200)
                .body("box", equalTo(1)).body("reviewCount", equalTo(1));
        given().get(REVIEWS + "/due?limit=100").then().statusCode(200).body("id", not(hasItem(id)));
        given().contentType(ContentType.JSON).body(review(id, "AGAIN")).post(REVIEWS).then().statusCode(200)
                .body("box", equalTo(0)).body("lapses", equalTo(1));
    }

    @Test
    void checkSentenceSuggestsAGradeAndExplainsInUiLanguage() {
        String text = "trade-off" + UUID.randomUUID().toString().substring(0, 4);
        String id = save("VOCABULARY", text);
        given().header("Accept-Language", "vi").contentType(ContentType.JSON)
                .body("{\"itemId\":\"" + id + "\",\"sentence\":\"There is a " + text + " here\",\"spoken\":false}")
                .post(REVIEWS + "/check-sentence").then().statusCode(200)
                .body("correct", equalTo(true)).body("suggestedGrade", equalTo("EASY"))
                .body("feedback", equalTo("Feedback in Vietnamese"));
        given().contentType(ContentType.JSON).body("{\"itemId\":\"" + id + "\",\"sentence\":\"Unrelated\"}")
                .post(REVIEWS + "/check-sentence").then().statusCode(200)
                .body("suggestedGrade", equalTo("AGAIN"));
    }

    @Test
    void readingUsesNotebookItems() {
        String text = "on the same page " + UUID.randomUUID();
        save("PHRASE", text);
        given().contentType(ContentType.JSON).body("{\"level\":\"B2\"}").post("/api/v1/reading").then().statusCode(200)
                .body("title", equalTo("Title B2"))
                .body("passage", containsString("- "))
                .body("translation", equalTo("Bản dịch"))
                .body("items.size()", greaterThanOrEqualTo(1));
    }

    @Test
    void statsListFilterAndDelete() {
        String text = "spin up " + UUID.randomUUID();
        String id = save("PHRASE", text);
        given().get(NOTEBOOK + "/stats").then().statusCode(200)
                .body("total", greaterThanOrEqualTo(1)).body("byType.PHRASE", greaterThanOrEqualTo(1))
                .body("due", notNullValue());
        given().get(NOTEBOOK + "?type=PHRASE&q=" + text.substring(8)).then().statusCode(200).body("id", hasItem(id));
        given().get(NOTEBOOK + "?type=GRAMMAR&q=" + text.substring(8)).then().statusCode(200).body("id", not(hasItem(id)));
        given().contentType(ContentType.JSON).body(review(id, "HARD")).post(REVIEWS).then().statusCode(200);
        given().delete(NOTEBOOK + "/" + id).then().statusCode(204);
        given().header("Accept-Language", "vi").delete(NOTEBOOK + "/" + id).then().statusCode(404)
                .body("message", equalTo("Không tìm thấy mục trong sổ tay."));
    }

    private String save(String type, String text) {
        return given().contentType(ContentType.JSON).body(item(type, text, null)).post(NOTEBOOK)
                .then().statusCode(201).extract().path("id");
    }

    private String item(String type, String text, String wrongForm) {
        String wrong = wrongForm == null ? "null" : "\"" + wrongForm + "\"";
        return "{\"type\":\"" + type + "\",\"text\":\"" + text + "\",\"wrongForm\":" + wrong
                + ",\"meaning\":\"meaning\",\"example\":\"An example with " + text + ".\"}";
    }

    private String review(String id, String grade) {
        return "{\"itemId\":\"" + id + "\",\"exercise\":\"CLOZE\",\"grade\":\"" + grade + "\"}";
    }
}
