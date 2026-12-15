package com.mockinterview.exception;

import com.mockinterview.dto.response.ErrorResponse;
import com.mockinterview.i18n.LocaleResolver;
import com.mockinterview.i18n.MessageService;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.List;

/** Converts every exception into a localized ErrorResponse. */
public class GlobalExceptionMapper {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionMapper.class);
    private static final String FIELD_SEPARATOR = ": ";

    @Inject
    MessageService messages;

    @Inject
    LocaleResolver localeResolver;

    @ServerExceptionMapper
    public Response mapApp(AppException e) {
        return build(e.errorCode(), List.of(), e.args());
    }

    @ServerExceptionMapper
    public Response mapValidation(ConstraintViolationException e) {
        List<String> details = e.getConstraintViolations().stream().map(this::describe).toList();
        return build(ErrorCode.VALIDATION_FAILED, details);
    }

    @ServerExceptionMapper
    public Response mapWebApplication(WebApplicationException e) {
        return e.getResponse();
    }

    @ServerExceptionMapper
    public Response mapUnexpected(Exception e) {
        LOG.error("Unexpected error", e);
        return build(ErrorCode.INTERNAL, List.of());
    }

    private Response build(ErrorCode code, List<String> details, Object... args) {
        String message = messages.get(code.messageKey(), localeResolver.resolve(), args);
        return Response.status(code.status()).entity(new ErrorResponse(code.name(), message, details)).build();
    }

    private String describe(ConstraintViolation<?> v) {
        return v.getPropertyPath() + FIELD_SEPARATOR + v.getMessage();
    }
}
