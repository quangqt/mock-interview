package com.mockinterview.resource;

import com.mockinterview.constant.ApiPaths;
import com.mockinterview.dto.request.CheckSentenceRequest;
import com.mockinterview.dto.request.ReviewRequest;
import com.mockinterview.i18n.LocaleResolver;
import com.mockinterview.mapper.NotebookItemMapper;
import com.mockinterview.service.ReviewService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Spaced review of notebook items. Explanations of sentence checks follow the UI language. */
@Path(ApiPaths.REVIEWS)
@Produces(MediaType.APPLICATION_JSON)
public class ReviewResource extends BaseResource {

    @Inject
    ReviewService reviewService;

    @Inject
    NotebookItemMapper mapper;

    @Inject
    LocaleResolver localeResolver;

    @GET
    @Path(ApiPaths.DUE)
    public Response due(@QueryParam(ApiPaths.QUERY_LIMIT) Integer limit) {
        return ok(mapper.toResponseList(reviewService.due(limit)));
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response review(@Valid @NotNull ReviewRequest request) {
        return ok(mapper.toResponse(reviewService.review(request)));
    }

    @POST
    @Path(ApiPaths.CHECK_SENTENCE)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response checkSentence(@Valid @NotNull CheckSentenceRequest request) {
        return ok(reviewService.checkSentence(request, localeResolver.language()));
    }
}
