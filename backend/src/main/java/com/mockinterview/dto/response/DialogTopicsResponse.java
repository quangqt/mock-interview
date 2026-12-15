package com.mockinterview.dto.response;

import com.mockinterview.entity.enums.DialogTopic;

import java.util.List;

/**
 * available: the dataset file exists or dialogues are already stored; importing: the background import is running.
 */
public record DialogTopicsResponse(boolean available, boolean importing, long total, List<TopicCount> topics) {

    public record TopicCount(DialogTopic topic, long count) {
    }
}
