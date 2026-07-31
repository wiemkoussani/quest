package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PeriodTaskValidatorsDto {

  private long id;

  private List<AIUserDto> userValidators;

  private List<CompanyNameDto> companyValidators;

  private PeriodDto scenarioPeriod;

  public PeriodTaskValidatorsDto() {
    this.userValidators = new ArrayList<>();
    this.companyValidators = new ArrayList<>();
  }
}
