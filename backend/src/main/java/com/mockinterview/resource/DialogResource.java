package com.mockinterview.resource;

import com.mockinterview.constant.ApiPaths;
import com.mockinterview.entity.enums.DialogTopic;
import com.mockinterview.service.DialogService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.UUID;

/** Sample everyday dialogues (DailyDialog) for listening, reading and role play. */
@Path(ApiPaths.DIALOGS)
@Produces(MediaType.APPLICATION_JSON)
public class DialogResource extends BaseResource {

    @Inject
    DialogService dialogService;

    @GET
    @Path(ApiPaths.TOPICS)
    public Response topics() {
        return ok(dialogService.topics());
    }

    @GET
    @Path(ApiPaths.RANDOM)
    public Response random(@QueryParam(ApiPaths.QUERY_TOPIC) DialogTopic topic) {
        return ok(dialogService.random(topic));
    }

    @POST
    @Path(ApiPaths.TRANSLATE)
    public Response translate(@PathParam(ApiPaths.PATH_PARAM_ID) UUID id) {
        return ok(dialogService.translate(id));
    }
}
