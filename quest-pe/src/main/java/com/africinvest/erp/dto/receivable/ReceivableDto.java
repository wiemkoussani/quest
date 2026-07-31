package com.africinvest.erp.dto.receivable;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.AfricInvestEntityCommonDetailsDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.CapitalCallAndDistDto;
import com.africinvest.erp.dto.fund.FundCashflowDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReceivableDto {

  private Double amount;

  private CurrencyDto currency;

  @Deprecated
  private CompanyNameDto company;

  private AfricInvestEntityCommonDetailsDto beneficiary;

  private String description;

  @Deprecated
  private FundNameDto fund;

  private AfricInvestEntityCommonDetailsDto payer;

  private Long id;

  private Long invoiceDate;

  private Boolean paid;

  private Long paymentDate;

  private ParameterDto type;

  private Boolean validated;

  private boolean payable;

  private FundCashflowDto cashflow;

  private CapitalCallAndDistDto distribution;

  private boolean withReminder;

  private Integer reminderBefore;

  private boolean reminderDateChanged;

  private long permissionLevel = 0L;

  private long cashflowPermissionLevel = 0L;

  private long editCashflowPermissionLevel = 0L;

  private long capitalCallAndDistPermissionLevel = 0L;

  private Double amountFundCcy;


}
