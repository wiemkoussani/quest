import { Component, OnInit, Input, Output, EventEmitter } from '@angular/core';
import { SelectItem } from 'primeng/api';
import { isUndefined, isNil } from 'lodash';
import { Financial } from 'src/app/financials/models/financial';
import { FinancialBanking } from 'src/app/financials/models/financial-banking';
import { FinancialService } from 'src/app/financials/services/financial.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-banking-financial-sector',
  templateUrl: './banking-financial-sector.component.html',
  styleUrls: ['./banking-financial-sector.component.css'],
})
export class BankingFinancialSectorComponent implements OnInit {
  @Input() financial: any;
  @Input() finalValue: number;
  @Output() notify: EventEmitter<Financial> = new EventEmitter<Financial>();
  @Output() closeWindow = new EventEmitter<boolean>();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  data: any;
  banking: boolean = false;
  classic: boolean = false;
  insurance: boolean = false;

  @Input() close: EventEmitter<any>;

  currencys: SelectItem[];
  selectedCurency: String;
  financialStatus: SelectItem[];
  selectedfinancialStatus: String;
  financialTypes: SelectItem[];
  financialType: String;

  financials: FinancialBanking;
  finalNumber: number;
  constructor(private financialService: FinancialService, private globalMessageService: GlobalMessageService) {}

  ngOnInit() {
    this.data = this.financial;
    if (this.financial.id) {
      this.financialService.getBankingFinacialByBankingId(this.financial.id).subscribe((data) => {
        this.financials = data;
      });
    } else {
      this.financials = new FinancialBanking();
      this.financials = this.data;
    }
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  public calculateReturnOnAssets() {
    this.financials.returnOnAssets = 0;
    this.financials.returnOnAssets = this.div(this.financials.profitAfterTaxes, this.financials.totalAssets);
  }

  public calculateDeposits() {
    this.financials.depositsLoans = 0;
    this.financials.depositsLoans = this.div(this.financials.profitAfterTaxes, this.financials.netEquity);
  }

  public calculateParOrNpl() {
    this.financials.parOrNpl = 0;
    this.financials.parOrNpl = this.div(this.financials.parOrNonPerformingLoans, this.financials.grossLoanPortfolio);
  }

  public calculateOtherBankingIncome() {
    let aux: number = 0;
    aux = this.div(this.financials.netInterestIncome, this.financials.netBankingIncome);
    this.financials.otherBankingIncome = 0;
    this.financials.otherBankingIncome = !isUndefined(aux) ? 1 - aux : null;
  }

  public calculateCostOfRisk() {
    this.financials.costOfRisk = 0;
    this.financials.costOfRisk = this.div(this.financials.costOfRisk, this.financials.netBankingIncome);
  }

  public calculateReturnOnEquity() {
    this.financials.returnOnEquity = 0;
    this.financials.returnOnEquity = this.div(this.financials.profitAfterTaxes, this.financials.netEquity);
  }

  public calculateCAR() {
    this.financials.car = 0;
    this.financials.car = this.div(this.financials.netEquity, this.financials.netLoanPortfolio);
  }

  public calculateCoverageRatio() {
    this.financials.coverageRatio = 0;
    this.financials.coverageRatio = this.div(this.financials.lossLoanReserve, this.financials.parOrNonPerformingLoans);
  }

  public calculateCostToIncomeRatio() {
    this.financials.costToIncomeRatio = 0;
    this.financials.costToIncomeRatio = this.div(this.financials.operatingExpense, this.financials.netBankingIncome);
  }

  public calculateAverageLendingRate() {
    this.financials.averageLendingRate = 0;
    this.financials.averageLendingRate = this.div(
      this.financials.grossInterestIncome,
      this.financials.netLoanPortfolio,
    );
  }

  public calculateAverageCostOfFunding() {
    this.financials.averageCostOfFunding = 0;
    let aux: number = 0;
    aux = this.sum(
      this.financials.internationalLoansAndLines,
      this.financials.localInstitutionalDeposits,
      this.financials.individualDepositsAndSavings,
    );
    this.financials.averageCostOfFunding = this.div(this.financials.grossInterestExpense, aux);
  }

  public calculateTechnicalAssistaneCoverage() {
    this.financials.technicalAssistanceCoverageByGrants = 0;
    let aux: number = 0;
    aux = this.sum(this.financials.grantsReceivedThroughHolding, this.financials.grantsReceivedDirectlyByCompany);
    this.financials.technicalAssistanceCoverageByGrants = this.div(aux, this.financials.totalCostOfTechnicalAssistance);
  }

  public calculateBasedOnField(field: string) {
    switch (field) {
      case 'TotalAssets':
        this.calculateReturnOnAssets();
        break;
      case 'ProfitAfterTaxes':
        this.calculateReturnOnAssets();
        this.calculateReturnOnEquity();
        this.calculateDeposits();
        break;
      case 'NetEquity':
        this.calculateReturnOnEquity();
        this.calculateDeposits();
        this.calculateCAR();
        break;
      case 'ParOrNonPerformingLoans':
        this.calculateParOrNpl();
        this.calculateCoverageRatio();
        break;
      case 'GrossLoanPortfolio':
        this.calculateParOrNpl();
        break;
      case 'NetInterestIncome':
        this.calculateOtherBankingIncome();
        break;
      case 'NetBankingIncome':
        this.calculateCostOfRisk();
        this.calculateCostToIncomeRatio();
        this.calculateOtherBankingIncome();
        break;
      case 'CostOfRisk':
        this.calculateCostOfRisk();
        break;
      case 'NetLoanPortfolio':
        this.calculateAverageLendingRate();
        this.calculateCAR();
        break;
      case 'LossLoanReserve':
        this.calculateCoverageRatio();
        break;
      case 'GrossInterestIncome':
        this.calculateAverageLendingRate();
        break;
      case 'InternationalLoansAndLines':
        this.calculateAverageCostOfFunding();
        break;
      case 'LocalInstitutionalDeposits':
        this.calculateAverageCostOfFunding();
        break;
      case 'IndividualDepositsAndSavings':
        this.calculateAverageCostOfFunding();
        break;
      case 'GrossInterestExpense':
        this.calculateAverageCostOfFunding();
        break;
      case 'GrantsReceivedThroughHolding':
        this.calculateTechnicalAssistaneCoverage();
        break;
      case 'GrantsReceivedDirectlyByCompany':
        this.calculateTechnicalAssistaneCoverage();
        break;
      case 'TotalCostOfTechnicalAssistance':
        this.calculateTechnicalAssistaneCoverage();
        break;
    }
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

  public saveFinancialBanking(dealId: number, companyId: number, generalInformations: any) {
    this.setFinancialFields(generalInformations);
    if (isUndefined(generalInformations.financialId)) {
      this.checkExistenceAndSave(dealId, companyId, generalInformations);
    } else {
      this.saveFinancial(dealId, companyId);
    }
  }
  saveFinancial(dealId, companyId) {
    if (!isNil(dealId)) {
      this.financialService.saveFinancialBankingByDeal(dealId, this.financials).subscribe((res) => {
        this.financialService.sendMessage(res);
        this.close.emit();
        this.dataChangeEvent.emit();
      });
    }
    if (!isNil(companyId)) {
      this.financialService.saveFinancialBankingByCompany(companyId, this.financials).subscribe((res) => {
        this.financialService.sendMessage(res);
        this.close.emit();
        this.dataChangeEvent.emit();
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
            this.financialService.saveFinancialBankingByDeal(dealId, this.financials).subscribe((res) => {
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
            this.financialService.saveFinancialBankingByCompany(companyId, this.financials).subscribe((res) => {
              this.financialService.sendMessage(res);
              this.close.emit();
              this.dataChangeEvent.emit();
            });
          }
        });
    }
  }
}
