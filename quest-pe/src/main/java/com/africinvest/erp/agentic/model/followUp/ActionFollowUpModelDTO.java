package com.africinvest.erp.agentic.model.followUp;

import com.africinvest.erp.enumerations.FollowUpStatusEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class ActionFollowUpModelDTO {

    private String action;

    private FollowUpStatusEnum status;

    private List<String> owners;

    private String comment;
}
