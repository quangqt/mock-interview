package com.mockinterview.resource;

import com.mockinterview.ai.LlmGateway;
import com.mockinterview.config.AppConfig;
import com.mockinterview.constant.ApiPaths;
import com.mockinterview.constant.AppConstants;
import com.mockinterview.constant.FileTypes;
import com.mockinterview.dto.response.OptionsResponse;
import com.mockinterview.entity.enums.EnglishLevel;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.entity.enums.PracticeMode;
import com.mockinterview.entity.enums.ProgrammingLanguage;
import com.mockinterview.entity.enums.Seniority;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.stream.Stream;

/** Form options and LLM health for the frontend. */
@Path(ApiPaths.META)
@Produces(MediaType.APPLICATION_JSON)
public class MetaResource extends BaseResource {

    @Inject
    AppConfig config;

    @Inject
    LlmGateway llmGateway;

    @GET
    @Path(ApiPaths.OPTIONS)
    public Response options() {
        var interview = config.interview();
        List<String> fileTypes = Stream.concat(FileTypes.PDF_EXTENSIONS.stream(), FileTypes.WORD_EXTENSIONS.stream())
                .sorted().toList();
        return ok(new OptionsResponse(List.of(PracticeMode.values()), List.of(LanguageCode.values()),
                List.of(Seniority.values()), List.of(EnglishLevel.values()), interview.defaultQuestions(),
                config.practice().defaultConversationTurns(), AppConstants.MIN_TURNS, AppConstants.MAX_TURNS,
                interview.passThreshold(), fileTypes, List.of(ProgrammingLanguage.values())));
    }

    @GET
    @Path(ApiPaths.HEALTH_LLM)
    public Response llmStatus() {
        return ok(llmGateway.status());
    }
}
