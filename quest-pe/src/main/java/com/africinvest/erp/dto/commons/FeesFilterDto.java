package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FeesFilterDto {

  private List<AfricinvestEntityDto> funds;

  private List<AfricinvestEntityDto> companies;

  private List<AfricinvestEntityDto> advisors;

  private List<ParameterDto> classifications;

  private Long dealId;

  public FeesFilterDto() {
    this.funds = new ArrayList<>();
    this.classifications = new ArrayList<>();
    this.companies = new ArrayList<>();
    this.advisors = new ArrayList<>();

  }
}
