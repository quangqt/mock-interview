package com.mockinterview.mapper;

import com.mockinterview.dto.response.DialogLineResponse;
import com.mockinterview.dto.response.DialogResponse;
import com.mockinterview.entity.SampleDialog;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DialogMapper implements BaseMapper<SampleDialog, DialogResponse> {

    @Override
    public DialogResponse toResponse(SampleDialog d) {
        return new DialogResponse(d.getId(), d.getTopic(), d.isTranslated(), d.getLines().stream()
                .map(l -> new DialogLineResponse(l.getOrderIndex(), l.getSpeaker(), l.getText(), l.getTranslation())).toList());
    }
}
