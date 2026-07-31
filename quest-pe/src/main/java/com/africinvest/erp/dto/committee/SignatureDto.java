package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignatureDto {

  private Long id;

  private AIUserDto permanentMember;

  private ParameterDto exCommiteeTitle;

  private Boolean voting;

  private String privateEquityTitle;

  private String comments;

  private String signature;

  private Boolean approved;

  private ParameterDto committeeType;

  private List<DealSignatureAndApprovalDto> dealSignatureAndApprovals;
}
