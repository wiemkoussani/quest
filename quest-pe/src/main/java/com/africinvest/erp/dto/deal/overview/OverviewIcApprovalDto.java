package com.africinvest.erp.dto.deal.overview;

import com.africinvest.erp.dto.deal.IcApprovalDto;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OverviewIcApprovalDto {

  private Boolean icApproval;

  private Double quasiEqLcy;

  private Double quasiEqFcy;

  private Long icApprovalDate;

  private Double eqLcy;

  private Double eqFcy;

  private Double coInvEqLcy;

  private Double coInvQuasiEqLcy;

  private Double coInvEqFcy;

  private Double coInvQuasiEqFcy;

  private Set<IcApprovalDto> icApprovals = new HashSet<>();


}
