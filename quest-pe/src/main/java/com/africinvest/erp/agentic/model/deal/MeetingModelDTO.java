package com.africinvest.erp.agentic.model.deal;

import com.africinvest.erp.dto.company.AttachmentModelDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class MeetingModelDTO {

    private Long id;
    private Long meetingDate;
    private String subject;
    private String type;
    private String category;
    private List<String> participants;
    private List<AttachmentModelDto> attachments;
}
