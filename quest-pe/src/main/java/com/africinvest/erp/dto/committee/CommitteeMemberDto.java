package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeMemberDto {

  private Long id;

  private ParameterDto committeeMemberShipParam;

  private List<CommitteeMembershipDto> committeMemberships = new ArrayList<CommitteeMembershipDto>();

  private CompanyNameDto company;

  public CommitteeMemberDto() {
  }
}
