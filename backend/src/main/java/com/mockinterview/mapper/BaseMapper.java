package com.mockinterview.mapper;

import java.util.List;

/** Entity -> response DTO. */
public interface BaseMapper<E, D> {

    D toResponse(E entity);

    default List<D> toResponseList(List<E> entities) {
        return entities.stream().map(this::toResponse).toList();
    }
}
