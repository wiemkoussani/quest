import { Component, OnInit, Input, EventEmitter, Output } from '@angular/core';
import { SelectItem } from 'primeng/api';
import { isUndefined, isNil } from 'lodash';
import { Financial } from 'src/app/financials/models/financial';
import { FinancialClassic } from 'src/app/financials/models/financial-classic';
import { FinancialService } from 'src/app/financials/services/financial.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-classic-financial-sector',
  templateUrl: './classic-financial-sector.component.html',
  styleUrls: ['./classic-financial-sector.component.css'],
})
export class ClassicFinancialSectorComponent implements OnInit {
  @Input() financial: any;
  @Input() finalValue: number;
  @Input() close: EventEmitter<any>;
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  data: Financial;
  banking: boolean = false;
  classic: boolean = false;
  insurance: boolean = false;

  currencys: SelectItem[];
  selectedCurency: String;
  financialStatus: SelectItem[];
  financialTypes: SelectItem[];
  financialType: String;
  selectedFinancialSector: String;
  financials: FinancialClassic;
  finalNumber: number;
  constructor(private financialService: FinancialService, private globalMessageService: GlobalMessageService) {}

  ngOnInit() {
    this.data = this.financial;
    if (this.financial.id) {
      this.financialService.getClassicFinacialByClassicId(this.financial.id).subscribe((data) => {
        this.financials = data;
      });
    } else {
      this.financials = new FinancialClassic();
    }
  }

  public calculateNonCurrentAssets() {
    this.financials.totalNonCurrentAssets = 0;
    this.financials.totalNonCurrentAssets = this.sum(
      this.financials.fixedAssets,
      this.financials.tangibleAssets,
      this.financials.otherNonCurrentAssets,
      this.financials.intangibleAssets,
      this.financials.financialAssets,
    );
  }

  public calculateTotalAssets() {
    this.financials.totalAssets = 0;
    this.financials.totalAssets = this.sum(
      this.financials.totalNonCurrentAssets,
      this.financials.stocks,
      this.financials.otherCurrentAssets,
      this.financials.receivables,
      this.financials.cashEquivalents,
    );
  }

  public calculateTotalShareholdersFunds() {
    this.financials.totalShareholdersFunds = 0;
    this.financials.totalShareholdersFunds = this.sum(
      this.financials.shareCapital,
      this.financials.incomeSurplus,
      this.financials.reserves,
      this.financials.netIncomeOfThePeriod,
    );
  }

  public calculateTotalLiablities() {
    this.financials.totalLiabilities = 0;
    this.financials.totalLiabilities = this.sum(
      this.financials.longTermLoans,
      this.financials.suppliers,
      this.financials.otherCurrentLiabilities,
      this.financials.overdraftAndShortTermLoans,
      this.financials.provisions,
    );
  }

  public calculateTotalShareholdersFundsLiabilities() {
    this.financials.totalShareholdersFundsLiabilities = 0;
    this.financials.totalShareholdersFundsLiabilities = this.sum(
      this.financials.totalLiabilities,
      this.financials.totalShareholdersFunds,
    );
  }

  public calculateGrossMargin() {
    this.financials.grossMargin = 0;
    this.financials.grossMargin = this.sum(
      this.financials.revenues,
      this.financials.costOfGoods,
      this.financials.changesInInventories,
    );
  }

  public calculateEbitda() {
    this.financials.ebitda = 0;
    this.financials.ebitda = this.sum(
      this.financials.revenues,
      this.financials.costOfGoods,
      this.financials.changesInInventories,
    );
    this.financials.ebitda -= !isUndefined(this.financials.salaries) ? this.financials.salaries : 0;
    this.financials.ebitda -= !isUndefined(this.financials.otherOperationExpenses)
      ? this.financials.otherOperationExpenses
      : 0;
  }

  public calculateEbit() {
    this.financials.ebit = 0;
    this.financials.ebit = this.sum(
      this.financials.revenues,
      this.financials.costOfGoods,
      this.financials.changesInInventories,
    );
    this.financials.ebit -= !isUndefined(this.financials.salaries) ? this.financials.salaries : 0;
    this.financials.ebit -= !isUndefined(this.financials.otherOperationExpenses)
      ? this.financials.otherOperationExpenses
      : 0;
    this.financials.ebit -= !isUndefined(this.financials.depreciationAndAmortizationCost)
      ? this.financials.depreciationAndAmortizationCost
      : 0;
  }

  public calculateProfitBeforeTaxes() {
    this.financials.profitBeforeTaxes = 0;
    this.financials.profitBeforeTaxes = this.sum(
      this.financials.revenues,
      this.financials.costOfGoods,
      this.financials.changesInInventories,
      this.financials.financialIncome,
      this.financials.ordinaryGains,
    );
    this.financials.profitBeforeTaxes -= !isUndefined(this.financials.salaries) ? this.financials.salaries : 0;
    this.financials.profitBeforeTaxes -= !isUndefined(this.financials.otherOperationExpenses)
      ? this.financials.otherOperationExpenses
      : 0;
    this.financials.profitBeforeTaxes -= !isUndefined(this.financials.depreciationAndAmortizationCost)
      ? this.financials.depreciationAndAmortizationCost
      : 0;
    this.financials.profitBeforeTaxes -= !isUndefined(this.financials.financialCosts)
      ? this.financials.financialCosts
      : 0;
    this.financials.profitBeforeTaxes -= !isUndefined(this.financials.ordinaryLosses)
      ? this.financials.ordinaryLosses
      : 0;
  }

  public calculateProfitOfTheYear() {
    this.financials.profitOfTheYear = 0;
    this.financials.profitOfTheYear = this.sum(
      this.financials.revenues,
      this.financials.costOfGoods,
      this.financials.changesInInventories,
      this.financials.financialIncome,
      this.financials.ordinaryGains,
    );
    this.financials.profitOfTheYear -= !isUndefined(this.financials.salaries) ? this.financials.salaries : 0;
    this.financials.profitOfTheYear -= !isUndefined(this.financials.otherOperationExpenses)
      ? this.financials.otherOperationExpenses
      : 0;
    this.financials.profitOfTheYear -= !isUndefined(this.financials.depreciationAndAmortizationCost)
      ? this.financials.depreciationAndAmortizationCost
      : 0;
    this.financials.profitOfTheYear -= !isUndefined(this.financials.financialCosts)
      ? this.financials.financialCosts
      : 0;
    this.financials.profitOfTheYear -= !isUndefined(this.financials.ordinaryLosses)
      ? this.financials.ordinaryLosses
      : 0;
    this.financials.profitOfTheYear -= !isUndefined(this.financials.taxes) ? this.financials.taxes : 0;
  }

  public calculateProfitOfTheYearAfterInterest() {
    this.financials.profitOfTheYearAfterInterests = 0;
    this.financials.profitOfTheYearAfterInterests = this.sum(
      this.financials.revenues,
      this.financials.costOfGoods,
      this.financials.changesInInventories,
      this.financials.financialIncome,
      this.financials.ordinaryGains,
    );
    this.financials.profitOfTheYearAfterInterests -= !isUndefined(this.financials.salaries)
      ? this.financials.salaries
      : 0;
    this.financials.profitOfTheYearAfterInterests -= !isUndefined(this.financials.otherOperationExpenses)
      ? this.financials.otherOperationExpenses
      : 0;
    this.financials.profitOfTheYearAfterInterests -= !isUndefined(this.financials.depreciationAndAmortizationCost)
      ? this.financials.depreciationAndAmortizationCost
      : 0;
    this.financials.profitOfTheYearAfterInterests -= !isUndefined(this.financials.financialCosts)
      ? this.financials.financialCosts
      : 0;
    this.financials.profitOfTheYearAfterInterests -= !isUndefined(this.financials.ordinaryLosses)
      ? this.financials.ordinaryLosses
      : 0;
    this.financials.profitOfTheYearAfterInterests -= !isUndefined(this.financials.taxes) ? this.financials.taxes : 0;
    this.financials.profitOfTheYearAfterInterests -= !isUndefined(this.financials.minorityInterests)
      ? this.financials.minorityInterests
      : 0;
  }

  public calculateGrossProfitMargin() {
    this.financials.grossProfitMargin = 0;
    this.financials.grossProfitMargin = this.div(
      this.sum(this.financials.revenues, this.financials.costOfGoods, this.financials.changesInInventories),
      this.financials.revenues,
    );
  }

  public calculateProfitMargin() {
    this.financials.profitMargin = 0;
    let aux: number = 0;
    aux = this.sum(
      this.financials.revenues,
      this.financials.costOfGoods,
      this.financials.changesInInventories,
      this.financials.financialIncome,
      this.financials.ordinaryGains,
    );
    aux -= !isUndefined(this.financials.salaries) ? this.financials.salaries : 0;
    aux -= !isUndefined(this.financials.otherOperationExpenses) ? this.financials.otherOperationExpenses : 0;
    aux -= !isUndefined(this.financials.depreciationAndAmortizationCost)
      ? this.financials.depreciationAndAmortizationCost
      : 0;
    aux -= !isUndefined(this.financials.financialCosts) ? this.financials.financialCosts : 0;
    aux -= !isUndefined(this.financials.ordinaryLosses) ? this.financials.ordinaryLosses : 0;
    aux -= !isUndefined(this.financials.taxes) ? this.financials.taxes : 0;
    this.financials.profitMargin = this.div(aux, this.financials.revenues);
  }

  public calculateReturnEquity() {
    this.financials.returnOnEquity = 0;
    let aux: number = 0;
    aux = this.sum(
      this.financials.revenues,
      this.financials.costOfGoods,
      this.financials.changesInInventories,
      this.financials.financialIncome,
      this.financials.ordinaryGains,
    );
    aux -= !isUndefined(this.financials.salaries) ? this.financials.salaries : 0;
    aux -= !isUndefined(this.financials.otherOperationExpenses) ? this.financials.otherOperationExpenses : 0;
    aux -= !isUndefined(this.financials.depreciationAndAmortizationCost)
      ? this.financials.depreciationAndAmortizationCost
      : 0;
    aux -= !isUndefined(this.financials.financialCosts) ? this.financials.financialCosts : 0;
    aux -= !isUndefined(this.financials.ordinaryLosses) ? this.financials.ordinaryLosses : 0;
    aux -= !isUndefined(this.financials.taxes) ? this.financials.taxes : 0;
    this.financials.returnOnEquity = this.div(aux, this.financials.totalShareholdersFunds);
  }

  public calculateReturnAssets() {
    this.financials.returnOnAssets = 0;
    let aux: number = 0;
    aux = this.sum(
      this.financials.revenues,
      this.financials.costOfGoods,
      this.financials.changesInInventories,
      this.financials.financialIncome,
      this.financials.ordinaryGains,
    );
    aux -= !isUndefined(this.financials.salaries) ? this.financials.salaries : 0;
    aux -= !isUndefined(this.financials.otherOperationExpenses) ? this.financials.otherOperationExpenses : 0;
    aux -= !isUndefined(this.financials.depreciationAndAmortizationCost)
      ? this.financials.depreciationAndAmortizationCost
      : 0;
    aux -= !isUndefined(this.financials.financialCosts) ? this.financials.financialCosts : 0;
    aux -= !isUndefined(this.financials.ordinaryLosses) ? this.financials.ordinaryLosses : 0;
    aux -= !isUndefined(this.financials.taxes) ? this.financials.taxes : 0;
    this.financials.returnOnAssets = this.div(
      aux,
      this.sum(
        this.financials.totalNonCurrentAssets,
        this.financials.stocks,
        this.financials.otherCurrentAssets,
        this.financials.cashEquivalents,
        this.financials.receivables,
      ),
    );
  }

  public calculateEbitdaMargin() {
    let aux: number = 0;
    aux = this.sum(this.financials.revenues, this.financials.costOfGoods, this.financials.changesInInventories);
    aux -= !isUndefined(this.financials.salaries) ? this.financials.salaries : 0;
    aux -= !isUndefined(this.financials.otherOperationExpenses) ? this.financials.otherOperationExpenses : 0;
    this.financials.ebitdaMargin = 0;
    this.financials.ebitdaMargin = this.div(aux, this.financials.revenues);
  }

  public calculateWorkingCapital() {
    this.financials.workingCapital = 0;
    this.financials.workingCapital = this.sum(
      this.financials.longTermLoans,
      this.financials.provisions,
      this.financials.totalShareholdersFunds,
    );
    this.financials.workingCapital -= !isUndefined(this.financials.totalNonCurrentAssets)
      ? this.financials.totalNonCurrentAssets
      : 0;
  }

  public calculateTreasury() {
    this.financials.treasury = 0;
    let firstNumber: number = this.sum(
      this.financials.longTermLoans,
      this.financials.provisions,
      this.financials.totalShareholdersFunds,
    );
    firstNumber -= !isUndefined(this.financials.totalNonCurrentAssets) ? this.financials.totalNonCurrentAssets : 0;
    let secondNumber: number = this.sum(
      this.financials.stocks,
      this.financials.receivables,
      this.financials.otherCurrentAssets,
    );
    secondNumber -= !isUndefined(this.financials.suppliers) ? this.financials.suppliers : 0;
    secondNumber -= !isUndefined(this.financials.otherCurrentLiabilities) ? this.financials.otherCurrentLiabilities : 0;
    this.financials.treasury = firstNumber - secondNumber;
  }

  public calculateNetEquityFund() {
    this.financials.netEquityFunds = 0;
    this.financials.netEquityFunds = this.sum(this.financials.totalShareholdersFunds);
    this.financials.netEquityFunds -= !isUndefined(this.financials.nonControllingInterests)
      ? this.financials.nonControllingInterests
      : 0;
    this.financials.netEquityFunds -= !isUndefined(this.financials.otherNonCurrentAssets)
      ? this.financials.otherNonCurrentAssets
      : 0;
  }

  public calculateWorkingCapitalNeeds() {
    this.financials.workingCapitalNeeds = 0;
    this.financials.workingCapitalNeeds = this.sum(
      this.financials.stocks,
      this.financials.receivables,
      this.financials.otherCurrentAssets,
    );
    this.financials.workingCapitalNeeds -= !isUndefined(this.financials.suppliers) ? this.financials.suppliers : 0;
    this.financials.workingCapitalNeeds -= !isUndefined(this.financials.otherCurrentLiabilities)
      ? this.financials.otherCurrentLiabilities
      : 0;
  }

  public calculateTreasuryCashEq() {
    this.financials.treasuryCashEq = 0;
    this.financials.treasuryCashEq = this.sum(this.financials.cashEquivalents);
    this.financials.treasuryCashEq -= !isUndefined(this.financials.overdraftAndShortTermLoans)
      ? this.financials.overdraftAndShortTermLoans
      : 0;
  }

  public calculateNebtDebt() {
    this.financials.netDebt = 0;
    this.financials.netDebt = this.sum(this.financials.longTermLoans, this.financials.overdraftAndShortTermLoans);
    this.financials.netDebt -= !isUndefined(this.financials.cashEquivalents) ? this.financials.cashEquivalents : 0;
  }

  public calculateDebtEquityRatio() {
    this.financials.debtToEquityRatio = 0;
    this.financials.debtToEquityRatio = this.div(this.financials.netDebt, this.financials.netEquityFunds);
  }

  public calculateNetDebtEbitda() {
    this.financials.netDebtEbitda = 0;
    this.financials.netDebtEbitda = this.div(this.financials.netDebt, this.financials.ebitda);
  }

  public sum(...args: number[]) {
    let res = 0;
    args.forEach((element) => {
      res += !isUndefined(element) ? Number(element) : 0;
    });
    return res;
  }

  public div(a: number, b: number) {
    if (!isNaN(b) && !isNaN(a) && b != 0) return a / b;
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  public saveFinancialClassic(dealId: number, companyId: number, generalInformations: any) {
    this.setFinancialFields(generalInformations);
    if (isUndefined(generalInformations.financialId)) {
      this.checkExistenceAndSave(dealId, companyId, generalInformations);
    } else {
      this.saveFinancial(dealId, companyId);
    }
  }
  checkExistenceAndSave(dealId, companyId, generalInformations) {
    if (!isNil(dealId)) {
      this.financialService
        .checkFinancialExistence(dealId, generalInformations.financialType.id, generalInformations.year.value)
        .subscribe((res) => {
          if (res['result'] == true) {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Financial already exists',
              'Error',
            );
          } else {
            this.financialService.saveFinancialClassicByDeal(dealId, this.financials).subscribe((res) => {
              this.financialService.sendMessage(res);
              this.close.emit();
              this.dataChangeEvent.emit();
            });
          }
        });
    } else {
      this.financialService
        .checkFinancialExistenceByCompany(
          companyId,
          generalInformations.financialType.id,
          generalInformations.year.value,
        )
        .subscribe((res) => {
          if (res['result'] == true) {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Financial already exists',
              'Error',
            );
          } else {
            this.financialService.saveFinancialClassicByCompany(companyId, this.financials).subscribe((res) => {
              this.financialService.sendMessage(res);
              this.close.emit();
              this.dataChangeEvent.emit();
            });
          }
        });
    }
  }
  setFinancialFields(generalInformations) {
    this.financials.id = generalInformations.financialId;
    this.financials.financialSector = generalInformations.financialSector;
    this.financials.company = this.data.company;
    this.financials.consolidated = generalInformations.consolidated;
    this.financials.currency = generalInformations.currency;
    this.financials.entryOrExit = generalInformations.entryOrExit;
    this.financials.financialStatus = generalInformations.financialStatus;
    this.financials.financialType = generalInformations.financialType;
    this.financials.year = generalInformations.year.value;
    this.financials.comment = generalInformations.comment;
    this.financials.documents = generalInformations.documents;
  }
  saveFinancial(dealId, companyId) {
    if (!isNil(dealId)) {
      this.financialService.saveFinancialClassicByDeal(dealId, this.financials).subscribe((res) => {
        this.financialService.sendMessage(res);
        this.close.emit();
        this.dataChangeEvent.emit();
      });
    }
    if (!isNil(companyId)) {
      this.financialService.saveFinancialClassicByCompany(companyId, this.financials).subscribe((res) => {
        this.financialService.sendMessage(res);
        this.close.emit();
        this.dataChangeEvent.emit();
      });
    }
  }
  public calculateBasedOnField(field: string) {
    switch (field) {
      case 'FixedAssets':
        this.calculateNonCurrentAssets();
        this.calculateTotalAssets();
        break;
      case 'TangibleAssets':
        this.calculateNonCurrentAssets();
        this.calculateTotalAssets();
        break;
      case 'OtherNonCurrentAssets':
        this.calculateNonCurrentAssets();
        this.calculateTotalAssets();
        this.calculateNetEquityFund();
        this.calculateDebtEquityRatio();
        break;
      case 'TotalNonCurrentAssets':
        this.calculateTotalAssets();
        this.calculateReturnAssets();
        this.calculateWorkingCapital();
        this.calculateTreasury();
        break;
      case 'IntangibleAssets':
        this.calculateNonCurrentAssets();
        this.calculateTotalAssets();
        break;
      case 'FinancialAsset':
        this.calculateNonCurrentAssets();
        this.calculateTotalAssets();
        break;
      case 'Stocks':
        this.calculateTotalAssets();
        this.calculateReturnAssets();
        this.calculateTreasury();
        this.calculateWorkingCapitalNeeds();
        break;
      case 'OtherCurrentAssets':
        this.calculateTotalAssets();
        this.calculateReturnAssets();
        this.calculateTreasury();
        this.calculateWorkingCapitalNeeds();
        break;
      case 'Receivables':
        this.calculateTotalAssets();
        this.calculateReturnAssets();
        this.calculateTreasury();
        this.calculateWorkingCapitalNeeds();
        break;
      case 'CashEquivalent':
        this.calculateNonCurrentAssets();
        this.calculateTotalAssets();
        this.calculateReturnAssets();
        this.calculateTreasuryCashEq();
        this.calculateNebtDebt();
        this.calculateDebtEquityRatio();
        this.calculateNetDebtEbitda();
        break;
      case 'ShareCapital':
        this.calculateTotalShareholdersFunds();
        this.calculateTotalShareholdersFundsLiabilities();
        break;
      case 'IncomeSurplus':
        this.calculateTotalShareholdersFunds();
        this.calculateTotalShareholdersFundsLiabilities();
        break;
      case 'TotalShareholdersFunds':
        this.calculateTotalShareholdersFundsLiabilities();
        this.calculateReturnEquity();
        this.calculateWorkingCapital();
        this.calculateTreasury();
        this.calculateNetEquityFund();
        this.calculateDebtEquityRatio();
        break;
      case 'Reserves':
        this.calculateTotalShareholdersFunds();
        this.calculateTotalShareholdersFundsLiabilities();
        break;
      case 'NetIncomeOfPeriode':
        this.calculateTotalShareholdersFunds();
        this.calculateTotalShareholdersFundsLiabilities();
        break;
      case 'NonControllingInterests':
        this.calculateNetEquityFund();
        this.calculateDebtEquityRatio();
        break;
      case 'LongTermLoans':
        this.calculateTotalLiablities();
        this.calculateTotalShareholdersFundsLiabilities();
        this.calculateWorkingCapital();
        this.calculateTreasury();
        this.calculateNebtDebt();
        this.calculateDebtEquityRatio();
        this.calculateNetDebtEbitda();
        break;
      case 'Suppliers':
        this.calculateTotalLiablities();
        this.calculateTotalShareholdersFundsLiabilities();
        this.calculateTreasury();
        this.calculateWorkingCapitalNeeds();
        break;
      case 'OtherCurrentLiabilities':
        this.calculateTotalLiablities();
        this.calculateTotalShareholdersFundsLiabilities();
        this.calculateTreasury();
        this.calculateWorkingCapitalNeeds();
        break;
      case 'Provision':
        this.calculateTotalLiablities();
        this.calculateTotalShareholdersFundsLiabilities();
        this.calculateWorkingCapital();
        this.calculateTreasury();
        break;
      case 'OverdraftAndShortTermLoans':
        this.calculateTotalLiablities();
        this.calculateTotalShareholdersFundsLiabilities();
        this.calculateTreasuryCashEq();
        this.calculateNebtDebt();
        this.calculateDebtEquityRatio();
        this.calculateNetDebtEbitda();
        break;
      case 'TotalLiabilities':
        this.calculateTotalShareholdersFundsLiabilities();
        break;
      case 'Revenues':
        this.calculateGrossMargin();
        this.calculateEbitda();
        this.calculateEbit();
        this.calculateProfitBeforeTaxes();
        this.calculateProfitOfTheYear();
        this.calculateProfitOfTheYearAfterInterest();
        this.calculateGrossProfitMargin();
        this.calculateProfitMargin();
        this.calculateReturnEquity();
        this.calculateReturnAssets();
        this.calculateEbitdaMargin();
        break;
      case 'ChangesInInventories':
        this.calculateGrossMargin();
        this.calculateEbitda();
        this.calculateEbit();
        this.calculateProfitBeforeTaxes();
        this.calculateProfitOfTheYear();
        this.calculateProfitOfTheYearAfterInterest();
        this.calculateGrossProfitMargin();
        this.calculateProfitMargin();
        this.calculateReturnEquity();
        this.calculateReturnAssets();
        this.calculateEbitdaMargin();
        break;
      case 'Salaries':
        this.calculateEbitda();
        this.calculateEbit();
        this.calculateProfitBeforeTaxes();
        this.calculateProfitOfTheYear();
        this.calculateProfitOfTheYearAfterInterest();
        this.calculateProfitMargin();
        this.calculateReturnEquity();
        this.calculateReturnAssets();
        this.calculateEbitdaMargin();
        break;
      case 'EBITDA':
        this.calculateNetDebtEbitda();
        break;
      case 'FinanceIncome':
        this.calculateProfitBeforeTaxes();
        this.calculateProfitOfTheYear();
        this.calculateProfitOfTheYearAfterInterest();
        this.calculateProfitMargin();
        this.calculateReturnEquity();
        this.calculateReturnAssets();
        break;
      case 'OrdinaryGains':
        this.calculateProfitBeforeTaxes();
        this.calculateProfitOfTheYear();
        this.calculateProfitOfTheYearAfterInterest();
        this.calculateProfitMargin();
        this.calculateReturnEquity();
        this.calculateReturnAssets();
        break;
      case 'Taxes':
        this.calculateProfitOfTheYear();
        this.calculateProfitOfTheYearAfterInterest();
        this.calculateProfitMargin();
        this.calculateReturnEquity();
        this.calculateReturnAssets();
        break;
      case 'MinorityInterests':
        this.calculateProfitOfTheYearAfterInterest();
        break;
      case 'CostOfGoodsSold':
        this.calculateGrossMargin();
        this.calculateEbitda();
        this.calculateEbit();
        this.calculateProfitBeforeTaxes();
        this.calculateProfitOfTheYear();
        this.calculateProfitOfTheYearAfterInterest();
        this.calculateGrossProfitMargin();
        this.calculateProfitMargin();
        this.calculateReturnEquity();
        this.calculateReturnAssets();
        this.calculateEbitdaMargin();
        break;
      case 'OtherOperatingExpenses':
        this.calculateEbitda();
        this.calculateEbit();
        this.calculateProfitBeforeTaxes();
        this.calculateProfitOfTheYear();
        this.calculateProfitOfTheYearAfterInterest();
        this.calculateProfitMargin();
        this.calculateReturnEquity();
        this.calculateReturnAssets();
        this.calculateEbitdaMargin();
        break;
      case 'DepreciationAmortisationCost':
        this.calculateEbit();
        this.calculateProfitBeforeTaxes();
        this.calculateProfitOfTheYear();
        this.calculateProfitOfTheYearAfterInterest();
        this.calculateProfitMargin();
        this.calculateReturnEquity();
        this.calculateReturnAssets();
        break;
      case 'FinancialCosts':
        this.calculateProfitBeforeTaxes();
        this.calculateProfitOfTheYear();
        this.calculateProfitOfTheYearAfterInterest();
        this.calculateProfitMargin();
        this.calculateReturnEquity();
        this.calculateReturnAssets();
        break;
      case 'OrdinaryLosses':
        this.calculateProfitBeforeTaxes();
        this.calculateProfitOfTheYear();
        this.calculateProfitOfTheYearAfterInterest();
        this.calculateProfitMargin();
        this.calculateReturnEquity();
        this.calculateReturnAssets();
        break;
      default:
        break;
    }
  }
}
