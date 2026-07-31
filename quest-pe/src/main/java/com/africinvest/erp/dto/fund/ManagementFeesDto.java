package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.investor.InvestorDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class ManagementFeesDto {

  private Long id;

  private InvestorDto investor;

  private float commitmentPercentage;

  private double totalCommitment;

  private List<ManagementFeesStatsByYearDto> statsByYear;

  public ManagementFeesDto() {
    this.statsByYear = new ArrayList<>();
  }

}
