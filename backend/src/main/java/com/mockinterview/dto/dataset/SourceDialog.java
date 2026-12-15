package com.mockinterview.dto.dataset;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** One dialogue as stored in the DailyDialog (ConvLab) dialogues.json; only the fields we import. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SourceDialog(@JsonProperty("dialogue_id") String dialogueId, List<String> domains, List<Turn> turns) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Turn(String utterance) {
    }
}
