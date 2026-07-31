package com.africinvest.erp.agentic.model.followUp;

import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;
@Getter
@Setter
@ToString
public class CommitteeFollowUpModelDTO {

    private String discussion;
    private List<DocumentModelDTO> attachement;
    private String dealName;
    private String relatedTo;
    private List<ActionFollowUpModelDTO> actionsFollowUp;
    private List<ConditionFollowUpModelDTO> conditionsFollowUp;
    private String committeeDecision;
    private List<String> mainReason;
    private String detailedReason;

}
