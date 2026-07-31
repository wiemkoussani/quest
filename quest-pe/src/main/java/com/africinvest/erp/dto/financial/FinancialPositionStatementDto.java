package com.africinvest.erp.dto.financial;

import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.enumerations.FinancialStatementTypeEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinancialPositionStatementDto {

  private Long id;

  private Date issueDate;

  private FinancialStatementTypeEnum type;

  private FundNameDto fund;

  private Double financialAssets;

  private Double receivablesAndRepayments;

  private Double cashAndCashEquivalents;

  private Double capitalisationOfFormationExpenses;

  private Double totalAssets;

  private Double accruedExpenses;

  private Double payables;

  private Double totalLiabilities;

  private Double netAssets;

  public FinancialPositionStatementDto() {

  }
}
