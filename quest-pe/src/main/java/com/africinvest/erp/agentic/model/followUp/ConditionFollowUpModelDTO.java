package com.africinvest.erp.agentic.model.followUp;

import com.africinvest.erp.dto.committee.CommitteeFollowUpDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class ConditionFollowUpModelDTO {
// deal>  dealName, // actionsFollowUp , owner> name, comment // conditionFollowUp >condition , status value, owner full name, comment

    private String conditionName;

    private String status;

    private List<String> owners;

    private String comment;
}
