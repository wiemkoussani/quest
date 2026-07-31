package com.africinvest.erp.agentic.model.deal;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class OverviewIcApprovalModelDTO {

    private Boolean icApproval;
    private Long icApprovalDate;
    private Double eqLcy;
    private Double eqFcy;
    private Double quasiEqLcy;
    private Double quasiEqFcy;
    private Double coInvEqLcy;
    private Double coInvQuasiEqLcy;
    private Double coInvEqFcy;
    private Double coInvQuasiEqFcy;
    private List<IcApprovalModelDTO> icApprovals;
}