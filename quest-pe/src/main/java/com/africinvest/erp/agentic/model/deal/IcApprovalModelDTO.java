package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;
import java.util.Set;

@Getter
@Setter
public class IcApprovalModelDTO {

    private String instrumentType;
    private Double lcyValue;
    private Double fcyValue;
    private boolean coIcApproval;
    private String fund;
    private Set<SubIcApprovalModelDTO> subIcApprovals;
}