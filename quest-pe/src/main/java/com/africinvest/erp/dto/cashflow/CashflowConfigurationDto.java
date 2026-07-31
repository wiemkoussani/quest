package com.africinvest.erp.dto.cashflow;

import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents the configuration of cashflow fields and transaction types
 * for a given instrument type.
 * <p>
 */
@Getter
@Setter
public class CashflowConfigurationDto {

  /** List of all cashflow fields available for the instrument */
  private List<CashflowFieldsDto> cashflowFieldsConfiguration = new ArrayList<CashflowFieldsDto>();

  /** List of all investment cashflow types (transaction natures) */
  private List<InvestementCashflowTypeDto> investementCashflowTypeDtos;
  
}
