import { Component, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { Loan } from '../../models/loan';
import { DomHandler } from 'primeng/dom';
import { SelectItem } from 'primeng/api';
import { VALUATION_CONFIG } from '../../loans-config';
import { LoansService } from '../../services/loans.service';
import { ViewState } from '../../models/view-state';
import { LoanPortion } from '../../models/loan-portion';
import { LoanSimulationVariation } from '../../models/loan-simulation-variation';
import { Table } from 'primeng/table';
import { BehaviorSubject, noop, of } from 'rxjs';
import { debounceTime, skip, switchMap, tap } from 'rxjs/operators';
import { ConfirmationDialogService, INTRO_CONFIG_FUND, WindowConfigService, WindowService } from 'window-lib';
import { isNil } from 'lodash';
import { LoanSums } from '../../models/loan-sums';
import { AddReceivableComponent } from 'src/app/receivables/components/add-receivable/add-receivable.component';
import { ADD_RECEIVABLE_CONFIG } from 'src/app/receivables/receivable-config';
import { Receivable } from 'src/app/receivables/models/receivable';
import { ValuationComponent } from '../valuation/valuation.component';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { PermissionService } from 'src/app/utils/services/permission.service';

const TABLE_VIEW_DELAY: number = 5;

@Component({
  selector: 'app-loan-simulation',
  templateUrl: './loan-simulation.component.html',
  styleUrls: ['./loan-simulation.component.css'],
  providers: [LoansService],
})
export class LoanSimulationComponent extends AuditComponent implements OnInit, OnDestroy {
  @ViewChild('Simulationtable', { static: true }) table: Table;
  loan: Loan;
  state: ViewState = new ViewState();
  loanPortions: LoanPortion[] = [];
  valueChangeSubject: BehaviorSubject<any> = new BehaviorSubject<any>({});
  ID: string;
  sums: LoanSums = new LoanSums();
  originalRepaymentDate: Date;
  deletedPortions: number[] = [];

  currencyTypes: SelectItem[] = [
    { label: 'Fund Ccy', value: 'fcy' },
    { label: 'Loan Ccy', value: 'lcy' },
  ];
  selectedCurrency: string;

  constructor(
    sharedService: SharedAuditService,
    private loansService: LoansService,
    private confirmationDialogService: ConfirmationDialogService,
    private permissionService: PermissionService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {
    super(sharedService);
    this.ID = this.generateID();
    this.onDataChangeReceived();
  }

  ngOnInit() {
    this.initDefaultCurrency();
    if (!this.data.isPlaceholder) {
      this.getLoanDetails();
      this.updateSimulationOnValueChange();
    }
  }

  getLoanDetails() {
    this.loan = Object.assign(new Loan(), this.data.loan);
    var loanClone: Loan = Object.assign(new Loan(), this.loan);
    loanClone.type = loanClone.type.value;
    this.loansService.getLoanSimulation(loanClone).subscribe((res) => {
      this.loanPortions = [...res];
      this.calculateSums();
      this.dataChangeEvent.emit();
    });
  }
  updateSimulationOnValueChange() {
    this.valueChangeSubject
      .pipe(
        skip(1),
        debounceTime(1000),
        switchMap(() => this.getValue()),
        tap((obj: any) => this.updateSimulation(obj.field, obj.index)),
      )
      .subscribe();
  }
  initDefaultCurrency() {
    this.selectedCurrency = 'lcy';
  }
  cancel() {
    this.closeEvent.emit();
  }

  generateID() {
    return Math.random().toString(36).substr(2, 9);
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  onValueChange(portion, field, newValue, index) {
    if (portion[field] != newValue && (field == 'principal' ? this.checkValidPrincipalInput(newValue, index) : true)) {
      portion[field] = newValue;
      this.valueChangeSubject.next({ field, index });
    } else {
      !this.checkValidPrincipalInput(newValue, index) && field == 'principal' && portion[field] != newValue
        ? this.confirmationDialogService.displayAlertModal("You have exceeded the loan's capital")
        : noop();
    }
  }

  onDateInput(portion, field, newValue, index) {
    if (index == 0) this.loansService.updatedData(newValue);
    !isNil(portion[field]) ? this.valueChangeSubject.next({ field, index }) : noop();
  }

  blur(portion, field) {
    isNil(portion[field]) ? (portion[field] = this.originalRepaymentDate) : noop();
  }

  checkValidPrincipalInput(principal: number, index: number): boolean {
    var sum = this.loanPortions.filter((elt, ind) => ind != index).reduce((sum, portion) => sum + portion.principal, 0);
    sum += principal;
    return sum <= this.loan.amount;
  }

  onInterestValueChange(portion, field, newValue, index) {
    var capitalizedInterstsSum: number = this.previousPortionsCapitalizedInterestSum(index);
    if (
      portion[field] != newValue &&
      (field == 'interestsCapitalization'
        ? portion.totalInterests >= newValue
        : newValue <= portion.totalInterests + capitalizedInterstsSum)
    ) {
      portion[field] = newValue;
      this.valueChangeSubject.next({ field, index });
    } else {
      field == 'interestsCapitalization' && portion.totalInterests < newValue
        ? this.confirmationDialogService.displayAlertModal("You have exceeded the portion's total interests")
        : noop();
      field == 'interests' && newValue > portion.totalInterests + capitalizedInterstsSum
        ? this.confirmationDialogService.displayAlertModal('You have exceeded the limited value')
        : noop();
    }
  }

  previousPortionsCapitalizedInterestSum(index: number): number {
    var capitalizedInterestsSum = this.loanPortions
      .filter((elt, ind) => ind < index)
      .reduce((capitalizedInterestsSum, portion) => capitalizedInterestsSum + portion.interestsCapitalization, 0);
    var paidInterests = this.loanPortions
      .filter((elt, ind) => ind < index && elt.interests + elt.interestsCapitalization > elt.totalInterests)
      .reduce((paidInterests, portion) => paidInterests + portion.interests - portion.totalInterests, 0);
    return capitalizedInterestsSum - paidInterests;
  }

  getValue() {
    return of(this.valueChangeSubject.getValue());
  }

  updateSimulation(field: string, index: number) {
    if (field == 'interestsCapitalization') {
      var capitalizedInterstsSum: number = this.previousPortionsCapitalizedInterestSum(index);
      var portion: LoanPortion = this.loanPortions[index];
      portion['interests'] =
        portion.interests > portion.totalInterests
          ? portion.interests + portion.interestsCapitalization > portion.totalInterests + capitalizedInterstsSum
            ? portion.interests - portion.interestsCapitalization
            : portion.interests
          : portion.totalInterests - portion.interestsCapitalization;
    }
    if (field == 'interests') {
      var capitalizedInterstsSum: number = this.previousPortionsCapitalizedInterestSum(index);
      var portion: LoanPortion = this.loanPortions[index];
      portion['interestsCapitalization'] =
        portion.interests > portion.totalInterests
          ? portion.interests + portion.interestsCapitalization > portion.totalInterests + capitalizedInterstsSum
            ? 0
            : portion.interestsCapitalization
          : portion.totalInterests - portion.interests;
    }
    var variation: LoanSimulationVariation = new LoanSimulationVariation();
    variation.firstPortionModifiedIndex = index;
    variation.portions = this.loanPortions;
    var loanClone: Loan = Object.assign(new Loan(), this.loan);
    loanClone.type = loanClone.type.value;
    variation.loan = loanClone;
    this.loansService.simulateLoan(variation).subscribe((res) => {
      this.loanPortions = [...res];
      setTimeout(() => {
        var eltTd = document.getElementById(`td-${this.ID}-${field}-${index}`);
        DomHandler.addClass(eltTd, 'ui-editing-cell');
        this.table.editingCell = eltTd;
      }, TABLE_VIEW_DELAY);
      setTimeout(() => {
        DomHandler.invokeElementMethod(this.table.editingCell.firstElementChild.firstElementChild, 'focus');
      }, TABLE_VIEW_DELAY);
      this.calculateSums();
      this.dataChangeEvent.emit();
    });
  }

  calculateSums() {
    this.sums.principle = this.loanPortions.reduce((sum, portion) => sum + portion.principal, 0);
    this.sums.interests = this.loanPortions.reduce((sum, portion) => sum + portion.interests, 0);
    this.sums.totalRepayment = this.loanPortions.reduce((sum, portion) => sum + portion.totalRepayment, 0);
    this.sums.interestsCapitalization = this.loanPortions.reduce(
      (sum, portion) => sum + portion.interestsCapitalization,
      0,
    );
  }

  deleteLoanPortion(index: number) {
    var loanDto: LoanSimulationVariation = new LoanSimulationVariation();
    loanDto.firstPortionModifiedIndex = index;
    loanDto.portions = this.loanPortions;
    var loanClone: Loan = Object.assign(new Loan(), this.loan);
    loanClone.type = loanClone.type.value;
    loanDto.loan = loanClone;
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this loan portion?')
      .subscribe(() => {
        var portion: LoanPortion = this.loanPortions[index];
        !isNil(portion.id) ? this.deletedPortions.push(portion.id) : noop();
        this.loansService.deleteLoanPortion(loanDto).subscribe((res) => {
          this.loanPortions = [...res];
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Loan portion deleted',
            'Success',
          );
          this.calculateSums();
          this.dataChangeEvent.emit();
        });
      });
  }

  canAdd(): boolean {
    var lastPortion: LoanPortion = this.loanPortions[this.loanPortions.length - 1];
    return this.loan['type'].value == 'BULLET'
      ? true
      : !isNil(lastPortion.principal) &&
          !isNil(lastPortion.interestRate) &&
          lastPortion.principal != 0 &&
          lastPortion.interestRate != 0;
  }

  addLoanPortion() {
    if (!this.canAdd()) {
      return;
    }
    var loanDto: LoanSimulationVariation = new LoanSimulationVariation();
    loanDto.portions = this.loanPortions;
    var loanClone: Loan = Object.assign(new Loan(), this.loan);
    loanClone.type = loanClone.type.value;
    loanDto.loan = loanClone;
    this.loansService.addLoanPortion(loanDto).subscribe((res) => {
      if (this.loanPortions.length != res.length) {
        this.loanPortions = [...res];
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Loan portion added',
          'Success',
        );
        this.calculateSums();
        this.dataChangeEvent.emit();
      }
    });
  }

  refreshSchedule() {
    this.confirmationDialogService
      .displayConfirmModal("Unsaved changes will be lost.Do you really want to refresh loan's schedule?")
      .subscribe(() => {
        this.deletedPortions = [];
        var loanClone: Loan = Object.assign(new Loan(), this.loan);
        loanClone.type = loanClone.type.value;
        this.loansService.getLoanSimulation(loanClone).subscribe((res) => {
          this.loanPortions = [...res];
          this.calculateSums();
          this.dataChangeEvent.emit();
        });
      });
  }

  convertLoanPortionsValues() {
    let relatedFundId;
    if (this.data.isInvestorsLoans) relatedFundId = this.loan.beneficiary.id;
    else relatedFundId = this.loan.lender.id;
    this.loansService
      .convertLoanPortionsValues(this.loanPortions, this.loan.currency.id, relatedFundId, this.selectedCurrency)
      .subscribe((res) => {
        this.loanPortions = [...res];
        this.calculateSums();
      });
  }

  ngOnDestroy(): void {
    this.valueChangeSubject.unsubscribe();
  }

  viewLinkedReceivable(portion: LoanPortion) {
    console.log(portion);
    var portionClone: LoanPortion = Object.assign(new LoanPortion(), portion);
    portionClone.loan = { ...this.loan };
    var data: any = { portion: portionClone, loanRelated: true, isGlobal: true, loansType: this.data.loansType };
    if (portion?.receivableDto?.permissionLevel) {
      data = { ...data, isReadOnlyAccessRights: portion?.receivableDto?.permissionLevel < 3 };
    }
    this.windowService
      .openWindowDeprecated(
        AddReceivableComponent,
        data,
        this.windowConfigService.createConfig(ADD_RECEIVABLE_CONFIG, 'Edit receivable'),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          portion.receivableDto = Object.assign(new Receivable(), res);
          this.updatePortionFromItsLinkedReceivable(portion);
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Receivable had been updated successfully',
            'Success',
          );
        });
      });
  }
  updatePortionFromItsLinkedReceivable(portion) {
    if (!isNil(portion.receivableDto) && !isNil(portion.receivableDto.paymentDate)) {
      portion.repaymentDate = new Date(portion.receivableDto.paymentDate);
    }
  }

  getValuation() {
    let windowConf = { ...VALUATION_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUND.manageValuation;
    this.windowService
      .openWindowDeprecated(
        ValuationComponent,
        {
          portions: [...this.loanPortions],
          loan: { ...this.loan },
        },
        this.windowConfigService.createConfig(windowConf, 'Valuation'),
      )
      .then((editWindow) => {});
  }

  onDataChangeReceived() {
    this.loansService.getData().subscribe((data: any) => {
      if (this.loanPortions.length != 0) {
        this.loanPortions[0].repaymentDate = data;
        !isNil(this.loanPortions[0]['repaymentDate'])
          ? this.valueChangeSubject.next({
              field: 'repaymentDate',
              index: 0,
            })
          : noop();
      }
    });
  }

  changeCurrencies(event) {
    this.convertLoanPortionsValues();
  }

  isReceivableViewable(LoanPortion: LoanPortion) {
    return !(LoanPortion.receivableDto?.permissionLevel <= 1);
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }
}
