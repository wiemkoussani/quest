package com.africinvest.erp.dto.company;

import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyKeyDateDto {

  private Long id;

  private Date date;

  private CompanyDto company;

  private CompanyKeyDateParameterDto companyKeyParameter;

  public CompanyKeyDateDto() {
  }
}
