package com.mockinterview.service;

import com.mockinterview.entity.BaseEntity;
import com.mockinterview.repository.BaseRepository;

import java.util.UUID;

/** Template for services that own one aggregate. Subclasses expose their repository. */
public abstract class BaseService<E extends BaseEntity, R extends BaseRepository<E>> {

    protected abstract R repository();

    public E findOrThrow(UUID id) {
        return repository().getOrThrow(id);
    }

    protected E save(E entity) {
        repository().persist(entity);
        return entity;
    }

    protected void delete(UUID id) {
        repository().delete(findOrThrow(id));
    }
}
