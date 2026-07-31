import { ActionPlan } from './action-plan';
import { Enhancement } from './enhancement';
import { Certification } from './certification';
import { RiskRating } from './risk-rating';
import { VisitHistory } from './visit-history';
import { Incident } from './incident';

export class EsgEntity {
  id: number;
  companyName: string;
  country: string;
  town: string;
  kmFromCapital: number;
  investmentDate: Date;
  sector: string = '';
  posInFund: string;
  contacts: string = '';
  envCategory: string;
  actionDate: Date;
  actionPlans: ActionPlan[];
  enhancements: Enhancement[];
  certifications: Certification[];
  risks: RiskRating[];
  visitHistory: VisitHistory[];
  incidents: Incident[];
  bioConvAndSustNatResMan: boolean;
  commHealthSafeSec: boolean;
  culturalHeritage: boolean;
  indigenousPeoples: boolean;
  labAndworkCond: boolean;
  landAquiAndInvolReset: boolean;
  pollPrevent: boolean;
  socialAndEnvirAssess: boolean;
  affordableAndCleanEnergy: boolean;
  cleanWaterandSanitation: boolean;
  climateAction: boolean;
  decentWorkandEconomicGrowth: boolean;
  genderEquality: boolean;
  goodHealthandWellBeingforPeople: boolean;
  industryInnovationandInfrastructure: boolean;
  lifeBelowWater: boolean;
  lifeOnLand: boolean;
  noPoverty: boolean;
  partnershipsfortheGoals: boolean;
  peaceJusticeandStrongInstitutions: boolean;
  qualityEducation: boolean;
  reducedInequalities: boolean;
  responsibleConsumptionandProduction: boolean;
  sustainableCitiesandCommunities: boolean;
  zeroHunger: boolean;
  sitesLocation: any[];
  otherPrimaryMarket: any;

  constructor() {}
}
