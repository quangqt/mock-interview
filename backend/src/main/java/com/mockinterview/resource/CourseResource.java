package com.mockinterview.resource;

import com.mockinterview.constant.ApiPaths;
import com.mockinterview.dto.request.CompleteLessonRequest;
import com.mockinterview.service.CourseService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Learning path: courses, lessons and lesson results. */
@Path(ApiPaths.COURSES)
@Produces(MediaType.APPLICATION_JSON)
public class CourseResource extends BaseResource {

    @Inject
    CourseService courseService;

    @GET
    public Response list() {
        return ok(courseService.courses());
    }

    @GET
    @Path(ApiPaths.LESSON)
    public Response lesson(@PathParam(ApiPaths.PATH_PARAM_COURSE) String courseId,
                           @PathParam(ApiPaths.PATH_PARAM_LESSON) String lessonId) {
        return ok(courseService.lesson(courseId, lessonId));
    }

    @POST
    @Path(ApiPaths.LESSON_COMPLETE)
    @Consumes(MediaType.APPLICATION_JSON)
    public Response complete(@PathParam(ApiPaths.PATH_PARAM_COURSE) String courseId,
                             @PathParam(ApiPaths.PATH_PARAM_LESSON) String lessonId,
                             @Valid @NotNull CompleteLessonRequest request) {
        return ok(courseService.complete(courseId, lessonId, request));
    }
}
