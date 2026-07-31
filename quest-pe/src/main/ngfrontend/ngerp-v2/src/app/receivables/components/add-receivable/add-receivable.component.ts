import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2, ViewChild } from '@angular/core';
import { Receivable } from '../../models/receivable';
import { ReceivablesService } from '../../services/receivables.service';
import { isNil } from 'lodash';
import { SearchService } from '../../../utils/services/search.service';
import { SelectItem } from 'primeng/api';
import { ReceivableState } from '../../models/receivable-state';
import { ReceivableParameters } from '../../models/receivable-parameters';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { Cashflow } from 'src/app/investment-cashflows/models/cashflow';
import CashflowDialogComponent from 'src/app/investment-cashflows/components/cashflow-dialog/cashflow-dialog.component';
import { CASHFLOWS_CONFIG } from 'src/app/investment-cashflows/cashflow-config';
import { ConfirmationDialogService, INTRO_CONFIG_FUND, Window, WindowConfigService, WindowService } from 'window-lib';
import { noop } from 'rxjs';
import { TranslateService } from '@ngx-translate/core';
import { AuditComponent, SearchDirective } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { GlobalMessageService } from '../../../utils/services/global-message.service';
import { EntityEnum, NotificationStatusEnum, NotificationTypeEnum } from 'models-lib';
import { InvestmentCashflowsService } from '../../../investment-cashflows/services/investment-cashflows.service';
import { LoanCategoryEnum } from 'src/app/loans/models/LoanCategoryEnum';
import { CapitalCallAndDistribution } from 'src/app/capital-calls-distributions/models/capital-calls-distribution';
import { AddCapitalCallsDistComponent } from 'src/app/capital-calls-distributions/components/add-capital-calls-dist/add-capital-calls-dist.component';
import { LoanConfiguration } from 'src/app/loans/models/loan-configuration';
import { LoansService } from 'src/app/loans/services/loans.service';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { ADD_ACTIVITY_CONFIG } from '../../../crm-activity/crm-activity.config';

@Component({
  selector: 'app-add-receivable',
  templateUrl: './add-receivable.component.html',
  styleUrls: ['./add-receivable.component.css'],
  providers: [InvestmentCashflowsService, LoansService],
})
export class AddReceivableComponent extends Window implements OnInit {
  @Output() closeEvent: EventEmitter<any> = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @ViewChild('searchDirective') searchDirective: SearchDirective;

  receivableState: ReceivableState;
  receivableParameters: ReceivableParameters;
  receivableTypes: SelectItem[];
  receivable: Receivable;
  labels: any;
  buttons: any;
  config: LoanConfiguration[] = [];
  dealFunds: any[] = [];

  constructor(
    private translateService: TranslateService,
    private receivablesService: ReceivablesService,
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private investmentCashflowsService: InvestmentCashflowsService,
    private loansService: LoansService,
    private permissionService: PermissionService,
  ) {
    super();
    this.receivableState = new ReceivableState();
    this.receivableParameters = new ReceivableParameters();
    this.receivable = new Receivable();
    this.translateService.get('RECEIVABLE.RECEIVABLES').subscribe((res) => {
      this.labels = res;
    });
    this.translateService.get('BUTTON').subscribe((res) => {
      this.buttons = res;
    });
    this.receivableTypes = [
      { label: this.labels.RECEIVABLE, value: false },
      { label: this.labels.PAYABLE, value: true },
    ];
  }

  ngOnInit() {
    console.log(this.data);
    this.initializeReceivable();
    this.getParameters();
    this.getLoanConfiguration();
    this.initDealFunds();
  }

  initDealFunds() {
    if (this.data.fund != null) {
      this.dealFunds.push(this.data.fund);
      if (this.data.cofunds != null) {
        this.dealFunds.push(...this.data.cofunds);
      }
    }
  }

  selectDefaultTypeForPayapbleAndReceivable() {
    if (!isNil(this.data.receivable)) return;

    const typesObj = this.receivable.payable
      ? this.receivableParameters.payableTypesObj
      : this.receivableParameters.receivableTypesObj;

    typesObj.forEach((type: any) => {
      if (type.type.defaultValue) {
        this.receivable.type = type.type;
      }
    });
    this.receivableParameters.currencies.forEach((currency: any) => {
      if (currency.defaultCurrency) {
        this.receivable.currency = currency;
      }
    });
  }

  initializeReceivable() {
    this.receivableState.isGlobal = this.data.isGlobal;
    if (!isNil(this.data.portion) || !isNil(this.data.receivable)) {
      this.receivable = isNil(this.data.portion) ? { ...this.data.receivable } : { ...this.data.portion.receivableDto };
      this.checkCombination();
    }
    if (isNil(this.data.receivable)) {
      !isNil(this.data.fund) ? (this.receivable.beneficiary = this.data.fund) : noop();
      !isNil(this.data.company) ? (this.receivable.payer = this.convertCompanyType(this.data.company)) : noop();
    }
    this.receivable.selectedPortion = !isNil(this.data.portion) ? this.data.portion : null;
    this.receivable.currency = !isNil(this.data.portion)
      ? this.data.portion.loan.currency
      : !isNil(this.data.receivable) && !isNil(this.data.receivable.currency)
      ? this.data.receivable.currency
      : null;
    this.convertAmountToFundCcyAmount();
  }
  convertCompanyType(companyToConvert) {
    let company = companyToConvert;
    company.type = 'COMPANY';
    return company;
  }
  getParameters() {
    this.receivablesService.getReceivableParameters(this.data.fund?.id).subscribe((res) => {
      console.log(res);
      this.receivableParameters.receivableTypesObj = [...res['receivableTypes']];
      this.receivableParameters.payableTypesObj = [...res['payableTypes']];
      this.receivableParameters.funds = [...res['funds']];
      this.receivableParameters.currencies = [...res['currencies']];
      this.receivableParameters.fundShareholdersAndCompanies = [...res['investorsShareholdersAndCompanies']];
      this.receivableParameters.receivableTypesObj.map((Obj) =>
        this.receivableParameters.receivableTypes.push(Obj.type),
      );
      this.receivableParameters.payableTypesObj.map((Obj) => this.receivableParameters.payableTypes.push(Obj.type));
      this.selectDefaultTypeForPayapbleAndReceivable();
    });
  }

  validGeneration(invalidForm: boolean) {
    return this.validSave(invalidForm) && !isNil(this.receivable.invoiceDate);
  }
  validSave(invalidForm: boolean): boolean {
    let isValid =
      !isNil(this.receivable['type']) &&
      !isNil(this.receivable.payer) &&
      this.receivableState.isValidCombination &&
      this.receivableState.isValidDealStatus &&
      this.receivableState.isValidFundInvestorCombination &&
      !isNil(this.receivable.paymentDate);
    if (this.receivableState.isGlobal) isValid = isValid && !isNil(this.receivable.beneficiary);
    if (isValid && invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Description may contain code injection',
        'Code Injection',
      );
      isValid = false;
    }
    return isValid;
  }

  saveReceivable(invalidForm?: boolean) {
    this.receivableState.submitted = true;
    if (!this.validSave(invalidForm)) {
      return;
    }
    if (!isNil(this.receivable.id)) {
      var oldReceivable = isNil(this.data.portion)
        ? { ...this.data.receivable }
        : { ...this.data.portion.receivableDto };
      this.receivable.reminderDateChanged =
        this.receivable.paymentDate != oldReceivable.paymentDate ||
        this.receivable.withReminder != oldReceivable.withReminder ||
        this.receivable.reminderBefore != oldReceivable.reminderBefore;
    }
    if (this.loanIsInSimulationMode()) {
      this.dataChangeEvent.emit(this.receivable);
      this.closeEvent.emit('close');
    } else {
      this.receivablesService.saveReceivable(this.data, this.receivable).subscribe(
        (res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.RECEIVABLE,
          );
          this.dataChangeEvent.emit(res);
          this.closeEvent.emit();
        },
        (error) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Error,
            NotificationTypeEnum.Save,
            EntityEnum.RECEIVABLE,
          );
        },
      );
    }
  }

  loanIsInSimulationMode(): boolean {
    return (
      !isNil(this.data.portion) &&
      this.data.loanRelated &&
      (this.data.portion.totalRepayment != this.receivable.amount ||
        this.data.portion.repaymentDate.getTime() != this.receivable.paymentDate.getTime())
    );
  }

  checkCombination() {
    this.initCheckFields();
    if (this.isCompany(this.receivable.beneficiary) || this.isCompany(this.receivable.payer)) {
      this.checkCompanyFundCombination();
    } else if (this.isInvestor(this.receivable.beneficiary) || this.isInvestor(this.receivable.payer)) {
      this.checkFundInvestorCombination();
    }
  }

  initCheckFields() {
    this.receivableState.isValidFundInvestorCombination = true;
    this.receivableState.isValidCombination = true;
    this.receivableState.isValidDealStatus = true;
  }
  checkFundInvestorCombination() {
    if (this.receivable.payable) {
      if (this.receivable.payer != null && this.receivable.beneficiary != null) {
        this.investmentCashflowsService
          .receivableCheckFundShareholderInvestorFundExistence(this.receivable.payer.id, this.receivable.beneficiary.id)
          .subscribe((res) => {
            this.receivableState.isValidFundInvestorCombination = res['result'];
          });
      }
    } else {
      if (this.receivable.beneficiary != null && this.receivable.payer != null) {
        this.investmentCashflowsService
          .receivableCheckFundShareholderInvestorFundExistence(this.receivable.beneficiary.id, this.receivable.payer.id)
          .subscribe((res) => {
            this.receivableState.isValidFundInvestorCombination = res['result'];
          });
      }
    }
  }
  checkCompanyFundCombination() {
    if (this.receivable.payable) {
      let company = this.data.deal != null ? this.data.deal.company : this.receivable.beneficiary;
      if (this.receivable.payer != null && company != null) {
        this.investmentCashflowsService
          .checkCompanyFundExistence(this.receivable.payer.id, company.id)
          .subscribe((res) => {
            this.receivableState.isValidCombination = res['result'];
            this.receivableState.isValidDealStatus = res['loanAndCashflowEnabled'];
          });
      }
    } else {
      let company = this.data.deal != null ? this.data.deal.company : this.receivable.payer;
      if (this.receivable.beneficiary != null && company != null) {
        this.investmentCashflowsService
          .checkCompanyFundExistence(this.receivable.beneficiary.id, company.id)
          .subscribe((res) => {
            this.receivableState.isValidCombination = res['result'];
            this.receivableState.isValidDealStatus = res['loanAndCashflowEnabled'];
          });
      }
    }
  }
  onClear(field: string) {
    switch (field) {
      case 'Type': {
        this.receivable['type'] = null;
        break;
      }
      case 'beneficiary': {
        this.receivable.beneficiary = null;
        break;
      }
      case 'Currency': {
        this.receivable.currency = null;
        break;
      }
      case 'payer': {
        this.receivable.payer = null;
        break;
      }
    }
  }

  cancel() {
    this.closeEvent.emit('close');
  }

  canGenerateCapitallCall(): boolean {
    return this.isInvestor(this.receivable.payer) || this.isInvestor(this.receivable.beneficiary);
  }

  generateCashflow() {
    this.receivableState.submitted = true;
    this.receivableState.submittedGeneration = true;
    if (!this.validGeneration(false)) {
      return;
    }
    let cashflow: Cashflow = new Cashflow();
    if (isNil(this.receivable.cashflow)) {
      if (this.receivable.payable) {
        cashflow.fund = this.receivable.payer;
        cashflow.company = this.receivable.beneficiary;
      } else {
        cashflow.fund = this.receivable.beneficiary;
        cashflow.company = this.receivable.payer;
      }
      cashflow.amountInFcy = this.receivable.amount;
      !isNil(this.receivable.invoiceDate) ? (cashflow.date = this.receivable.invoiceDate) : noop();
      (this.receivable.payable
        ? this.receivableParameters.payableTypesObj
        : this.receivableParameters.receivableTypesObj
      )
        .filter((obj) => obj['type'].id == this.receivable['type'].id)
        .map((res) => {
          cashflow.transactionNature = res.correspondantCashflowType;
        });
    } else {
      cashflow = Object.assign(new Cashflow(), this.receivable.cashflow);
    }
    console.log(cashflow);
    let data: any = { cashflow, receivableRelated: true };
    !isNil(this.data.portion) || !isNil(cashflow.selectedLoanPortion)
      ? (data.portion = isNil(this.data.portion) ? cashflow.selectedLoanPortion : this.data.portion)
      : noop();
    data = { ...data, isReadOnlyAccessRights: this.receivable.editCashflowPermissionLevel < 3 };
    let windowConf = { ...CASHFLOWS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUND.addFundCashflow;
    this.windowService
      .openWindowDeprecated(
        CashflowDialogComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.buttons.GENERATE_CASHFLOW),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.receivable.cashflow = Object.assign(new Cashflow(), res);
          this.saveReceivable();
          this.cancel();
        });
      });
  }
  switchReceivablePayable() {
    if (this.receivable.payable) {
      this.receivable.beneficiary = this.data.company;
      this.receivable.payer = this.data.fund;
    } else {
      this.receivable.beneficiary = this.data.fund;
      this.receivable.payer = this.data.company;
    }
    this.receivableState.isValidCombination = true;
    this.receivableState.isValidDealStatus = true;
    this.receivableState.isValidFundInvestorCombination = true;
    this.selectDefaultTypeForPayapbleAndReceivable();
  }
  getDynamicCashflowButtonLabel(): string {
    return !isNil(this.receivable.cashflow) ? this.buttons.VIEW_GENERATE_CASHFLOW : this.buttons.GENERATE_CASHFLOW;
  }
  getDynamicCapitallCallAndDistributionButtonLabel(): string {
    return !isNil(this.receivable.distribution) ? 'View generated distribution' : 'Generate a distribution';
  }
  onPaidChange(event) {
    if (event.checked) {
      if (
        isNil(this.receivable.distribution) &&
        (this.isInvestor(this.receivable.beneficiary) || this.isInvestor(this.receivable.payer))
      ) {
        this.confirmationDialogService
          .displayConfirmModal('Would you like to generate capital call ?')
          .subscribe(() => {
            this.generateCapitalCallsAndDistribution();
          });
        return;
      }

      if (
        isNil(this.receivable.cashflow) &&
        (this.isCompany(this.receivable.beneficiary) || this.isCompany(this.receivable.payer))
      ) {
        this.confirmationDialogService.displayConfirmModal('Would you like to generate cashflow ?').subscribe(() => {
          this.generateCashflow();
        });
        return;
      }
    }
  }

  generateCapitalCallsAndDistribution() {
    this.receivableState.submitted = true;
    this.receivableState.submittedGeneration = true;
    if (!this.validGeneration(false)) {
      return;
    }
    let capitalCall = new CapitalCallAndDistribution();
    if (isNil(this.receivable.distribution)) {
      if (this.receivable.payable) {
        capitalCall.fund = this.receivable.payer;
        capitalCall.investor = this.receivable.beneficiary;
      } else {
        capitalCall.fund = this.receivable.beneficiary;
        capitalCall.investor = this.receivable.payer;
      }
      capitalCall.amountSecondary = this.receivable.amount;
      capitalCall.date = this.receivable.invoiceDate;
      capitalCall.currency = !isNil(this.receivable.currency) ? this.receivable.currency : null;
      capitalCall.selectedLoanPortion = !isNil(this.receivable.selectedPortion)
        ? this.receivable.selectedPortion
        : null;
      capitalCall.typeCashflow = this.getInvestorsLoanConfig().investorCashflowType;
      (this.receivable.payable
        ? this.receivableParameters.payableTypesObj
        : this.receivableParameters.receivableTypesObj
      )
        .filter((obj) => obj['type'].id == this.receivable['type'].id)
        .map((res) => {
          capitalCall.typeCashflow = res.correspondantInvestorCashflowType;
          console.log(res.correspondantCashflowType);
        });
    } else {
      capitalCall = Object.assign(new CapitalCallAndDistribution(), this.receivable.distribution);
    }
    let data: any = { capitalCall };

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
          if (!isNil(res)) this.receivable.distribution = Object.assign(new CapitalCallAndDistribution(), res);
          if (!isNil(this.data.portion) && !isNil(this.receivable.distribution.loan))
            this.receivable.distribution.loan['type'] = this.data.portion.loan['type'].value;
          this.saveReceivable();
          this.cancel();
        });
      });
  }

  getInvestorsLoanConfig(): LoanConfiguration {
    return this.config.filter((conf) => conf.loanCategory == 'INVESTORS').pop();
  }
  getLoanConfiguration() {
    this.loansService.getLoanConfiguration().subscribe((configuration) => {
      this.config = configuration;
    });
  }

  onReminderChange(event) {
    !event.checked ? (this.receivable.reminderBefore = 0) : noop();
  }

  getReceivablePayers(event) {
    if (this.data.loanCategory === LoanCategoryEnum.PORTFOLIO) {
      if (this.receivable.payable)
        return this.searchDirective.syncSearch(
          event,
          this.dealFunds?.length > 1 ? this.dealFunds : this.receivableParameters.funds,
          'name',
        );
      return this.searchDirective.asyncSearch(event, this.searchService.searchCompanies);
    } else if (this.data.loanCategory === LoanCategoryEnum.INVESTORS) {
      if (this.receivable.payable)
        return this.searchDirective.syncSearch(
          event,
          this.dealFunds?.length > 1 ? this.dealFunds : this.receivableParameters.funds,
          'name',
        );
      return this.searchDirective.syncSearch(event, this.receivableParameters.fundShareholdersAndCompanies, 'name');
    }
    if (this.receivable.payable)
      return this.searchDirective.syncSearch(
        event,
        this.dealFunds?.length > 1 ? this.dealFunds : this.receivableParameters.funds,
        'name',
      );
    return this.searchDirective.syncSearch(event, this.receivableParameters.fundShareholdersAndCompanies, 'name');
  }

  getReceivableBeneficiaries(event) {
    if (this.data.loanCategory === LoanCategoryEnum.PORTFOLIO) {
      if (this.receivable.payable) return this.searchDirective.asyncSearch(event, this.searchService.searchCompanies);
      return this.searchDirective.syncSearch(
        event,
        this.dealFunds?.length > 1 ? this.dealFunds : this.receivableParameters.funds,
        'name',
      );
    } else if (this.data.loanCategory === LoanCategoryEnum.INVESTORS) {
      if (this.receivable.payable)
        return this.searchDirective.syncSearch(event, this.receivableParameters.fundShareholdersAndCompanies, 'name');
      return this.searchDirective.syncSearch(
        event,
        this.dealFunds?.length > 1 ? this.dealFunds : this.receivableParameters.funds,
        'name',
      );
    }
    if (this.receivable.payable)
      return this.searchDirective.syncSearch(event, this.receivableParameters.fundShareholdersAndCompanies, 'name');
    return this.searchDirective.syncSearch(
      event,
      this.dealFunds?.length > 1 ? this.dealFunds : this.receivableParameters.funds,
      'name',
    );
  }

  isInvestor(entity) {
    return entity && entity.type === 'INVESTOR';
  }

  isCompany(entity) {
    return entity && entity.type === 'COMPANY';
  }

  convertAmount(event) {
    if (event) {
      this.convertAmountToFundCcyAmount();
    }
  }

  convertAmountToFundCcyAmount() {
    if (!isNil(this.receivable.amount) && !isNil(this.receivable.paymentDate)) {
      this.receivablesService.convertAmountToFundCcyAmount(this.receivable).subscribe((res) => {
        this.receivable.amountFundCcy = res.amountFundCcy;
      });
    }
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
    this.convertAmountToFundCcyAmount();
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  hasCashFlowPermission(): boolean {
    if (this.receivable.cashflow) {
      return this.receivable.editCashflowPermissionLevel > 1;
    }
    return this.receivable.cashflowPermissionLevel > 2;
  }
}
