import { CoInvestor } from './co-investor';
export class Deal {
  id: number;
  investmentType: string;
  dealSize: number;
  investingEntity: string;
  operationType: string;
  soughtTrans: string;
  initialInvestment: string;
  currency: string;
  closingProb: string;
  dealQuality: string;
  useofFunds: string;
  investmentThesis: string;
  icApproval: boolean;
  eqFcy: number;
  eqLcy: number;
  quasiEqFcy: number;
  quasiEqLcy: number;
  icDescription: string;
  icDate: Date;
  CoInvIcApproval: boolean;
  CoInvEqFcy: number;
  CoInvEqLcy: number;
  CoInvQuasiEqFcy: number;
  CoInvQuasiEqLcy: number;
  CoInvIcDescription: string;
  CoInvIcDate: Date;
  sourceName: string;
  sourceType: string;
  sourcingContext: string;
  seller: string;
  multipleEbitda: number;
  priceEarning: number;
  priceToBook: number;
  sourcing: string = '';
  monitoring: string = '';
  dueDiligence: string = '';
  boardReps: string = '';
  execution: string = '';
  exit: string = '';
  CoInvestors: CoInvestor[];
  investmentDealMemebers: any;
  investmentDealTeamRoles: any[] = [];
  investmentDealTeamMembers: any = [];
  constructor() {}

  convertToDeal(entity: any) {
    this.id = entity.id;
    this.investmentType = entity.investmentType;
    if (entity.firstInvestmentEntity != null) {
      this.dealSize = entity.firstInvestmentEntity.investmentSize;
      this.investingEntity = entity.firstInvestmentEntity.investmentEntity.name;
    }
    if (entity.operationType != null) {
      this.operationType = entity.operationType.value;
    }
    this.soughtTrans = entity.soughtTransaction;
    if (entity.currency != null) {
      this.currency = entity.currency.name;
    }
    if (entity.quality != null) {
      this.dealQuality = entity.quality.value;
    }
    this.useofFunds = entity.useOfFunds;
    this.investmentThesis = entity.investmentThesis;
    this.icApproval = entity.icApproval;
    this.eqFcy = entity.eqFcy;
    this.quasiEqFcy = entity.quasiEqFcy;
    this.eqLcy = entity.eqLcy;
    this.quasiEqLcy = entity.quasiEqLcy;
    this.icDescription = entity.descriptionApprovedTransaction;
    this.icDate = entity.icApprovalDate;
    this.CoInvIcApproval = entity.coInvIcApproval;
    this.CoInvEqFcy = entity.coInvEqFcy;
    this.CoInvEqLcy = entity.coInvEqLcy;
    this.CoInvQuasiEqFcy = entity.coInvQuasiEqFcy;
    this.CoInvQuasiEqLcy = entity.coInvQuasiEqLcy;
    this.CoInvIcDescription = entity.coInvDescriptionApprovedTransaction;
    this.CoInvIcDate = entity.coInvIcApprovalDate;
    this.sourceName = entity.sourceName;
    if (entity.sourceType != null) {
      this.sourceType = entity.sourceType.value;
    }
    this.sourcingContext = entity.sourcingContext;
    if (entity.seller != null) {
      this.seller = entity.seller.name;
    }
    this.multipleEbitda = entity.multipleEbitda;
    this.priceEarning = entity.priceEarning;
    this.priceToBook = entity.priceToBook;
  }
}
