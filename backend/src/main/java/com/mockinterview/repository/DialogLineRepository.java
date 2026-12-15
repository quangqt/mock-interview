package com.mockinterview.repository;

import com.mockinterview.entity.DialogLine;
import com.mockinterview.exception.ErrorCode;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DialogLineRepository extends BaseRepository<DialogLine> {

    @Override
    protected ErrorCode notFoundCode() {
        return ErrorCode.DIALOG_NOT_FOUND;
    }
}
