package com.mockinterview.resource;

import com.mockinterview.constant.ApiPaths;
import com.mockinterview.service.DashboardService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Home screen data. */
@Path(ApiPaths.DASHBOARD)
@Produces(MediaType.APPLICATION_JSON)
public class DashboardResource extends BaseResource {

    @Inject
    DashboardService dashboardService;

    @GET
    public Response get() {
        return ok(dashboardService.build());
    }
}
