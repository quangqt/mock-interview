package com.mockinterview.repository;

import com.mockinterview.entity.BaseEntity;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;

import java.util.UUID;

/** Shared repository behaviour for every BaseEntity. Subclasses only declare which not-found code to use. */
public abstract class BaseRepository<T extends BaseEntity> implements PanacheRepositoryBase<T, UUID> {

    protected abstract ErrorCode notFoundCode();

    public T getOrThrow(UUID id) {
        return findByIdOptional(id).orElseThrow(() -> new AppException(notFoundCode(), id));
    }
}
