import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  OnInit,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { Loan } from '../../models/loan';
import { SelectItem } from 'primeng/api';
import { LOAN_TYPES } from '../../loans-config';
import { ViewState } from '../../models/view-state';
import { isNil } from 'lodash';
import { Company } from 'src/app/investors/models/Company';
import { LoansService } from '../../services/loans.service';
import { LoanSimulationComponent } from '../loan-simulation/loan-simulation.component';
import { ConfirmationDialogService, INTRO_CONFIG_FUND, WindowConfigService, WindowService } from 'window-lib';
import { noop } from 'rxjs';
import { SearchService } from 'src/app/utils/services/search.service';
import { LoanSimulationVariation } from '../../models/loan-simulation-variation';
import { LoanPortion } from '../../models/loan-portion';
import { LoanParameters } from '../../models/loan-parameters';
import CashflowDialogComponent from 'src/app/investment-cashflows/components/cashflow-dialog/cashflow-dialog.component';
import { CASHFLOWS_CONFIG } from 'src/app/investment-cashflows/cashflow-config';
import { Cashflow } from 'src/app/investment-cashflows/models/cashflow';
import { LoanConfiguration } from '../../models/loan-configuration';
import { CashflowsService } from 'src/app/fund/services/cashflows.service';
import { AuditComponent, SearchDirective } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { InvestmentCashflowsService } from 'src/app/investment-cashflows/services/investment-cashflows.service';
import {
  CustomForm,
  CustomModuleFormDetails,
  CustomSectionDetails,
  CustomTabView,
  NotificationStatusEnum,
  SubModuleScopeEnum,
} from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { LoanCategoryEnum } from '../../models/LoanCategoryEnum';
import { AddCapitalCallsDistComponent } from '../../../capital-calls-distributions/components/add-capital-calls-dist/add-capital-calls-dist.component';
import { CapitalCallAndDistribution } from '../../../capital-calls-distributions/models/capital-calls-distribution';
import { CapitalCallsAndDistributionsService } from 'src/app/capital-calls-distributions/services/capital-calls-and-distributions.service';
import { FormBuilderService } from '../../../custom-form/services/form-builder.service';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';
import { ADD_ACTIVITY_CONFIG } from '../../../crm-activity/crm-activity.config';

@Component({
  selector: 'app-loans-dialog',
  templateUrl: './loans-dialog.component.html',
  styleUrls: ['./loans-dialog.component.css'],
  providers: [InvestmentCashflowsService, LoansService],
})
export class LoansDialogComponent extends AuditComponent implements OnInit {
  @ViewChild('ScheduleContainer', { read: ViewContainerRef, static: true }) scheduleContainer: ViewContainerRef;
  @ViewChild('searchDirective') searchDirective: SearchDirective;
  @ViewChild('searchDirective2') searchDirective2: SearchDirective;
  @ViewChild('searchDirective3') searchDirective3: SearchDirective;
  loan: Loan = new Loan();
  loanTypes: SelectItem[] = LOAN_TYPES;
  addState: ViewState = new ViewState();
  scheduleComponent: LoanSimulationComponent;
  originalLoan: Loan = new Loan();
  parameters: LoanParameters = new LoanParameters();
  editMode: boolean = false;
  hasRescheduled: boolean = false;
  loanAndCashflowEnabled: boolean = true;
  config: LoanConfiguration[] = [];
  loanNames: string[] = [];
  lenders = [];
  irregularLoanPortions: { id: number; date: Date | null; outOfOrder: boolean }[] = [];
  orignalLoanName: string = '';
  uniqueName: boolean = true;
  datesOutOfOrder: boolean = false;
  isInvestorsLoans: boolean = false;
  isPortfolioLoans: boolean = false;
  validCustomFields: boolean = true;
  allIrregularDatesRequired: boolean = false;
  isGracePeriodShorterThanDuration: boolean = true;
  isGracePeriodMultipleOfPeriodicity: boolean = true;
  customForm: CustomForm;
  companiesList: any[] = [];
  canGenerateCashflowOrContribution: boolean = false;
  customFormModuleDetails: CustomModuleFormDetails;
  customSection: CustomSectionDetails;
  customTabView: CustomTabView;
  constructor(
    private formBuilderService: FormBuilderService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private loansService: LoansService,
    private windowService: WindowService,
    private globalMessageService: GlobalMessageService,
    private windowConfigService: WindowConfigService,
    public searchService: SearchService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private confirmationDialogService: ConfirmationDialogService,
    private capitalCallsAndDistributionsService: CapitalCallsAndDistributionsService,
    private cashflowsService: CashflowsService,
    private investmentCashflowsService: InvestmentCashflowsService,
    private accessRightsService: AccessRightsService,
  ) {
    super(sharedService);
    this.onDataChangeReceived();
  }

  async ngOnInit() {
    await this.getCustomFormModuleDetails();
    this.getCustomForm();
    this.setInvestorsLoans();
    this.setPortfolioLoans();
    this.getLoansNames();
    this.getParameters();
    this.getLoanDetails();
    this.getLoanConfiguration();
    this.calculateRows();
    this.checkValidityOfGracePeriod();
    this.getCompaniesList();
  }

  getCustomForm() {
    this.formBuilderService.getFormByCustomTabViewId(this.customTabView.id, this.loan?.id).subscribe(
      (customForm: CustomForm) => {
        this.customForm = customForm;
      },
      (err) => {
        this.customForm = {
          id: null,
          entityScope: null,
          fieldSets: [],
        };
      },
    );
  }

  setInvestorsLoans() {
    this.isInvestorsLoans =
      this.data.loansType == 'INVESTORS' || (!isNil(this.data.loan) && this.data.loan.category == 'INVESTORS');
  }

  setPortfolioLoans() {
    this.isPortfolioLoans =
      this.data.loansType == 'PORTFOLIO' || (!isNil(this.data.loan) && this.data.loan.category == 'PORTFOLIO');
  }

  getLoansNames() {
    this.loansService.getLoanNames().subscribe((res) => (this.loanNames = res));
  }

  getLoanDetails() {
    if (!isNil(this.data.loan)) {
      this.loan = Object.assign(new Loan(), this.data.loan);

      this.orignalLoanName = this.loan.name;
      this.loan['type'] = this.loanTypes.filter((option) => option.value == this.data.loan['type'])[0];
      this.originalLoan = Object.assign(new Loan(), this.loan);
      this.loan.spv = this.data.loan.spv;
      if (!isNil(this.data.currency))
        this.loan.currency = this.parameters.currencies.filter((cur) => cur.id == this.data.currency.id)[0];
      this.editMode = true;
    }
    !isNil(this.data.loan) ? this.insertLoanScheduleComponent() : this.insertLoanScheduleComponent(true);
    isNil(this.loan.company.id) ? (this.loan.company = null) : noop();
  }

  getLoanConfiguration() {
    this.loansService.getLoanConfiguration().subscribe((configuration) => {
      this.config = configuration;
    });
  }

  onDataChangeReceived() {
    this.loansService.getData().subscribe((data: any) => {
      if (!isNil(this.loan.firstPayDate)) this.loan.firstPayDate = data;
    });
  }

  getParameters() {
    this.loansService.getLoanParameters().subscribe((res) => {
      this.parameters = { ...res };
      this.selectDefaultTypeForPayapbleAndReceivable();
      if (this.isPortfolioLoans) {
        if (!isNil(this.data.lender)) {
          let fundName: any = this.parameters.funds.find((el) => el.id == this.data.lender.id);
          this.loan.lender = fundName;
          this.loan.beneficiary = this.data.beneficiary;
          this.checkCanGenerateCashflow();
        }
      } else if (this.isInvestorsLoans) {
        if (!isNil(this.data.beneficiary)) {
          let fundName: any = this.parameters.funds.find((el) => el.id == this.data.beneficiary.id);
          //this.loan.lender = fundName;
          this.loan.beneficiary = fundName;
          this.checkCanGenerateContribution();
        }
      }
    });
  }

  selectDefaultTypeForPayapbleAndReceivable() {
    if (!isNil(this.data.loan)) return;

    this.parameters.currencies.forEach((currency: any) => {
      if (currency.defaultCurrency) {
        this.loan.currency = currency;
      }
    });
  }

  cancel() {
    this.closeEvent.emit();
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  isValidSave() {
    this.checkUniqueName();
    return (
      (this.data.isGlobal ? !isNil(this.loan.beneficiary) : true) &&
      !isNil(this.loan.name) &&
      this.loan.name.length != 0 &&
      !isNil(this.loan.amount) &&
      !isNil(this.loan.periodicity) &&
      !isNil(this.loan.duration) &&
      this.loan.periodicity > 0 &&
      this.loan.periodicity <= this.loan.duration &&
      !isNil(this.loan.ratePercentage) &&
      !isNil(this.loan.firstPayDate) &&
      !isNil(this.loan.signatureDate) &&
      !isNil(this.loan.type) &&
      !isNil(this.loan.lender) &&
      !isNil(this.loan.currency) &&
      this.addState.isValidCombination &&
      this.addState.isFundInvestorValidCombination &&
      this.uniqueName
    );
  }

  save() {
    this.setSubmittedState(true);
    this.setFirstPayDateForIRRPayment();
    if (!this.checkSaveValidity()) return;
    let loanSimulationDto: LoanSimulationVariation = this.generateLoanToSave();
    this.generateRelatedCapitalCallOrCashFlowAndSave(loanSimulationDto);
  }

  setFirstPayDateForIRRPayment() {
    if (!this.loan.regularPayment) this.loan.firstPayDate = this.irregularLoanPortions[0].date;
  }

  setSubmittedState(state) {
    this.addState.submitted = state;
  }

  generateRelatedCapitalCallOrCashFlowAndSave(loanSimulationDto) {
    if (this.isPortfolioLoans && this.loan.generateCashflow && !this.editMode) {
      this.generateCashflow(loanSimulationDto);
    } else if (this.isInvestorsLoans && this.loan.generateCashflow && !this.editMode) {
      this.generateCapitalCallsAndDistribution(loanSimulationDto);
    } else {
      loanSimulationDto.loan['type'] = this.loan['type'].value;
      this.saveLoan(loanSimulationDto);
    }
  }

  generateLoanToSave() {
    let loanSimulationDto: LoanSimulationVariation = new LoanSimulationVariation();
    if (!isNil(this.scheduleComponent)) {
      loanSimulationDto.portions = [...this.scheduleComponent.loanPortions];
      loanSimulationDto.deletedPortions = [...this.scheduleComponent.deletedPortions];
    }
    if (!this.data.isGlobal) this.loan.company = Object.assign(new Company(), this.data.company);
    loanSimulationDto.loan = Object.assign(new Loan(), this.loan);
    return loanSimulationDto;
  }

  checkSaveValidity() {
    let isValid = true;
    if (!this.isValidSave() || this.checkDatesFilled() || !this.checkValidityOfGracePeriod()) {
      isValid = false;
    }

    if (this.arePaymentDatesNotinChronologicalOrder()) {
      this.displayAlert('Dates of repayment should be in chronological order');
      isValid = false;
    }

    if (this.isPrincipalLessThanLoanCapital()) {
      this.displayAlert("Total principles is less than the loan's capital");
      isValid = false;
    }

    if (!this.isFirstPayDateAfterSignatureDate()) isValid = false;

    return isValid;
  }

  arePaymentDatesNotinChronologicalOrder() {
    return !isNil(this.loan.regularPayment) && this.loan.regularPayment && this.datesOutOfOrder;
  }

  isPrincipalLessThanLoanCapital() {
    return !isNil(this.scheduleComponent) && this.checkTotalPrinciples();
  }

  displayAlert(message) {
    this.confirmationDialogService.displayAlertModal(message);
  }

  generateCashflow(loanSimulationDto) {
    let data: any = { cashflow: this.createRelatedCashFlow(), loanRelated: true };
    this.windowService
      .openWindowDeprecated(
        CashflowDialogComponent,
        data,
        this.windowConfigService.createConfig(CASHFLOWS_CONFIG, 'Generate Cashflow'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          let cashflow: Cashflow = Object.assign(new Cashflow(), res);
          if (!isNil(res)) loanSimulationDto.loan['type'] = this.loan['type'].value;
          this.saveLoan(loanSimulationDto, cashflow);
          this.cancel();
        });
      });
  }

  saveLoan(loanSimulationDto, cashflow?) {
    loanSimulationDto.loan.category = this.isInvestorsLoans ? LoanCategoryEnum.INVESTORS : LoanCategoryEnum.PORTFOLIO;
    loanSimulationDto.selectedCurrency = this.scheduleComponent.selectedCurrency;
    var callbackMethod = () => {
      this.executeLoanCashflowSave(loanSimulationDto, cashflow);
    };
    this.hasLoanPortionChanged(loanSimulationDto, callbackMethod);
  }

  executeLoanCashflowSave(loanSimulationDto, cashflow?) {
    this.loansService.saveLoan(loanSimulationDto).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Loan saved successfully',
        'Success',
      );
      this.dataChangeEvent.emit();
      if (cashflow) {
        cashflow.loan = res;
        this.saveCashflow(cashflow);
      }
      this.closeEvent.emit();
    });
  }

  hasLoanPortionChanged(loanSimulationDto, callBackMethod) {
    this.loansService.checkLoanPortionsChanges(loanSimulationDto).subscribe((res) => {
      if (res) {
        this.confirmationDialogService
          .displayConfirmModal('there will be automatic adjustment of the linked cashflows !')
          .subscribe(() => {
            callBackMethod();
          });
      } else {
        callBackMethod();
      }
    });
  }

  getPortfolioLoanConfig(): LoanConfiguration {
    return this.config.filter((conf) => conf.loanCategory == 'PORTFOLIO').pop();
  }

  getInvestorsLoanConfig(): LoanConfiguration {
    return this.config.filter((conf) => conf.loanCategory == 'INVESTORS').pop();
  }

  createRelatedCashFlow(): Cashflow {
    let cashflow: Cashflow = new Cashflow();
    cashflow.fund = this.loan.lender;
    cashflow.company = this.loan.beneficiary;
    cashflow.amountInFcy = this.loan.amount;
    cashflow.date = this.loan.signatureDate;
    cashflow.loan = this.loan;
    cashflow.transactionNature = this.getPortfolioLoanConfig().investementCashflowType;
    return cashflow;
  }

  checkTotalPrinciples() {
    var sum = this.scheduleComponent.loanPortions.reduce((sum, portion) => sum + portion.principal, 0);
    return this.scheduleComponent.data.isPlaceholder && this.scheduleComponent.loanPortions.length == 0
      ? false
      : sum + 1 < this.loan.amount;
  }

  simulate() {
    this.setSubmittedState(true);
    this.setFirstPayDateForIRRPayment();
    if (
      !this.isValidSave() ||
      this.checkDatesFilled() ||
      this.arePaymentDatesNotinChronologicalOrder() ||
      !this.checkValidityOfGracePeriod()
    ) {
      return;
    }
    this.insertLoanScheduleComponent();
    this.originalLoan = Object.assign(new Loan(), this.loan);
    this.hasRescheduled = true;
  }

  onTypeChange() {
    this.loan['type'].value == 'CONSTANT' ? (this.loan.capitalizedInterest = false) : noop();
    this.loan['type'].value == 'BULLET' ? (this.loan.periodicity = 1) : noop();
  }

  changeFirstPaymentDate($event) {
    this.loansService.updatedData($event);
  }

  insertLoanScheduleComponent(isPlaceholder?: boolean) {
    this.scheduleContainer.clear();
    const scheduleFactory = this.componentFactoryResolver.resolveComponentFactory(LoanSimulationComponent);
    const scheduleComponent = scheduleFactory.create(this.scheduleContainer.parentInjector);
    isNil(this.loan.company) ? (this.loan.company = Object.assign(new Company(), this.data.company)) : noop();
    if (this.irregularLoanPortions.length > 0) {
      this.loan.irregularLoanPortions = this.irregularLoanPortions.map((portion) => {
        const loanPortion = new LoanPortion();
        let firstDate = portion.date;
        loanPortion.repaymentDate = firstDate;
        return loanPortion;
      });
    }
    // this.loan.irregularLoanPortions = this.irregularLoanPortions.map(date=>date.date);
    var data: any = { ...this.data, loan: this.loan };
    data.isPlaceholder = !isNil(isPlaceholder);
    data.isInvestorsLoans = this.isInvestorsLoans;
    scheduleComponent.instance.data = data;
    this.scheduleComponent = scheduleComponent.instance;
    this.scheduleComponent.dataChangeEvent.subscribe(() => {
      if (this.scheduleComponent.loanPortions.length != 0) {
        var validPortions: LoanPortion[] = this.scheduleComponent.loanPortions.filter(
          (portion) => !isNil(portion.totalRepayment) && portion.totalRepayment != 0,
        );
        this.loan.maturityDate = validPortions[validPortions.length - 1].repaymentDate;
      }
    });
    this.scheduleContainer.insert(scheduleComponent.hostView);
  }

  loanHasNotChanged(): boolean {
    var limitedFirstLoan: Loan = Object.assign(new Loan(), this.originalLoan);
    var limitedSecondLoan: Loan = Object.assign(new Loan(), this.loan);
    delete limitedFirstLoan.name;
    delete limitedFirstLoan.beneficiary;
    delete limitedFirstLoan.lender;
    delete limitedFirstLoan.comment;
    delete limitedFirstLoan.maturityDate;
    delete limitedFirstLoan.convertible;
    delete limitedSecondLoan.name;
    delete limitedSecondLoan.beneficiary;
    delete limitedSecondLoan.lender;
    delete limitedSecondLoan.comment;
    delete limitedSecondLoan.maturityDate;
    delete limitedSecondLoan.convertible;
    return JSON.stringify(limitedFirstLoan) === JSON.stringify(limitedSecondLoan);
  }

  checkCompanyFundCombination() {
    if (!isNil(this.loan.lender) && !isNil(this.loan.beneficiary)) {
      this.investmentCashflowsService
        .checkCompanyFundExistence(this.loan.lender.id, this.loan.beneficiary.id)
        .subscribe((res) => {
          this.addState.isValidCombination = res['result'];
          this.loanAndCashflowEnabled = res['loanAndCashflowEnabled'];
        });
    }
  }

  checkCanGenerateCashflow() {
    if (this.loan?.beneficiary?.id) {
      this.investmentCashflowsService
        .checkCompanyFundCashflowAccess(this.loan.lender.id, this.loan.beneficiary.id)
        .subscribe((res) => {
          this.canGenerateCashflowOrContribution = res;
        });
    }
  }

  checkCanGenerateContribution() {
    if (this.loan.beneficiary) {
      this.accessRightsService.getPrivilegeFund(this.loan.beneficiary.id, 'FUND_PROFILE', 3).subscribe((res) => {
        this.canGenerateCashflowOrContribution = res;
      });
    }
  }

  checkShareholderInvestorFundCombination() {
    if (!isNil(this.loan.lender) && !isNil(this.loan.beneficiary)) {
      this.investmentCashflowsService
        .checkFundShareholderInvestorFundExistence(this.loan.beneficiary.id, this.loan.lender.id)
        .subscribe((res) => {
          this.addState.isFundInvestorValidCombination = res['result'];
        });
    }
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

  canReschedule(): boolean {
    return !isNil(this.data.loan) ? !this.loanHasNotChanged() : !this.loanHasNotChanged() && this.hasRescheduled;
  }

  isBullet(): boolean {
    return !isNil(this.loan['type']) && this.loan['type'].value == 'BULLET';
  }

  isValidPeriodicity(): boolean {
    return !isNil(this.loan.duration) && !isNil(this.loan.periodicity)
      ? 0 < this.loan.periodicity && this.loan.periodicity <= this.loan.duration
      : true;
  }

  isUniqueName(): boolean {
    return (
      this.loan.name.toLowerCase() == this.orignalLoanName.toLowerCase() ||
      this.loanNames.find((name) => name.toLowerCase() == this.loan.name.toLowerCase()) == undefined
    );
  }

  checkUniqueName() {
    this.uniqueName = this.isUniqueName();
  }

  getLenders(event: any) {
    console.log(event);
    if (this.isPortfolioLoans) {
      let fundList = this.data.lenderList?.length > 1 ? this.data.lenderList : this.parameters.funds;
      this.searchDirective3.syncSearch(event, fundList, 'name');
      this.lenders = this.searchDirective3.searchResults;
    } else if (this.isInvestorsLoans) {
      if (
        (!isNil(this.data.beneficiary) && !isNil(this.data.beneficiary.id)) ||
        (!isNil(this.loan.beneficiary) && !isNil(this.loan.beneficiary.id))
      ) {
        let beneficiaryId = !isNil(this.data.beneficiary) ? this.data.beneficiary.id : this.loan.beneficiary.id;
        this.searchService
          .searchInvestorsShareholders(event.query, beneficiaryId, true)
          .subscribe((res) => (this.lenders = res));
      } else {
        this.searchDirective3.asyncSearch(event, this.searchService.searchInvestorsDebt);
        this.lenders = this.searchDirective3.searchResults;
      }
    }
  }

  getCompaniesList() {
    if (this.isPortfolioLoans) {
      this.searchService.getCompanyListLoanValidated(this.data?.lender?.id).subscribe((res) => {
        this.companiesList = res;
      });
    }
  }

  getBeneficiaries(event: any) {
    if (this.isPortfolioLoans) return this.searchDirective2.syncSearch(event, this.companiesList, 'name');
    else if (this.isInvestorsLoans) return this.searchDirective2.syncSearch(event, this.parameters.funds, 'name');
  }

  checkCombination() {
    if (this.isPortfolioLoans) {
      this.checkCompanyFundCombination();
      this.checkCanGenerateCashflow();
    } else if (this.isInvestorsLoans) {
      this.checkShareholderInvestorFundCombination();
      this.checkCanGenerateContribution();
    }
  }

  saveLoanAndDestribution(loanSimulationDto, destribution?) {
    loanSimulationDto.loan.category = this.isInvestorsLoans ? LoanCategoryEnum.INVESTORS : LoanCategoryEnum.PORTFOLIO;
    var callbackMethod = () => {
      this.executeLoanCashflowSave(loanSimulationDto, destribution);
    };
    this.hasLoanPortionChanged(loanSimulationDto, callbackMethod);
  }

  saveCapitalCall(destribution: any) {
    this.capitalCallsAndDistributionsService.saveCapitalCall(destribution).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Destribution saved',
        'Success',
      );
    });
  }

  isVisibleCapitalisationInterestGracePeriodField() {
    return (
      !this.loan.capitalizedInterest &&
      this.loan.gracePeriod &&
      this.loan.gracePeriod != 0 &&
      this.loan.type?.value != 'BULLET'
    );
  }

  calculateRows(): void {
    if (!isNil(this.loan.portions) && this.loan.portions.length > 0) {
      if (this.loan.portions.length > 0) {
        this.irregularLoanPortions = this.loan.portions.slice(0, 12 / this.loan.periodicity).map((loanPortion) => {
          return {
            id: loanPortion.id,
            date: loanPortion.repaymentDate,
            outOfOrder: false,
          };
        });
      }
    } else {
      if (this.loan.periodicity > 0 && this.isDividerOfTwelve(this.loan.periodicity)) {
        const n = Math.floor(12 / this.loan.periodicity);
        this.irregularLoanPortions = Array.from({ length: n }, (_, i) => ({
          id: i + 1,
          date: null,
          outOfOrder: false,
        }));
      } else if (!this.isDividerOfTwelve(this.loan.periodicity)) {
        this.irregularLoanPortions = Array.from({ length: 1 }, (_, i) => ({
          id: i + 1,
          date: null,
          outOfOrder: false,
        }));
      } else {
        this.irregularLoanPortions = [];
      }
    }
  }

  isDividerOfTwelve(num: number): boolean {
    if (num === 0) {
      return false;
    }
    return 12 % num === 0;
  }

  checkDatesInOrder() {
    this.datesOutOfOrder = false;
    for (let i = 1; i < this.irregularLoanPortions.length; i++) {
      const currentDate = this.irregularLoanPortions[i].date;
      const previousDate = this.irregularLoanPortions[i - 1].date;

      if (currentDate == null || previousDate == null) {
        this.irregularLoanPortions[i].outOfOrder = false;
        continue;
      }

      if (new Date(currentDate) < new Date(previousDate)) {
        this.irregularLoanPortions[i].outOfOrder = true;
        this.datesOutOfOrder = true;
      } else {
        this.irregularLoanPortions[i].outOfOrder = false;
      }
    }
  }

  checkDatesFilled() {
    this.allIrregularDatesRequired = false;
    if (!this.loan.regularPayment && this.irregularLoanPortions.length > 0) {
      this.allIrregularDatesRequired = this.irregularLoanPortions.some((item) => isNil(item.date));
    }
    return this.allIrregularDatesRequired;
  }

  displayIrregularPaymentDatesTable() {
    return !this.loan.regularPayment && this.loan.periodicity > 0 && this.isDividerOfTwelve(this.loan.periodicity);
  }

  checkValidityOfGracePeriod() {
    this.checkGracePeriodMultipleOfPeriodicity();
    this.checkGracePeriodShorterThanDuration();
    return (
      (this.loan.periodicity == null || this.isGracePeriodMultipleOfPeriodicity) &&
      this.isGracePeriodShorterThanDuration
    );
  }

  checkGracePeriodShorterThanDuration() {
    this.isGracePeriodShorterThanDuration = this.loan.gracePeriod < this.loan.duration;
  }

  checkGracePeriodMultipleOfPeriodicity() {
    this.isGracePeriodMultipleOfPeriodicity =
      this.loan.periodicity != null && this.loan.gracePeriod % this.loan.periodicity == 0;
  }

  setInterestCapitalization(event) {
    console.log(event);
    if (this.loan.capitalizedInterest) {
      this.loan.interestCapitalization = false;
    }
  }

  updateCapitalizedIntersetState() {
    if (this.loan.gracePeriod == null || this.loan.gracePeriod == 0) {
      this.loan.interestCapitalization = false;
    }
  }

  protected isFirstPayDateAfterSignatureDate() {
    return this.loan.firstPayDate > this.loan.signatureDate;
  }

  private async getCustomFormModuleDetails() {
    this.customFormModuleDetails = await this.formBuilderService
      .getCustomFormModuleDetailsByModuleName('LOAN')
      .toPromise();
    this.customSection = this.customFormModuleDetails.customSections.find(
      (section) => section.sectionName === 'LOANS.LOANS' && section.isDynamicSection == false,
    );
    this.customTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Loan',
    );
  }

  private generateCapitalCallsAndDistribution(loanSimulationDto: LoanSimulationVariation) {
    let capitalCall = new CapitalCallAndDistribution();
    capitalCall.investor = this.loan.lender;
    capitalCall.fund = this.loan.beneficiary;
    capitalCall.currency = this.loan.currency;
    // capitalCall.amount = this.loan.amount;
    capitalCall.amountSecondary = this.loan.amount;
    capitalCall.date = this.loan.signatureDate;
    capitalCall.typeCashflow = this.getInvestorsLoanConfig().investorCashflowType;
    capitalCall.loan = this.loan;
    // capitalCall.loan['type'] = this.loan['type'].value;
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
          if (!isNil(res)) loanSimulationDto.loan['type'] = this.loan['type'].value;
          loanSimulationDto.selectedCurrency = this.scheduleComponent.selectedCurrency;
          this.saveLoanAndDestribution(loanSimulationDto, res);
          this.cancel();
        });
      });
  }
}
