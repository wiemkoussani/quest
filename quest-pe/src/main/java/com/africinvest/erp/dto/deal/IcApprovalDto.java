package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IcApprovalDto {

  private Long id;

  private ParameterDto instrumentType;

  private Double lcyValue;

  private Double fcyValue;

  private boolean coIcApproval;

  private Set<SubIcApprovalDto> subIcApprovals = new HashSet<SubIcApprovalDto>();

  private ICApprovalInstrumentTypeDto icApprovalInstrumentType;

  private FundNameDto fund;

  public IcApprovalDto() {
  }
}
