import { FinancialStatement } from './financial-statement';
import { FinancialStatementTypeEnum } from './financial-statement-type.enum';

export class ChangesInNetAssetsStatement extends FinancialStatement {
  netAssetsAttributableToHolders: number;
  proceedsFromRedeemableSharesIssued: number;
  redemptionOfRedeemableShares: number;
  netIncreaseFromShareTransactions: number;
  gainOrLossForPeriod: number;
  adjustmentAfterCapitalizedFormationExpenses: number;
  netIncreaseOrDecreaseInNetAssets: number;
  netAssetsAttributableToPartners: number;

  constructor() {
    super();
    this.type = FinancialStatementTypeEnum.CHANGES_IN_NET_ASSETS;
  }
}
