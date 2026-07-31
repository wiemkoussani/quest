package com.africinvest.erp.agentic.model.signature;

import com.africinvest.erp.domain.deal.Deal;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class DealSignatureAndApprovalModelDTO {
    private Boolean signature;
    private Boolean approval;
    private String dealName;
}
