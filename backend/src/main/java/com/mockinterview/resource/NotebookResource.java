package com.mockinterview.resource;

import com.mockinterview.constant.ApiPaths;
import com.mockinterview.dto.request.SaveNotebookItemRequest;
import com.mockinterview.entity.enums.NotebookItemType;
import com.mockinterview.mapper.NotebookItemMapper;
import com.mockinterview.service.NotebookService;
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
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

import java.util.UUID;

/** Notebook of saved grammar, vocabulary, phrases and mistakes. */
@Path(ApiPaths.NOTEBOOK)
@Produces(MediaType.APPLICATION_JSON)
public class NotebookResource extends BaseResource {

    @Inject
    NotebookService notebookService;

    @Inject
    NotebookItemMapper mapper;

    /** 201 for a new item, 200 with the existing item when it was already saved. */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response save(@Valid @NotNull SaveNotebookItemRequest request) {
        var result = notebookService.save(request);
        var body = mapper.toResponse(result.item());
        if (!result.created()) {
            return ok(body);
        }
        return created(UriBuilder.fromPath(ApiPaths.NOTEBOOK).path(result.item().getId().toString()).build(), body);
    }

    @GET
    public Response list(@QueryParam(ApiPaths.QUERY_TYPE) NotebookItemType type, @QueryParam(ApiPaths.QUERY_SEARCH) String query) {
        return ok(mapper.toResponseList(notebookService.list(type, query)));
    }

    @GET
    @Path(ApiPaths.STATS)
    public Response stats() {
        return ok(notebookService.stats());
    }

    @DELETE
    @Path(ApiPaths.ID)
    public Response delete(@PathParam(ApiPaths.PATH_PARAM_ID) UUID id) {
        notebookService.remove(id);
        return noContent();
    }
}
