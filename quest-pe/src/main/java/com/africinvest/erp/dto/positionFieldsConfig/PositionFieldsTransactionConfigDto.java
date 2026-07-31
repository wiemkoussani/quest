package com.africinvest.erp.dto.positionFieldsConfig;

import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO representing configuration of position fields for a specific transaction type.
 */
@Getter
@Setter
public class PositionFieldsTransactionConfigDto {

  private Long id;

  /** Transaction nature associated with this configuration. */
  private InvestementCashflowTypeDto transactionNature;

  /** Links between cashflow fields and position fields for this transaction. */
  private List<CashflowPositionFieldsLinkDto> cashflowPositionFieldsLinks;
}
