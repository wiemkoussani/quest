package com.africinvest.erp.dto.loan;

import com.africinvest.erp.dto.company.CompanyShortNameDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class LoanFilterDto {

  @Deprecated
  private List<CompanyShortNameDto> companies = new ArrayList<CompanyShortNameDto>();

  @Deprecated
  private List<AfricinvestEntityDto> funds = new ArrayList<>();

  private List<AfricinvestEntityDto> beneficiaries = new ArrayList<>();

  private List<AfricinvestEntityDto> lenders = new ArrayList<>();

  private LoanCategoryEnum loanCategory ;

}
