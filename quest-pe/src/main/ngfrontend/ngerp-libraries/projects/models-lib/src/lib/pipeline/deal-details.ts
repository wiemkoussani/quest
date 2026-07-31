import { Parameter } from '../utils/parameter';
import { InvestmentEntity } from './investment-entity';
import { OverviewMainterms } from '../overview/overview-main-terms';
import { SubmittedForm } from '../custom-form/SubmittedForm';
import { DealDto } from '../deal/deal-dto';
import { DealSource } from '../deal/deal-source';

export class DealDetails {
  asOfDate: Date;
  asOfYear?: number;
  cashIn: boolean;
  cashInAmount: number;
  cashOut: boolean;
  cashOutAmount: number;
  coInvDescriptionApprovedTransaction: Text;
  coInvEqFcy: number;
  coInvEqLcy: number;
  coInvIcApproval: boolean;
  coInvIcApprovalDate: Date;
  coInvQuasiEqFcy: number;
  coInvQuasiEqLcy: number;
  cofund: any;
  comments: Text;
  company: any;
  confidential: boolean;
  currency: any;
  dead: boolean;
  dealLead: any;
  dealOwners: any[];
  dealStatus: string;

  anticipatedOwnership: string;

  descriptionApprovedTransaction: Text;
  documents: any[] = [];
  ebitda: number;
  eqFcy: number;
  eqLcy: number;
  firstInvestmentEntity: InvestmentEntity;
  followOnDeal: any;
  hasFollowOn: boolean;
  hotDeal: any;
  icApproval: boolean;
  icApprovalDate: Date;
  id: number;
  identifiedRisk: any;
  investmentThesis: Text;

  impactThesis: Text;

  kpis: Text;

  investmentType: any;
  loanAgr: Text;
  mainFund: any;
  countriesOfOperations: any[] = [];

  netDebt: number;
  netEquity: number;
  netIncome: number;
  onHold: boolean;
  operationType: any;
  postmoneyEval: number;
  premoneyEval: number;
  priceEarning: number;
  priceToBook: number;
  quality: any;
  quasiEqFcy: number;
  quasiEqLcy: number;
  reasonOfRejection: Text;
  requestedStatus: any;
  sales: number;
  secondInvestmentEntity: any = {};
  coInvestmentEntities :any[] = []
  seller: any;
  sellers: any[];
  shareholdersAgr: Text;
  soughtTransaction: any;
  dealSources: DealSource[];
  sourcingContext: Text;
  spv: any;
  subStatus: any;
  totalAssets: number;
  turnover: number;
  useOfFunds: any;
  inPortfolio: boolean;
  icApprovals: any[] = [];
  overviewMainTerms: OverviewMainterms = new OverviewMainterms();
  allocationCriteria: string;
  singleCountryInvest: boolean;
  investmentRange: Parameter;
  customKeyFigures: SubmittedForm;
  customValuationAtEntry: SubmittedForm;
  customDealInfo: SubmittedForm;
  customDealOverview: SubmittedForm;
  exchangeRate: number;
  multipleEbitda: number;
  companyDetails: any;
  name: string;
  statusOpportunity: string;
  constructor() {
    this.sellers = [];
    this.dealSources = [];
    this.firstInvestmentEntity = new InvestmentEntity();
  }

  toDealDto() {
    let deal = new DealDto();
    deal.confidential = this.confidential;
    deal.dealLead = this.dealLead;
    deal.dealOwners = this.dealOwners;
    deal.id = this.id;
    deal.investmentType = this.investmentType;
    deal.investments.firstInvestment = this.firstInvestmentEntity;
    deal.investments.secondInvestment = this.secondInvestmentEntity;
    deal.currency = this.currency;
    deal.subStatus = this.subStatus;
    deal.exchangeRate = this.exchangeRate;
    return deal;
  }
}
