package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeMeetingDto {

  private Long id;

  private ParameterDto committeeType;

  private LocationDto location;

  private Date date;

  private List<AIUserDto> participants;

  private List<DocumentDto> documents;

  private DealNameDto deal;

  private List<DealNameDto> deals;

  private AfricinvestEntityDto fund;

  private AfricinvestEntityDto company;

  private ParameterDto committeeLocation;

  private String teamsLink;

  private Long permissionLevel = 0L;

  public CommitteeMeetingDto() {

  }
}
