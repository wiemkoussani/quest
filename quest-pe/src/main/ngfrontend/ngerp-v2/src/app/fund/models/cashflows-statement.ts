import { FinancialStatement } from './financial-statement';
import { FinancialStatementTypeEnum } from './financial-statement-type.enum';

export class CashflowsStatement extends FinancialStatement {
  bankInterest: number;
  otherInterest: number;
  dividendsReceived: number;
  dividendsPaid: number;
  paymentsToServiceProviders: number;
  purchaseOfInvestments: number;
  proceedsFromSaleOfInvestments: number;
  netCashInOperatingActivities: number;
  amountReceivedOnCreationOfRedeemableShares: number;
  paymentsOnRedemptionOfRedeemableShares: number;
  netCashFromFinancingActivities: number;
  movementsInCashAndCashEquivalents: number;
  cashAndCashEqAtBoP: number;
  cashAndCashEqAtEoP: number;

  constructor() {
    super();
    this.type = FinancialStatementTypeEnum.CASHFLOWS;
  }
}
