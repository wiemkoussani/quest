import { Loan } from 'src/app/loans/models/loan';
import { LoanPortion } from 'src/app/loans/models/loan-portion';
import { MultiCurrencyAmount } from './multi-currency-amount';
import { InstrumentDetails } from 'src/app/instruments/models/instrument-details';
import { CashflowFieldValues } from './CashflowFieldValues';

export class Cashflow {
  id: number;
  amountInFcy: number;
  amountInLcy: number;
  averageCostPricePerShare: number;
  balanceLoan: number;
  cessionDate: number;
  company: any;
  date: Date;
  desciption: Text;
  documents: any[];
  ebitdaMultiple: number;
  exchangeRate: number;
  exitType: any;
  fund: any;
  nominalValue: number;
  numberOfCB: number;
  numberOfShares: number;
  partCedeeDebt: number;
  partCedeeEquity: number;
  partNonCedeeDebt: number;
  partNonCedeeEquity: number;
  partialExitCashflow: number;
  per: number;
  postMoneyValuation: number;
  preMoneyValuation: number;
  pricePerCB: number;
  pricePerShare: number;
  priceToBook: number;
  stockAction: number;
  temporary: boolean;
  duplicate: boolean;
  transactionNature: any;
  unrealizadCashflow: number;
  valuationMethod: any;
  docs: string;
  currency: any;
  multipleSales: number;
  yearOfReference: any;
  amountInvestedInSPV: number;
  loan: Loan;
  selectedLoanPortion: LoanPortion;
  cashflowStage: any;
  sharePremium: number;
  options: any;
  realized: number;
  permissionLevel: number;
  instrument: InstrumentDetails;
  enableAutoConversion: boolean = true;
  calculationMethod: string;
  totalValueOfSharesExitedPerceivedAtTotalValuePerShare: MultiCurrencyAmount;
  cashflowFieldValues: CashflowFieldValues[];
  investmentScope: string;
  subFund: any;
  committeeMeeting: any;
  forexRateICToFC: number;
  forexRateICToCC: number;


  constructor() {
    this.amountInFcy = 0;
    this.amountInLcy = 0;
    this.averageCostPricePerShare = 0;
    this.balanceLoan = 0;
    this.cessionDate = 0;
    this.ebitdaMultiple = 0;
    this.exchangeRate = 0;
    this.nominalValue = 0;
    this.numberOfCB = 0;
    this.numberOfShares = 0;
    this.partCedeeDebt = 0;
    this.partCedeeEquity = 0;
    this.partNonCedeeDebt = 0;
    this.partNonCedeeEquity = 0;
    this.partialExitCashflow = 0;
    this.per = 0;
    this.postMoneyValuation = 0;
    this.preMoneyValuation = 0;
    this.pricePerCB = 0;
    this.pricePerShare = 0;
    this.priceToBook = 0;
    this.stockAction = 0;
    this.unrealizadCashflow = 0;
    this.currency = null;
    this.multipleSales = 0;
    this.amountInvestedInSPV = 0;
    this.sharePremium = 0;
    this.realized = 0;
    this.permissionLevel = 0;
    this.temporary = false;
    this.duplicate = false;
    this.calculationMethod = null;
    this.investmentScope = null;
    this.subFund = null;
    this.committeeMeeting = null;
    this.documents = [];
    this.company = null;
    this.date = null;
    this.desciption = null;
    this.exitType = null;
    this.fund = null;
    this.yearOfReference = null;
    this.loan = null;
    this.selectedLoanPortion = null;
    this.cashflowStage = null;
    this.options = null;
    this.transactionNature = null;
    this.valuationMethod = null;
    this.docs = null;
    this.instrument = null;
    this.enableAutoConversion = true;
    this.totalValueOfSharesExitedPerceivedAtTotalValuePerShare = new MultiCurrencyAmount();
    this.cashflowFieldValues = [];
    this.forexRateICToCC = 0;
    this.forexRateICToFC = 0;

  }

  public convertTo(cashflow: Cashflow) {
    this.id = cashflow.id;
    this.amountInFcy = cashflow.amountInFcy;
    this.amountInLcy = cashflow.amountInLcy;
    this.realized = cashflow.realized;
    this.amountInvestedInSPV = cashflow.amountInvestedInSPV;
    this.averageCostPricePerShare =
      cashflow.averageCostPricePerShare != undefined ? cashflow.averageCostPricePerShare : 0;
    this.balanceLoan = cashflow.balanceLoan != undefined ? cashflow.balanceLoan : 0;
    this.cessionDate = cashflow.cessionDate != undefined ? cashflow.cessionDate : 0;
    this.company = cashflow.company;
    this.date = cashflow.date != undefined ? cashflow.date : null;
    this.desciption = cashflow.desciption;
    this.documents = cashflow.documents;
    this.ebitdaMultiple = cashflow.ebitdaMultiple != undefined ? cashflow.ebitdaMultiple : 0;
    this.exchangeRate = cashflow.exchangeRate != undefined ? cashflow.exchangeRate : 0;
    this.exitType = cashflow.exitType;
    this.fund = cashflow.fund;
    this.nominalValue = cashflow.nominalValue != undefined ? cashflow.nominalValue : 0;
    this.numberOfCB = cashflow.numberOfCB != undefined ? cashflow.numberOfCB : 0;
    this.numberOfShares = cashflow.numberOfShares != undefined ? cashflow.numberOfShares : 0;
    this.per = cashflow.per != undefined ? cashflow.per : 0;
    this.postMoneyValuation = cashflow.postMoneyValuation != undefined ? cashflow.postMoneyValuation : 0;
    this.preMoneyValuation = cashflow.preMoneyValuation != undefined ? cashflow.preMoneyValuation : 0;
    this.pricePerCB = cashflow.pricePerCB != undefined ? cashflow.pricePerCB : 0;
    this.pricePerShare = cashflow.pricePerShare != undefined ? cashflow.pricePerShare : 0;
    this.priceToBook = cashflow.priceToBook != undefined ? cashflow.priceToBook : 0;
    this.transactionNature = cashflow.transactionNature;
    this.valuationMethod = cashflow.valuationMethod;
    this.currency = cashflow.currency;
    this.multipleSales = cashflow.multipleSales;
    this.yearOfReference = cashflow.yearOfReference;
    this.selectedLoanPortion = cashflow.selectedLoanPortion;
    this.loan = cashflow.loan;
    this.cashflowStage = cashflow.cashflowStage;
    this.sharePremium = cashflow.sharePremium;
    this.options = cashflow.options;
    this.permissionLevel = cashflow.permissionLevel;
    this.temporary = cashflow.temporary;
    this.duplicate = cashflow.duplicate;
    this.instrument = cashflow.instrument;
    this.enableAutoConversion = cashflow.enableAutoConversion;
    this.totalValueOfSharesExitedPerceivedAtTotalValuePerShare =
      cashflow.totalValueOfSharesExitedPerceivedAtTotalValuePerShare;
    this.cashflowFieldValues = cashflow.cashflowFieldValues;
    this.subFund = cashflow.subFund;
    this.investmentScope = cashflow.investmentScope;
    this.committeeMeeting = cashflow.committeeMeeting;
    this.forexRateICToCC = cashflow.forexRateICToCC;
    this.forexRateICToFC = cashflow.forexRateICToFC;

  }

  public generateDocumentDisplayField() {
    this.docs = '';
    this.documents.map((doc) => {
      this.docs += this.documents.indexOf(doc) == 0 ? doc.name : `,${doc.name}`;
    });
  }
}
