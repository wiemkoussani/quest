import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { ComprehensiveIncomeStatement } from '../../models/comprehensive-income-statement';
import { isNil } from 'lodash';
import { FinancialStatementService } from '../../services/financial-statement.service';
import { noop } from 'rxjs';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-comprehensive-income-statement',
  templateUrl: './comprehensive-income-statement.component.html',
  styleUrls: ['./comprehensive-income-statement.component.css'],
})
export class ComprehensiveIncomeStatementComponent extends AuditComponent implements OnInit {
  statement: ComprehensiveIncomeStatement = new ComprehensiveIncomeStatement();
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
      ? (this.statement = Object.assign(new ComprehensiveIncomeStatement(), this.data.statement))
      : noop();
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  onIncomeIndicatorChange() {
    this.statement.totalNetIncome =
      (!isNil(this.statement.otherNetChangesOfFinancialAssets)
        ? this.statement.otherNetChangesOfFinancialAssets
        : 0) +
      (!isNil(this.statement.realizedGainLoss) ? this.statement.realizedGainLoss : 0) +
      (!isNil(this.statement.transactionCost) ? this.statement.transactionCost : 0) +
      (!isNil(this.statement.interestIncome) ? this.statement.interestIncome : 0) +
      (!isNil(this.statement.dividendIncome) ? this.statement.dividendIncome : 0) +
      (!isNil(this.statement.equalisationIncome) ? this.statement.equalisationIncome : 0) +
      (!isNil(this.statement.foreignExchangeDifference) ? this.statement.foreignExchangeDifference : 0);

    this.calculateNetMovement();
  }

  onExpenseIndicatorChange() {
    this.statement.totalOperatingExpenses =
      (!isNil(this.statement.investmentManagerFees) ? this.statement.investmentManagerFees : 0) +
      (!isNil(this.statement.administrationFees) ? this.statement.administrationFees : 0) +
      (!isNil(this.statement.bankCharges) ? this.statement.bankCharges : 0) +
      (!isNil(this.statement.custodianFees) ? this.statement.custodianFees : 0) +
      (!isNil(this.statement.directorsFees) ? this.statement.directorsFees : 0) +
      (!isNil(this.statement.investmentCommitteeFees) ? this.statement.investmentCommitteeFees : 0) +
      (!isNil(this.statement.professionalIndemnityFees) ? this.statement.professionalIndemnityFees : 0) +
      (!isNil(this.statement.legalAndProfessionalFees) ? this.statement.legalAndProfessionalFees : 0) +
      (!isNil(this.statement.complianceAndRegulatoryFees)
        ? this.statement.complianceAndRegulatoryFees
        : 0) +
      (!isNil(this.statement.otherExpenses) ? this.statement.otherExpenses : 0);
    this.calculateNetMovement();
  }

  calculateNetMovement() {
    this.statement.netMovementInNetAssets =
      (!isNil(this.statement.totalNetIncome) ? this.statement.totalNetIncome : 0) -
      (!isNil(this.statement.totalOperatingExpenses) ? this.statement.totalOperatingExpenses : 0) -
      (!isNil(this.statement.dividendDistribution) ? this.statement.dividendDistribution : 0);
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
    this.financialStatementService.saveComprehensiveIncomeStatement(this.statement).subscribe((res) => {
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }

  cancel() {
    this.closeEvent.emit();
  }
}
