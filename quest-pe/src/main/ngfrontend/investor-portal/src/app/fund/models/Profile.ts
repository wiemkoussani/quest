//import { st } from "@angular/core/src/render2";

export class Profile {
  /* ------ Main Info ------ */

  id: number;
  FundFullName: string;
  FundShortName: string;
  TotalCommitment: number;
  Region: any[];
  FundJuridiction: string;
  LegalForm: string;
  IncorporationNumber: string;
  LegalRepresentative: any[];
  MgtCompany: any[];
  FundType: string;
  FundStatus: string;
  Currency: string;
  FullAddress: string;
  RegionDescription: string = '';
  DescriptionLegalForm: string;
  Auditor: string;
  Administrator: string;
  LegalCouncel: string;

  /* ------ Fees ------ */

  CommitmentPeriod: string;
  MgtFeesPostCommitmentPeriod: string;
  CapOnFundExpenses: string;
  CapOnBrokenDealFees: string;
  HurdleRate: string;
  LP_LG_Split: string;
  ManagmentFees: string;
  CarriedInterrest: string;

  /* ------ Term & Legal ------ */
  KeyPerson: any[];
  IcComposition: any[];
  AcComposition: any[];
  Investmentrange: string;
  CoInvestmentPolicy: string;
  TimeCommitment: string;
  InvestmentRange: string;
  TargetCompaniesProfit: string;
  RiskManagement: string;
  CrossInvestmentPolicy: string;
  OtherActivities: string;
  FollowOnFund: string;
  FundExpences: string;
  Observation: string;

  /* ------ key dates ------ */
  FirstClosingDate: string;
  LastClosingDate: string;
  EndOfCommitmentPeriod: string;
  EndOfFollowOnPeriod: string;
  FundsTerm: string;

  constructor() {}
  convertFundDTO(entity): Profile {
    let profile: Profile = new Profile();
    profile.id = entity.id;
    profile.FundFullName = entity.name;
    profile.FundShortName = entity.shortName;
    profile.TotalCommitment = entity.totalCommitment;
    profile.Region = entity.fundRegion;
    profile.LegalForm = entity.legalForm != null ? entity.legalForm.value : null;
    profile.IncorporationNumber = entity.incorporationNumber;
    profile.LegalRepresentative = entity.legalRepresentative;
    profile.MgtCompany = entity.managementCompany;
    profile.FundType = entity.fundType.value;
    profile.FundStatus = entity.fundStatus?.value;
    profile.Currency = entity.currency.name;
    profile.FullAddress = entity.address;
    profile.RegionDescription = entity.regionDescription;
    profile.DescriptionLegalForm = entity.legalFormDescription;
    profile.Administrator = entity.administrator;
    profile.Auditor = entity.auditor;
    profile.LegalCouncel = entity.legalCounsel;
    profile.FundJuridiction = entity.juridiction;
    profile.CommitmentPeriod = entity.commitmentPeriod;
    profile.MgtFeesPostCommitmentPeriod = entity.mgtFeesPostCommitmentPeriod;
    profile.CapOnFundExpenses = entity.capOnFundExpenses;
    profile.CapOnBrokenDealFees = entity.capOnBrokenDealFees;
    profile.HurdleRate = entity.hurdleRate;
    profile.LP_LG_Split = entity.lpLgSplitPercent;
    profile.ManagmentFees = entity.mgtFeesCommitmentPeriod;
    profile.CarriedInterrest = entity.carriedInterestArrangement;
    profile.KeyPerson = entity.keyPerson;
    profile.IcComposition = entity.icComposition;
    profile.AcComposition = entity.acComposition;
    profile.Investmentrange = entity.investmentrange;
    profile.CoInvestmentPolicy = entity.coInvestmentPolicy;
    profile.TimeCommitment = entity.timeCommitmentKeyPerson;
    profile.InvestmentRange = entity.investmentRange;
    profile.TargetCompaniesProfit = entity.targetCompanyProfile;
    profile.RiskManagement = entity.riskManagement;
    profile.CrossInvestmentPolicy = entity.crossInvestmentPolicy;
    profile.OtherActivities = entity.otherActivitiesManager;
    profile.FollowOnFund = entity.followOnFunds;
    profile.FundExpences = entity.fundExpenses;
    profile.Observation = entity.observations;
    profile.FirstClosingDate = entity.firstClosingDate;
    profile.LastClosingDate = entity.lastClosingDate;
    profile.EndOfCommitmentPeriod = entity.endOfCommitmentPeriodDate;
    profile.EndOfFollowOnPeriod = entity.endOfFollowonPeriodDate;
    profile.FundsTerm = entity.fundTermDate;
    return profile;
  }
}
