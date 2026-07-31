package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.workflow.StatusDto;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.enumerations.DealCardinalityEnum;
import com.africinvest.erp.enumerations.DealStatusEnum;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyStatusConfigDto {

  private Long id;

  private CompanyDynamicStatusEnum companyStatus;

  private DealCardinalityEnum dealCardinality;

  private List<StatusDto> stagedStatuses;

  private List<DealStatusEnum> statusTypes;

  private int priority;


  public CompanyStatusConfigDto() {
  }

  public CompanyStatusConfigDto(String companyStatus) {
    this.companyStatus = CompanyDynamicStatusEnum.valueOf(companyStatus);
  }
}
