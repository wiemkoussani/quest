package com.africinvest.erp.agentic.model.followUp;

import com.africinvest.erp.agentic.model.commun.AfricinvestEntityModelDTO;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.parameter.SynonymParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class FollowUpModelDTO {

    private String name;

    private String description;

    private String dueDate;

    private String status;

    private boolean generateTask = false;
}
