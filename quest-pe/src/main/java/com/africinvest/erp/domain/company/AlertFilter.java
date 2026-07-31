package com.africinvest.erp.domain.company;

import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class AlertFilter {

  private List<CompanyDto> companies;

  private List<ParameterDto> types;

  private List<AfricinvestEntityDto> funds;

  private List<AfricinvestEntityDto> relatedTo;

  private Date startDate;

  private Date endDate;

  private Long dealId;

  public AlertFilter() {
    this.companies = new ArrayList<>();
    this.types = new ArrayList<>();
    this.funds = new ArrayList<>();
    this.relatedTo = new ArrayList<>();
  }
}
