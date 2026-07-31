package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeMeetingGridDto {

  private Long id;

  private ParameterDto committeeType;

  private Date date;

  private List<DealNameDto> deals;

  private AfricinvestEntityDto fund;

  private DealNameDto deal;

  private ParameterDto committeeLocation;

  private Long permissionLevel = 0l;

  public CommitteeMeetingGridDto() {

  }
}
