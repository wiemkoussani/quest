import { Component, OnInit } from '@angular/core';
import { Window, WindowService, WindowConfigService, INTRO_CONFIG_FUND } from 'window-lib';
import { isNil } from 'lodash';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { LoanValuation } from '../../models/loan-valuation';
import { LoanPortion } from '../../models/loan-portion';
import { LoansService } from '../../services/loans.service';
import CashflowDialogComponent from 'src/app/investment-cashflows/components/cashflow-dialog/cashflow-dialog.component';
import { CASHFLOWS_CONFIG } from 'src/app/investment-cashflows/cashflow-config';
import { Cashflow } from 'src/app/investment-cashflows/models/cashflow';
import { noop } from 'rxjs';
import { CashflowsService } from 'src/app/fund/services/cashflows.service';
import { CapitalCallAndDistribution } from '../../../capital-calls-distributions/models/capital-calls-distribution';
import { AddCapitalCallsDistComponent } from '../../../capital-calls-distributions/components/add-capital-calls-dist/add-capital-calls-dist.component';
import { LoanConfiguration } from '../../models/loan-configuration';
import { CapitalCallsAndDistributionsService } from '../../../capital-calls-distributions/services/capital-calls-and-distributions.service';

@Component({
  selector: 'app-valuation',
  templateUrl: './valuation.component.html',
  styleUrls: ['./valuation.component.css'],
  providers: [LoansService],
})
export class ValuationComponent extends Window implements OnInit {
  submitted: boolean;
  valuationDate: Date = new Date();
  isValidDate: boolean = false;
  amount: number;
  config: LoanConfiguration[] = [];

  constructor(
    private globalMessageService: GlobalMessageService,
    private loansService: LoansService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private cashflowsService: CashflowsService,
    private capitalCallsAndDistributionsService: CapitalCallsAndDistributionsService,
  ) {
    super();
  }

  ngOnInit() {
    console.log(this.data);
    this.getLoanConfiguration();
    this.setValuationDate();
  }

  setValuationDate() {
    this.isValidDate =
      this.valuationDate.getTime() >= this.data.portions[0].repaymentDate.getTime() &&
      this.valuationDate.getTime() <= this.data.portions[this.data.portions.length - 1].repaymentDate.getTime();
  }
  valuate() {
    this.submitted = true;
    if (isNil(this.valuationDate) || !this.isValidDate) {
      if (!this.isValidDate)
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Please select a valid Date',
          'Error',
        );
      return;
    }
    const dto = this.generateValuationDto();
    this.loansService.valuateLoan(dto).subscribe((res) => {
      this.amount = res;
    });
  }

  cancel() {
    this.closeEvent.emit();
  }

  onValuationDateChange() {
    this.amount = null;
    if (!isNil(this.valuationDate)) {
      this.isValidDate =
        this.valuationDate.getTime() >= this.data.portions[0].repaymentDate.getTime() &&
        this.valuationDate.getTime() <= this.data.portions[this.data.portions.length - 1].repaymentDate.getTime();
      if (!this.isValidDate)
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Please select a valid Date',
          'Error',
        );
    }
  }

  generateValuationDto(): LoanValuation {
    let dto: LoanValuation = new LoanValuation();
    dto.valuationDate = this.valuationDate;
    let portions: LoanPortion[] = [...this.data.portions];
    if (portions.some((portion) => portion.repaymentDate.getTime() == this.valuationDate.getTime())) {
      dto.previousPortion = portions.filter(
        (portion) => portion.repaymentDate.getTime() == this.valuationDate.getTime(),
      )[0];
    } else {
      portions.map((portion, index) => {
        if (portion.repaymentDate.getTime() < this.valuationDate.getTime()) {
          dto.previousPortion = portion;
          dto.nextPortion = portions[index + 1];
        }
      });
    }
    return dto;
  }

  getLoanConfiguration() {
    this.loansService.getLoanConfiguration().subscribe((configuration) => {
      this.config = configuration;
    });
  }

  getPortfolioLoanConfig(): LoanConfiguration {
    return this.config.filter((conf) => conf.loanCategory == 'PORTFOLIO').pop();
  }

  generateInvestmentCashflow() {
    this.submitted = true;
    if (!this.isValidValuation()) return;
    let data: any = { cashflow: this.createRelatedCashflow(), loanValuationRelated: true };
    this.windowService
      .openWindowDeprecated(
        CashflowDialogComponent,
        data,
        this.windowConfigService.createConfig(CASHFLOWS_CONFIG, 'Generate Investment Cashflow'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          console.log(res);
          this.saveCashflow(res);
        });
      });
  }

  isValidValuation(): boolean {
    if (isNil(this.valuationDate) || !this.isValidDate || isNil(this.amount)) {
      !this.isValidDate
        ? this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Please select a valid Date',
          )
        : isNil(this.amount)
        ? this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Valuation is required',
          )
        : noop();
      return false;
    }
    return true;
  }

  createRelatedCashflow(): Cashflow {
    let cashflow: Cashflow = new Cashflow();
    cashflow.amountInFcy = this.amount;
    cashflow.date = this.valuationDate;
    cashflow.fund = this.data.loan.lender;
    delete this.data.loan['type'];
    cashflow.company = this.data.loan.beneficiary;
    cashflow.loan = this.data.loan;
    cashflow.transactionNature = this.getPortfolioLoanConfig().investementCashflowType;
    return cashflow;
  }

  generateInvestorCashflow() {
    this.submitted = true;
    if (!this.isValidValuation()) return;
    let data: any = { capitalCall: this.createRelatedCapitalCallsAndDistribution() };
    let windowConf = { ...CASHFLOWS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUND.manageCapitalCalls;
    this.windowService
      .openWindowDeprecated(
        AddCapitalCallsDistComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Generate Capital Calls'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          if (!isNil(res)) this.saveCapitalCall(res);
          this.cancel();
        });
      });
  }

  createRelatedCapitalCallsAndDistribution(): CapitalCallAndDistribution {
    let capitalCall = new CapitalCallAndDistribution();
    capitalCall.investor = this.data.loan.lender;
    capitalCall.fund = this.data.loan.beneficiary;
    capitalCall.currency = this.data.loan.currency;
    capitalCall.amountSecondary = this.amount;
    capitalCall.date = this.data.loan.signatureDate;
    capitalCall.loan = this.data.loan;
    return capitalCall;
  }

  saveCapitalCall(distribution: any) {
    this.capitalCallsAndDistributionsService.saveCapitalCall(distribution).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Distribution saved',
        'Success',
      );
    });
  }

  saveCashflow(cashflow) {
    this.cashflowsService.saveCashflow(cashflow).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Cashflow saved',
        'Success',
      );
    });
  }

  canGenerateInvestmentCashflow(): boolean {
    return (
      !isNil(this.data.loan) &&
      !isNil(this.data.loan.id) &&
      !isNil(this.data.loan.category) &&
      this.data.loan.category == 'PORTFOLIO'
    );
  }

  canGenerateInvestorCashflow(): boolean {
    return (
      !isNil(this.data.loan) &&
      !isNil(this.data.loan.id) &&
      !isNil(this.data.loan.category) &&
      this.data.loan.category == 'INVESTORS'
    );
  }
}
