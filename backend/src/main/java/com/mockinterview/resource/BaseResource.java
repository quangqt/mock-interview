package com.mockinterview.resource;

import jakarta.ws.rs.core.Response;

import java.net.URI;

/** Small helpers so resources stay one-liners. */
public abstract class BaseResource {

    protected Response ok(Object body) {
        return Response.ok(body).build();
    }

    protected Response created(URI location, Object body) {
        return Response.created(location).entity(body).build();
    }

    protected Response accepted(Object body) {
        return Response.accepted(body).build();
    }

    protected Response noContent() {
        return Response.noContent().build();
    }
}
