package com.africinvest.erp.agentic.model.user;

import com.africinvest.erp.dto.crm.ParameterModelDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CommitteeParticipantModelDTO {
    private String firstName;
    private String lastName;
    private String name;
    private ParameterModelDTO position;


}
