package com.africinvest.erp.dto.financial;

import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.enumerations.FinancialStatementTypeEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangesInNetAssetsStatementDto {

  private Long id;

  private Date issueDate;

  private FinancialStatementTypeEnum type;

  private FundNameDto fund;

  private Double netAssetsAttributableToHolders;

  private Double proceedsFromRedeemableSharesIssued;

  private Double redemptionOfRedeemableShares;

  private Double netIncreaseFromShareTransactions;

  private Double gainOrLossForPeriod;

  private Double adjustmentAfterCapitalizedFormationExpenses;

  private Double netIncreaseOrDecreaseInNetAssets;

  private Double netAssetsAttributableToPartners;

  public ChangesInNetAssetsStatementDto() {

  }
}
