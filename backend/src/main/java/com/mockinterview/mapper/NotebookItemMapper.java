package com.mockinterview.mapper;

import com.mockinterview.dto.response.NotebookItemResponse;
import com.mockinterview.entity.NotebookItem;
import com.mockinterview.policy.SchedulingPolicy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class NotebookItemMapper implements BaseMapper<NotebookItem, NotebookItemResponse> {

    @Inject
    SchedulingPolicy schedulingPolicy;

    @Override
    public NotebookItemResponse toResponse(NotebookItem i) {
        return new NotebookItemResponse(i.getId(), i.getType(), i.getText(), i.getWrongForm(), i.getMeaning(),
                i.getExample(), i.getSourceSentence(), i.getSourceSessionId(), i.getBox(),
                i.getBox() >= schedulingPolicy.masteredBox(), i.getDueAt(), i.getReviewCount(), i.getLapses(),
                i.getCreatedAt());
    }
}
