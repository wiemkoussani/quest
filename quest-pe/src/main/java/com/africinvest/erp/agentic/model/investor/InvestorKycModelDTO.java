package com.africinvest.erp.agentic.model.investor;

import com.africinvest.erp.agentic.model.deal.RevisionModelDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter

public class InvestorKycModelDTO {
    private String fatcaStatus;
    private String crsStatus;
    private String comment;
    private String kycRisk;
    private List<BeneficialOwnerModelDTO> beneficialOwners;
    private List<OptionModelDTO> kycRiskTypes;
    private List<RevisionModelDTO> kycRevisions;
}
