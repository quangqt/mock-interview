package com.mockinterview.exception;

import jakarta.ws.rs.core.Response.Status;

/** Every business error. The user-facing text is looked up by messageKey in i18n bundles. */
public enum ErrorCode {
    VALIDATION_FAILED(Status.BAD_REQUEST, "error.validation"),
    CV_REQUIRED(Status.BAD_REQUEST, "error.cv.required"),
    CV_UNSUPPORTED_TYPE(Status.BAD_REQUEST, "error.cv.unsupported"),
    CV_PARSE_FAILED(Status.BAD_REQUEST, "error.cv.parse"),
    CV_EMPTY(Status.BAD_REQUEST, "error.cv.empty"),
    ROLE_REQUIRED(Status.BAD_REQUEST, "error.role.required"),
    TOPIC_REQUIRED(Status.BAD_REQUEST, "error.topic.required"),
    SESSION_NOT_FOUND(Status.NOT_FOUND, "error.session.notFound"),
    SESSION_INVALID_STATE(Status.CONFLICT, "error.session.invalidState"),
    NO_PENDING_TURN(Status.CONFLICT, "error.session.noPendingTurn"),
    NOTEBOOK_ITEM_NOT_FOUND(Status.NOT_FOUND, "error.notebook.notFound"),
    DIALOG_NOT_FOUND(Status.NOT_FOUND, "error.dialog.notFound"),
    COURSE_NOT_FOUND(Status.NOT_FOUND, "error.course.notFound"),
    LESSON_NOT_FOUND(Status.NOT_FOUND, "error.lesson.notFound"),
    LESSON_RESULT_INVALID(Status.BAD_REQUEST, "error.lesson.resultInvalid"),
    DIALOGS_NOT_LOADED(Status.CONFLICT, "error.dialog.notLoaded"),
    LLM_UNAVAILABLE(Status.SERVICE_UNAVAILABLE, "error.llm.unavailable"),
    LLM_BAD_RESPONSE(Status.BAD_GATEWAY, "error.llm.badResponse"),
    LLM_NOT_CONFIGURED(Status.SERVICE_UNAVAILABLE, "error.llm.notConfigured"),
    INTERNAL(Status.INTERNAL_SERVER_ERROR, "error.internal");

    private final Status status;
    private final String messageKey;

    ErrorCode(Status status, String messageKey) {
        this.status = status;
        this.messageKey = messageKey;
    }

    public Status status() {
        return status;
    }

    public String messageKey() {
        return messageKey;
    }
}
