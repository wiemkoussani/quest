package com.africinvest.erp.dto.receivable;

import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.africinvest.erp.enumerations.LoanCategoryEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReceivableFilterDto {

  private List<LocationDto> locations;

  private List<Long> lenders;

  private List<ParameterDto> types;

  private List<Long> beneficiaries;

  private Date invoiceDate;

  private Date paymentDate;

  private Long dealId;

  private LoanCategoryEnum loanCategory;

  public ReceivableFilterDto() {
    locations = new ArrayList<LocationDto>();
    lenders = new ArrayList<Long>();
    types = new ArrayList<ParameterDto>();
  }
}
