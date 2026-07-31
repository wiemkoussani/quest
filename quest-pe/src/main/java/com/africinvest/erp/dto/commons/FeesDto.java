package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.enumerations.InvoiceStatusEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class FeesDto {

  private AfricinvestEntityDto advisor;

  private InvoiceStatusEnum amountToBeReInvoiced;

  private Double approvedBudgetInLcy;

  private ParameterDto classification;

  private CompanyNameDto company;

  private CurrencyDto currency;

  private Date date;

  private DealNameDto deal;

  private String description;

  private List<DocumentDto> documents = new ArrayList<>();

  private Double equivalentInEuro;

  private FundNameDto fund;

  private List<FeesHistoryDto> history = new ArrayList<>();

  private Long id;

  @Deprecated
  private AfricinvestEntityDto provider;

  private List<AfricinvestEntityDto> providers = new ArrayList<>();

  private List<PaymentDetailDto> paymentDetails = new ArrayList<>();

  private String scopeOfServices;

  private Double invoiced;

  private Double paid;

  private Double paidFcy;

  private Date contractSigningDate;

  private Double estimatedBudget;

  private ParameterDto subType;

  private Long permissionLevel = 0L;
}
