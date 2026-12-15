package com.mockinterview;

import com.mockinterview.service.DialogImportService;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
class DialogFlowTest {

    private static final String BASE = "/api/v1/dialogs";
    private static final String DATASET = """
            [
             {"dialogue_id":"t-1","domains":["Work"],"turns":[{"utterance":"Hi, are you new here?"},{"utterance":"Yes, I started today."},
               {"utterance":"Welcome to the team!"},{"utterance":"Thanks, nice to meet you."}],"extra":1},
             {"dialogue_id":"t-2","domains":["Work"],"turns":[{"utterance":"Too short"},{"utterance":"Yes"}]},
             {"dialogue_id":"t-3","domains":["Unknown"],"turns":[{"utterance":"a"},{"utterance":"b"},{"utterance":"c"},{"utterance":"d"}]},
             {"dialogue_id":"t-4","domains":["Tourism"],"turns":[{"utterance":"Where is the station?"},{"utterance":"Go straight on."},
               {"utterance":"Is it far?"},{"utterance":"About five minutes."},{"utterance":"Thank you!"}]}
            ]""";

    @Inject
    DialogImportService importService;

    @Inject
    StubLlmGateway stub;

    @Test
    void importsServesAndTranslatesOnce() {
        assertEquals(2, importService.importFrom(stream()));
        assertEquals(0, importService.importFrom(stream()), "second import must skip existing dialogues");

        given().get(BASE + "/topics").then().statusCode(200)
                .body("available", equalTo(true)).body("total", equalTo(2)).body("topics", hasSize(2))
                .body("topics[0].topic", equalTo("WORK"));
        String id = given().queryParam("topic", "WORK").get(BASE + "/random").then().statusCode(200)
                .body("lines", hasSize(4)).body("lines[0].speaker", equalTo("A")).body("lines[1].speaker", equalTo("B"))
                .body("lines[0].text", equalTo("Hi, are you new here?")).body("lines[0].translation", nullValue())
                .extract().path("id");

        int before = stub.dialogTranslations();
        given().post(BASE + "/" + id + "/translate").then().statusCode(200)
                .body("translated", equalTo(true)).body("lines[3].translation", equalTo("Dòng 4"));
        given().post(BASE + "/" + id + "/translate").then().statusCode(200).body("translated", equalTo(true));
        assertEquals(before + 1, stub.dialogTranslations(), "a stored translation is reused");

        given().queryParam("topic", "POLITICS").get(BASE + "/random").then().statusCode(409);
    }

    private static ByteArrayInputStream stream() {
        return new ByteArrayInputStream(DATASET.getBytes(StandardCharsets.UTF_8));
    }
}
