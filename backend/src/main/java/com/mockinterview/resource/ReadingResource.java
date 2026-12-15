package com.mockinterview.resource;

import com.mockinterview.constant.ApiPaths;
import com.mockinterview.dto.request.ReadingRequest;
import com.mockinterview.i18n.LocaleResolver;
import com.mockinterview.service.ReadingService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Reading practice built from the notebook. The translation follows the UI language. */
@Path(ApiPaths.READING)
@Produces(MediaType.APPLICATION_JSON)
public class ReadingResource extends BaseResource {

    @Inject
    ReadingService readingService;

    @Inject
    LocaleResolver localeResolver;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response generate(ReadingRequest request) {
        return ok(readingService.generate(request == null ? null : request.level(), localeResolver.language()));
    }
}
