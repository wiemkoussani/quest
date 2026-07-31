package com.africinvest.erp.agentic.model.activity;

import com.africinvest.erp.dto.crm.ParameterModelDTO;
import com.africinvest.erp.dto.thirdParty.ExternalCalendarDto;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
public class ActivityModelDTO {

    private String introducedDate;

    private ParameterModelDTO type;

    private String subject;

    private String notes;

    private boolean multipleDays;

    private Date introducedTime;

    private Date concludedDate;

    private Date concludedTime;

    private String typeRelatedLink;

    private boolean relatedToExternalCalendar;

    private ExternalCalendarDto externalCalendar;

    private List<String> externalParticipants;

    private List<String> internalParticipants;
}
