package com.africinvest.erp.dto.company;

import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import java.util.Date;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyKeyDateParameterDto {

  private Long id;

  private String value;

  private boolean active = true;

  private Integer sortRank;

  private boolean yearDate;

  private Date date;

  private Set<AfricinvestEntityCategoryEnum> enabledCompanyCategories;

  public CompanyKeyDateParameterDto() {
  }
}
