import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { ChangesInNetAssetsStatement } from '../../models/changes-in-net-assets-statement';
import { isNil } from 'lodash';
import { FinancialStatementService } from '../../services/financial-statement.service';
import { noop } from 'rxjs';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-changes-in-net-assets-statement',
  templateUrl: './changes-in-net-assets-statement.component.html',
  styleUrls: ['./changes-in-net-assets-statement.component.css'],
})
export class ChangesInNetAssetsStatementComponent extends AuditComponent implements OnInit {
  statement: ChangesInNetAssetsStatement = new ChangesInNetAssetsStatement();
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
      ? (this.statement = Object.assign(new ChangesInNetAssetsStatement(), this.data.statement))
      : noop();
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  onSharesTransactionsAssetsIndicatorChange() {
    this.statement.netIncreaseFromShareTransactions =
      (!isNil(this.statement.netAssetsAttributableToHolders)
        ? this.statement.netAssetsAttributableToHolders
        : 0) +
      (!isNil(this.statement.proceedsFromRedeemableSharesIssued)
        ? this.statement.proceedsFromRedeemableSharesIssued
        : 0) +
      (!isNil(this.statement.redemptionOfRedeemableShares)
        ? this.statement.redemptionOfRedeemableShares
        : 0);
    this.calculateNetAssetsAttributableToPartners();
  }

  onRedeemableSharesAssetsIndicatorChange() {
    this.statement.netIncreaseOrDecreaseInNetAssets =
      (!isNil(this.statement.gainOrLossForPeriod) ? this.statement.gainOrLossForPeriod : 0) +
      (!isNil(this.statement.adjustmentAfterCapitalizedFormationExpenses)
        ? this.statement.adjustmentAfterCapitalizedFormationExpenses
        : 0);
    this.calculateNetAssetsAttributableToPartners();
  }

  calculateNetAssetsAttributableToPartners() {
    this.statement.netAssetsAttributableToPartners =
      (!isNil(this.statement.netIncreaseFromShareTransactions)
        ? this.statement.netIncreaseFromShareTransactions
        : 0) +
      (!isNil(this.statement.netIncreaseOrDecreaseInNetAssets)
        ? this.statement.netIncreaseOrDecreaseInNetAssets
        : 0);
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
    this.financialStatementService.saveChangesInNetAssetsStatement(this.statement).subscribe((res) => {
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }

  cancel() {
    this.closeEvent.emit();
  }
}
