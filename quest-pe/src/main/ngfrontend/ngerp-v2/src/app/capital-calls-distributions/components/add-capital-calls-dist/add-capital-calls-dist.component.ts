import { Component, OnInit, Input, Output, EventEmitter, Renderer2, ElementRef } from '@angular/core';
import { CapitalCallAndDistribution } from '../../models/capital-calls-distribution';
import { CapitalCallsAndDistributionsService } from '../../services/capital-calls-and-distributions.service';
import { SearchService } from '../../../utils/services/search.service';
import { isNil } from 'lodash';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { CapitalCallAndDistParameters } from '../../models/capital-call-and-dist-parameters';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { AuditComponent, SearchableEntityEnum } from 'utils-lib';
import { LoansService } from 'src/app/loans/services/loans.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SelectItemGroup } from 'primeng/api';
import { FundShareholderService } from '../../../fund-shareholder/services/fund-shareholder.service';
import { firstValueFrom } from 'rxjs';
import { FundLiberationService } from '../../../fund-liberation/services/fund-liberation.service';
import { boolean } from 'mathjs';

@Component({
  selector: 'app-add-capital-calls-dist',
  templateUrl: './add-capital-calls-dist.component.html',
  styleUrls: ['./add-capital-calls-dist.component.css'],
  providers: [LoansService],
})
export class AddCapitalCallsDistComponent extends AuditComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  capitalCall: CapitalCallAndDistribution;
  capitalCallAndDistParameters: CapitalCallAndDistParameters;

  emptyAmount: any;
  submitted: boolean = false;
  subFundList: any[];
  subscriptionList: any[];

  constructor(
    public searchService: SearchService,
    private capitalCallsAndDistributionsService: CapitalCallsAndDistributionsService,
    sharedAuditService: SharedAuditService,
    private globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
    public fundShareholderService: FundShareholderService,
    public fundLiberationService: FundLiberationService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedAuditService);
    this.capitalCall = new CapitalCallAndDistribution();
    this.capitalCallAndDistParameters = new CapitalCallAndDistParameters();
  }

  ngOnInit() {
    this.initializeCapitalCall();
    this.getParameters();
  }
  async getSubFundList() {
    try {
      this.subFundList = await firstValueFrom(
        this.fundLiberationService.getSubFundsListByFundId(this.capitalCall.fund.id),
      );
      this.subFundList = this.subFundList.map((subFund) => ({
        ...subFund,
        releaseYear: String(subFund.releaseYear),
      }));
      console.log(this.subFundList);
    } catch (error) {
      console.error('error when loading SubFundList', error);
    }
  }
  async getSubscriptionList() {
    try {
      this.subscriptionList = await firstValueFrom(
        this.fundShareholderService.getShareholdersbyFundIdAndInvestorId(
          this.capitalCall.fund.id,
          this.capitalCall.investor.id,
        ),
      );
      this.subscriptionList = this.subscriptionList.map((s) => ({
        ...s,
        subscriptionDisplay: `${this.formatDate(s.closingDate)} (${s.commitment})`,
      }));
      console.log(this.subscriptionList);
    } catch (error) {
      console.error('error when loading SubscriptionList', error);
    }
  }
  formatDate(date: Date | number | string): string {
    if (!date) {
      return '';
    }

    const d = new Date(date);

    const day = String(d.getDate()).padStart(2, '0');
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const year = d.getFullYear();

    return `${day}/${month}/${year}`;
  }

  initializeCapitalCall() {
    console.log(this.data);
    if (!isNil(this.data.readOnly)) {
      this.capitalCall = this.data.capitalCall;
    } else if (!isNil(this.data.capitalCall)) {
      this.capitalCall = this.data.capitalCall;
    }
    if (this.capitalCall?.fundShareholding?.closingDate && this.capitalCall?.fundShareholding?.commitment) {
      this.capitalCall.fundShareholding = {
        ...this.capitalCall.fundShareholding,
        subscriptionDisplay: `${this.formatDate(this.capitalCall.fundShareholding.closingDate)} (${
          this.capitalCall.fundShareholding.commitment
        })`,
      };
    }

    if (!isNil(this.data.fund)) {
      this.capitalCall.fund = this.data.fund;
      this.getSubFundList();

      if (this.capitalCall?.investor?.name) {
        this.getSubscriptionList();
      }
    }

    if (!isNil(this.data.portion)) {
      this.capitalCall.loan = this.data.portion.loan;
      this.capitalCall.selectedLoanPortion = this.data.portion;
    }
    if (isNil(this.capitalCall.amount)) {
      this.convertAmountToFundCcyAmount();
    }
  }

  getParameters() {
    this.capitalCallsAndDistributionsService.getParameters().subscribe((res) => {
      this.capitalCallAndDistParameters.investors = res['investors'];
      this.capitalCallAndDistParameters.cashflowTypes = res['typeCashflow'];
      this.capitalCallAndDistParameters.currencies = [...res['currencies']];
    });
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
    this.convertAmountToFundCcyAmount();
  }
  onDeleteEvent(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  onClear(field: string) {
    switch (field) {
      case 'Investor': {
        this.capitalCall.investor = null;
        break;
      }
      case 'CashflowType': {
        this.capitalCall.typeCashflow = null;
        break;
      }
    }
  }
  validSubFund(subFund): boolean {
    if (this.capitalCall.typeCashflow?.type != 'DISTRIBUTION') return true;
    if (isNil(subFund)) return false;
    return subFund.active;
  }
  validSubcription(Subcription): boolean {
    if (this.capitalCall.typeCashflow?.type != 'CAPITAL_CALL') return true;
    return !isNil(Subcription);
  }
  dateAfterRepaymentStartDate(date: Date): boolean {
    if (this.capitalCall.subFund?.repaymentStartDate)
      return date.getTime() >= this.capitalCall.subFund?.repaymentStartDate.getTime();
    return true;
  }
  dateAfterPreLiquidationOpeningDate(date: Date): boolean {
    if (this.capitalCall.subFund?.fund?.preLiquidationOpeningDate)
      return date.getTime() >= this.capitalCall.subFund?.fund?.preLiquidationOpeningDate.getTime();
    return true;
  }

  validSave(invalidForm): boolean {
    let isValid: boolean;
    isValid =
      !isNil(this.capitalCall.investor) &&
      !isNil(this.capitalCall.typeCashflow) &&
      !isNil(this.capitalCall.amount) &&
      !isNil(this.capitalCall.date) &&
      this.dateAfterRepaymentStartDate(this.capitalCall.date) &&
      this.dateAfterPreLiquidationOpeningDate(this.capitalCall.date) &&
      (!this.featureToggleService.isVisible('CASHFLOW.CASHFLOW_DIALOG.SUBFUND') ||
        this.validSubFund(this.capitalCall.subFund)) &&
      (!this.featureToggleService.isVisible('CASHFLOW.CASHFLOW_DIALOG.SUBSCRIPTION') ||
        this.validSubcription(this.capitalCall.fundShareholding));

    if (isValid) {
      if (invalidForm) {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Some fields may contain code injection',
          'Code Injection',
        );
        isValid = false;
      }
    }
    return isValid;
  }

  saveCapitalCall(invalidForm: boolean) {
    this.submitted = true;
    if (!this.validSave(invalidForm)) {
      return;
    }
    this.dataChangeEvent.emit(this.capitalCall);
    this.closeEvent.emit();
  }

  cancel() {
    this.closeEvent.emit();
  }
  convertAmount(event) {
    if (event) {
      this.convertAmountToFundCcyAmount();
    }
  }

  convertAmountToFundCcyAmount() {
    if (
      !isNil(this.capitalCall.amountSecondary) &&
      !isNil(this.capitalCall.date) &&
      this.featureToggleService.isApplicable('GRANTS_ACTIVE.YES')
    ) {
      if (!isNil(this.capitalCall.loan) && !isNil(this.capitalCall.loan['type'])) {
        let loanTypeChanger = this.capitalCall.loan['type'].value;
        this.capitalCall.loan['type'] = loanTypeChanger;
      }
      this.capitalCallsAndDistributionsService.convertAmountToFundCcyAmount(this.capitalCall).subscribe((res) => {
        this.capitalCall.amount = res.amount;
      });
    }
  }
  clearSubFunOrFunshareHolding() {
    if (this.capitalCall.typeCashflow.type == 'DISTRIBUTION') {
      this.capitalCall.fundShareholding = null;
    } else if (this.capitalCall.typeCashflow.type == 'CAPITAL_CALL') {
      this.capitalCall.subFund = null;
    } else {
      this.capitalCall.fundShareholding = null;
      this.capitalCall.subFund = null;
    }
  }
}
