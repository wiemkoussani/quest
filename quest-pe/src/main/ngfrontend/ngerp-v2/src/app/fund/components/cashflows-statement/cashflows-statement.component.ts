import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { CashflowsStatement } from '../../models/cashflows-statement';
import { isNil } from 'lodash';
import { FinancialStatementService } from '../../services/financial-statement.service';
import { noop } from 'rxjs';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-cashflows-statement',
  templateUrl: './cashflows-statement.component.html',
  styleUrls: ['./cashflows-statement.component.css'],
})
export class CashflowsStatementComponent extends AuditComponent implements OnInit {
  statement: CashflowsStatement = new CashflowsStatement();
  submitted: boolean;

  constructor(
    private financialStatementService: FinancialStatementService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    !isNil(this.data.statement)
      ? (this.statement = Object.assign(new CashflowsStatement(), this.data.statement))
      : noop();
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  onOperatingActivitiesIndicatorChange() {
    this.statement.netCashInOperatingActivities =
      (!isNil(this.statement.bankInterest) ? this.statement.bankInterest : 0) +
      (!isNil(this.statement.otherInterest) ? this.statement.otherInterest : 0) +
      (!isNil(this.statement.dividendsReceived) ? this.statement.dividendsReceived : 0) +
      (!isNil(this.statement.dividendsPaid) ? this.statement.dividendsPaid : 0) +
      (!isNil(this.statement.paymentsToServiceProviders) ? this.statement.paymentsToServiceProviders : 0) +
      (!isNil(this.statement.purchaseOfInvestments) ? this.statement.purchaseOfInvestments : 0) +
      (!isNil(this.statement.proceedsFromSaleOfInvestments)
        ? this.statement.proceedsFromSaleOfInvestments
        : 0);
    this.calculateMovInCashAndCashEq();
  }

  calculateMovInCashAndCashEq() {
    this.statement.movementsInCashAndCashEquivalents =
      (!isNil(this.statement.netCashFromFinancingActivities)
        ? this.statement.netCashFromFinancingActivities
        : 0) +
      (!isNil(this.statement.netCashInOperatingActivities)
        ? this.statement.netCashInOperatingActivities
        : 0);
    this.calculateCashAndCashEquivAtEoP();
  }

  calculateCashAndCashEquivAtEoP() {
    this.statement.cashAndCashEqAtEoP =
      (!isNil(this.statement.movementsInCashAndCashEquivalents)
        ? this.statement.movementsInCashAndCashEquivalents
        : 0) + (!isNil(this.statement.cashAndCashEqAtBoP) ? this.statement.cashAndCashEqAtBoP : 0);
  }

  calculateNetCashGeneratedFromFinancingActivities() {
    this.statement.netCashFromFinancingActivities =
      (!isNil(this.statement.amountReceivedOnCreationOfRedeemableShares)
        ? this.statement.amountReceivedOnCreationOfRedeemableShares
        : 0) +
      (!isNil(this.statement.paymentsOnRedemptionOfRedeemableShares)
        ? this.statement.paymentsOnRedemptionOfRedeemableShares
        : 0);
    this.calculateMovInCashAndCashEq();
  }

  validSave(): boolean {
    return !isNil(this.statement.issueDate);
  }

  save() {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    this.statement.fund = this.data.fund;
    this.financialStatementService.saveCashflowsStatement(this.statement).subscribe((res) => {
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }

  cancel() {
    this.closeEvent.emit();
  }
}
