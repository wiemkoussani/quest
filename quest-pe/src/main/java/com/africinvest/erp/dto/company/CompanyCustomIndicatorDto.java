package com.africinvest.erp.dto.company;

import com.africinvest.erp.enumerations.CustomCompanyIndicatorSectionEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyCustomIndicatorDto {

  private Long id;

  private Date creationDate;

  private String label;

  private Double value;

  private CompanyNameDto company;

  private CustomCompanyIndicatorSectionEnum section;

  public CompanyCustomIndicatorDto() {
  }
}
