import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { FinancialPositionStatement } from '../../models/financial-position-statement';
import { isNil } from 'lodash';
import { FinancialStatementService } from '../../services/financial-statement.service';
import { noop } from 'rxjs';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-financial-postion-statement',
  templateUrl: './financial-postion-statement.component.html',
  styleUrls: ['./financial-postion-statement.component.css'],
})
export class FinancialPostionStatementComponent extends AuditComponent implements OnInit {
  statement: FinancialPositionStatement = new FinancialPositionStatement();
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
      ? (this.statement = Object.assign(new FinancialPositionStatement(), this.data.statement))
      : noop();
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  onAssetsIndicatorChange() {
    this.statement.totalAssets =
      (!isNil(this.statement.financialAssets) ? this.statement.financialAssets : 0) +
      (!isNil(this.statement.receivablesAndRepayments) ? this.statement.receivablesAndRepayments : 0) +
      (!isNil(this.statement.cashAndCashEquivalents) ? this.statement.cashAndCashEquivalents : 0) +
      (!isNil(this.statement.capitalisationOfFormationExpenses)
        ? this.statement.capitalisationOfFormationExpenses
        : 0);
    this.calculateNetAssets();
  }

  onLiabilitiesindicatorChange() {
    this.statement.totalLiabilities =
      (!isNil(this.statement.accruedExpenses) ? this.statement.accruedExpenses : 0) +
      (!isNil(this.statement.payables) ? this.statement.payables : 0);
    this.calculateNetAssets();
  }

  calculateNetAssets() {
    this.statement.netAssets =
      (!isNil(this.statement.totalAssets) ? this.statement.totalAssets : 0) -
      (!isNil(this.statement.totalLiabilities) ? this.statement.totalLiabilities : 0);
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
    this.financialStatementService.saveFinancialPositionStatement(this.statement).subscribe((res) => {
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }

  cancel() {
    this.closeEvent.emit();
  }
}
