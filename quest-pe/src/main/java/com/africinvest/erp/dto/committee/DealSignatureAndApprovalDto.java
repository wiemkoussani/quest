package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.deal.DealSnapshotDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealSignatureAndApprovalDto {

  private Long id;

  private Boolean signature;

  private Boolean approval;

  private DealSnapshotDto deal;
}
