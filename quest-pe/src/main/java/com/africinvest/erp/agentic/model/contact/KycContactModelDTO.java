package com.africinvest.erp.agentic.model.contact;

import com.africinvest.erp.enumerations.FatcaStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KycContactModelDTO {

    private Boolean isPep;
    private String pepDescription;

    private Boolean haveReputationIssues;
    private String issuesDescription;

    private FatcaStatusEnum fatcaStatusType;
    private String fatcaDescription;

}
