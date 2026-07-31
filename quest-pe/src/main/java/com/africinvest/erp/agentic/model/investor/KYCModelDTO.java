package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter

public class KYCModelDTO {
    private String fatcaStatus;
    private String crsStatus;
    private String comment;
    private String kycRisk;
    private List<BeneficialOwnerModelDTO> beneficialOwners;
}
