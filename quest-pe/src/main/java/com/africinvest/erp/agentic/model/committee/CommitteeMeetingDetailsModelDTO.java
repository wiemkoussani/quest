package com.africinvest.erp.agentic.model.committee;

import com.africinvest.erp.agentic.model.followUp.CommitteeFollowUpModelDTO;
import com.africinvest.erp.agentic.model.user.CommitteeParticipantModelDTO;
import com.africinvest.erp.domain.committee.*;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.utils.annotations.RuleField;
import com.africinvest.utils.annotations.TypeIs;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.*;

@Getter
@Setter
@ToString
public class CommitteeMeetingDetailsModelDTO {

    // from committeeMemberType.value
    private String committeeType;

    private String date;

    private String agenda;

    // from committeeLocation.value
    private String committeeLocation;

    // primary deal linked to this committee
    private String dealName;
    private String dealStatus;

    // from fund.name, avoided redundancy with deal.fundShortName
    private String fundName;

    // virtual meeting link
    private String teamsLink;

    private List<CommitteeParticipantModelDTO> committeeParticipants;

    private List<CommitteeFollowUpModelDTO> followUps;

}
