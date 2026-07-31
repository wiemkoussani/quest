package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeFilterDto {

  private List<ParameterDto> type;

  private Date startDate;

  private List<ParameterDto> locations;

  private List<AIUserDto> participants;

  private Long dealId;

  private List<Long> deals;

  private List<Long> funds;

  private Long companyId;

  private Long fundId;

  public CommitteeFilterDto() {
    this.type = new ArrayList<ParameterDto>();
    this.locations = new ArrayList<>();
    this.participants = new ArrayList<>();
    this.deals = new ArrayList<>();
    this.funds = new ArrayList<>();
  }
}
