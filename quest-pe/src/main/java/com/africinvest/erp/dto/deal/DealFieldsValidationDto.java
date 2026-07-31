package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealFieldsValidationDto {

  private Long id;

  private CurrencyDto currency;

  private ParameterDto quality;

  private ParameterDto operationType;

  private String sourcingContext;

  private InvestmentEntityDto firstInvestmentEntity;

  private String soughtTransaction;

  private String useOfFunds;

  private OrderedParameterDto hotDeal;

  private Boolean icApproval;

  private Long icApprovalDate;

  private String descriptionApprovedTransaction;

  private Double eqLcy;

  private Double eqFcy;

  private Double quasiEqLcy;

  private Double quasiEqFcy;
}
