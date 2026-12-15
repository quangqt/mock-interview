package com.mockinterview.resource;

import com.mockinterview.constant.ApiPaths;
import com.mockinterview.constant.AppConstants;
import com.mockinterview.dto.request.AnswerRequest;
import com.mockinterview.dto.request.CreateSessionRequest;
import com.mockinterview.mapper.SessionMapper;
import com.mockinterview.service.SessionService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.util.UUID;

/** Practice sessions of every mode. The CV file part is only needed for CV_INTERVIEW. */
@Path(ApiPaths.SESSIONS)
@Produces(MediaType.APPLICATION_JSON)
public class SessionResource extends BaseResource {

    @Inject
    SessionService sessionService;

    @Inject
    SessionMapper mapper;

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response create(@RestForm(AppConstants.MULTIPART_PAYLOAD) @PartType(MediaType.APPLICATION_JSON)
                           @Valid @NotNull CreateSessionRequest payload,
                           @RestForm(AppConstants.MULTIPART_FILE) FileUpload file) {
        var session = sessionService.create(payload, file == null ? null : file.fileName(),
                file == null ? null : file.uploadedFile());
        var location = UriBuilder.fromPath(ApiPaths.SESSIONS).path(session.getId().toString()).build();
        return created(location, mapper.toResponse(session));
    }

    @GET
    public Response list() {
        return ok(sessionService.recent(AppConstants.RECENT_SESSIONS_LIMIT));
    }

    @GET
    @Path(ApiPaths.ID)
    public Response get(@PathParam(ApiPaths.PATH_PARAM_ID) UUID id) {
        return ok(mapper.toResponse(sessionService.get(id)));
    }

    @POST
    @Path(ApiPaths.START)
    public Response start(@PathParam(ApiPaths.PATH_PARAM_ID) UUID id) {
        return ok(mapper.toResponse(sessionService.start(id)));
    }

    @POST
    @Path(ApiPaths.ANSWER)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response answer(@PathParam(ApiPaths.PATH_PARAM_ID) UUID id, @Valid @NotNull AnswerRequest request) {
        return ok(mapper.toResponse(sessionService.answer(id, request)));
    }

    @POST
    @Path(ApiPaths.FINISH)
    public Response finish(@PathParam(ApiPaths.PATH_PARAM_ID) UUID id) {
        return accepted(mapper.toReport(sessionService.finish(id)));
    }

    @GET
    @Path(ApiPaths.REPORT)
    public Response report(@PathParam(ApiPaths.PATH_PARAM_ID) UUID id) {
        return ok(mapper.toReport(sessionService.get(id)));
    }

    @DELETE
    @Path(ApiPaths.ID)
    public Response delete(@PathParam(ApiPaths.PATH_PARAM_ID) UUID id) {
        sessionService.remove(id);
        return noContent();
    }
}
