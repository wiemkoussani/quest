package com.africinvest.erp.dto.cashflow;

import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OperationTypeCashflowsDto {

  private ParameterDto operationType;

  private List<FundCashflow> fundCashflows = new ArrayList<FundCashflow>();

  public OperationTypeCashflowsDto(ParameterDto operationType) {
    this.operationType = operationType;
  }

  @Override
  public int hashCode() {
    return this.operationType.getId().intValue() ^ 3;
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof OperationTypeCashflowsDto operationTypeCashflowsDto) {
      if (operationTypeCashflowsDto.getOperationType().equals(this.operationType)) {
        isEqual = true;
      }
    }
    return isEqual;
  }
}
