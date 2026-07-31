package com.africinvest.erp.dto.company;

import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyStatusDefinitionDto {

  private Long id;

  private Date creationDate;

  private List<CompanyStatusConfigDto> companyStatusConfigList;
  private CompanyDynamicStatusEnum defaultStatus;


  public Long getId() {
    return id;
  }
}
