package com.mockinterview.ai;

import com.mockinterview.dto.ai.GeneratedQuestion;
import com.sun.net.httpserver.HttpServer;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the real LangChain4j wiring: prompt files load, variables resolve, Ollama replies parse. */
class LangChainWiringTest {

    private static final String JSON_REPLY = "{\\\"question\\\":\\\"Why Quarkus?\\\",\\\"translation\\\":\\\"Vì sao Quarkus?\\\"}";

    @Test
    void promptTemplatesResolveAllVariables() {
        AtomicReference<ChatRequest> captured = new AtomicReference<>();
        ChatModel fake = new ChatModel() {
            @Override
            public ChatResponse doChat(ChatRequest request) {
                captured.set(request);
                return ChatResponse.builder().aiMessage(AiMessage.from("{\"question\":\"Q\",\"translation\":\"\"}")).build();
            }
        };
        InterviewerAi ai = AiServices.builder(InterviewerAi.class).chatModel(fake).build();
        String raw = ai.nextQuestion("English", "Vietnamese", "Java Developer", "SENIOR", "CV TEXT", "NOTES",
                "Q1: hi\nA1: hello", "FOLLOW_UP", "dig deeper", "Java (core topics: Collections)", 2, 8);
        String all = captured.get().messages().toString();
        assertTrue(all.contains("CV TEXT"));
        assertTrue(all.contains("question 2 of 8"));
        assertTrue(all.contains("Java (core topics: Collections)"));
        assertTrue(all.contains("SENIOR Java Developer"));
        assertTrue(!all.contains("{{"), "unresolved template variable");
        assertEquals("Q", new LlmJsonParser().parse(raw, GeneratedQuestion.class).question());
    }

    @Test
    void evaluatorTemplatesResolveAllVariables() {
        AtomicReference<ChatRequest> captured = new AtomicReference<>();
        ChatModel fake = new ChatModel() {
            @Override
            public ChatResponse doChat(ChatRequest request) {
                captured.set(request);
                return ChatResponse.builder().aiMessage(AiMessage.from("{}")).build();
            }
        };
        EvaluatorAi ai = AiServices.builder(EvaluatorAi.class).chatModel(fake).build();
        ai.evaluateTurn("English", "Vietnamese", "Vietnamese", "QC Engineer", "JUNIOR", "BG", "What is EP?", "ANSWER",
                "POINTS", "REFERENCE", "THEORY");
        String evaluation = captured.get().messages().toString();
        assertTrue(evaluation.contains("REFERENCE") && evaluation.contains("Question kind: THEORY"));
        assertTrue(!evaluation.contains("{{"), "unresolved template variable");
        ai.writeReferenceAnswer("English", "Vietnamese", "Mobile Developer", "MIDDLE", "React Native (core topics: Navigation)",
                "What is a FlatList?");
        String reference = captured.get().messages().toString();
        assertTrue(reference.contains("React Native (core topics: Navigation)") && reference.contains("What is a FlatList?"));
        assertTrue(!reference.contains("{{"), "unresolved template variable");
    }

    @Test
    void tutorAndPartnerTemplatesResolveAllVariables() {
        AtomicReference<ChatRequest> captured = new AtomicReference<>();
        ChatModel fake = new ChatModel() {
            @Override
            public ChatResponse doChat(ChatRequest request) {
                captured.set(request);
                return ChatResponse.builder().aiMessage(AiMessage.from("{}")).build();
            }
        };
        AiServices.builder(TutorAi.class).chatModel(fake).build()
                .review("Everyday conversation about: coffee", "B1", "Vietnamese", "What would you like?", "I want coffee", "TYPED");
        String review = captured.get().messages().toString();
        assertTrue(review.contains("I want coffee") && review.contains("CEFR level B1") && review.contains("in Vietnamese"));
        assertTrue(!review.contains("{{"), "unresolved variable in review prompt");

        AiServices.builder(ConversationPartnerAi.class).chatModel(fake).build()
                .nextReply("Ordering coffee", "A2", "NONE", "", 1, 10);
        String reply = captured.get().messages().toString();
        assertTrue(reply.contains("Ordering coffee") && reply.contains("number 1 of about 10"));
        assertTrue(!reply.contains("{{"), "unresolved variable in conversation prompt");

        TutorAi tutor = AiServices.builder(TutorAi.class).chatModel(fake).build();
        tutor.checkSentence("B1", "Vietnamese", "look forward to", "PHRASE", "mong chờ", "I look forward to it", "TYPED");
        assertTrue(captured.get().messages().toString().contains("item: look forward to"));
        assertTrue(!captured.get().messages().toString().contains("{{"), "unresolved variable in check prompt");
        tutor.writeReading("B2", "Vietnamese", "- look forward to (mong chờ)");
        assertTrue(captured.get().messages().toString().contains("- look forward to (mong chờ)"));
        assertTrue(!captured.get().messages().toString().contains("{{"), "unresolved variable in reading prompt");
        tutor.translateDialog("B1", "Vietnamese", 2, "1. A: Hi there\n2. B: Hello");
        assertTrue(captured.get().messages().toString().contains("2. B: Hello"));
        assertTrue(captured.get().messages().toString().contains("exactly 2 translations"));
        assertTrue(!captured.get().messages().toString().contains("{{"), "unresolved variable in translate prompt");

        AiServices.builder(EvaluatorAi.class).chatModel(fake).build()
                .summarizeConversation("Ordering coffee", "B2", "English", "AI: hi\nLearner: hello");
        assertTrue(!captured.get().messages().toString().contains("{{"), "unresolved variable in summary prompt");
    }

    @Test
    void ollamaModelTalksToOllamaApi() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        AtomicReference<String> body = new AtomicReference<>();
        server.createContext("/api/chat", ex -> {
            body.set(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] out = ("{\"model\":\"qwen3:8b\",\"created_at\":\"2026-01-01T00:00:00Z\",\"message\":{\"role\":\"assistant\",\"content\":\""
                    + JSON_REPLY + "\"},\"done\":true,\"done_reason\":\"stop\",\"prompt_eval_count\":5,\"eval_count\":5}")
                    .getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().add("Content-Type", "application/json");
            ex.sendResponseHeaders(200, out.length);
            ex.getResponseBody().write(out);
            ex.close();
        });
        server.start();
        try {
            ChatModel model = OllamaChatModel.builder()
                    .baseUrl("http://127.0.0.1:" + server.getAddress().getPort())
                    .modelName("qwen3:8b").think(false).responseFormat(ResponseFormat.JSON)
                    .timeout(Duration.ofSeconds(10)).build();
            InterviewerAi ai = AiServices.builder(InterviewerAi.class).chatModel(model).build();
            String raw = ai.nextQuestion("English", "Vietnamese", "Dev", "JUNIOR", "cv", "", "", "OPENING", "warm up", "none", 1, 5);
            GeneratedQuestion q = new LlmJsonParser().parse(raw, GeneratedQuestion.class);
            assertEquals("Why Quarkus?", q.question());
            assertEquals("Vì sao Quarkus?", q.translation());
            assertTrue(body.get().replaceAll("\\s", "").contains("\"format\":\"json\""), body.get());
            assertTrue(body.get().replaceAll("\\s", "").contains("\"think\":false"), body.get());
        } finally {
            server.stop(0);
        }
    }
}
