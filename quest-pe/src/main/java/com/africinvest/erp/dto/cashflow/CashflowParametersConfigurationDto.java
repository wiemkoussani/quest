package com.africinvest.erp.dto.cashflow;

import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents the configuration of a cashflow field for a specific
 * investment cashflow type (transaction nature).
 * <p>
 * Links a CashflowFieldsDto to an InvestementCashflowTypeDto and
 * indicates whether it should be displayed or mandatory.
 */
@Getter
@Setter
public class CashflowParametersConfigurationDto {

  private Long id;

  private boolean mandatory;

  private boolean displayed;

  private InvestementCashflowTypeDto transactionNature;

  private CashflowFieldsDto associatedField;

}
