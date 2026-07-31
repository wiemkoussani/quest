package com.africinvest.erp.dto.company;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class CompanyClosingDateDto {
  private Date closingDate;

  private Boolean closingDateDisabled;
}
