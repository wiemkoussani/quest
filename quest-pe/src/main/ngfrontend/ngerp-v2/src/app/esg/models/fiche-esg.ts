import { Asdg } from './asdg';
import { ContactName } from './contact-name';
import { Certification } from './certification';
import { Enhancement } from './enhancement';
import { Incident } from './incident';
import { RiskRating } from './risk-rating';
import { VisitHistory } from './visit-history';
import { Aps } from './aps';
import { SiteLocation } from './site-location';
import { RiskLevels } from './risk-levels';
import { Parameter, SubmittedForm } from 'models-lib';
import { APSValuation } from './APSValuation';

//import { Visit } from "./visit";

export class FicheESG {
  aps: Aps;
  apsValuation: APSValuation = new APSValuation();

  asdg: Asdg;

  actionPlanDate: number;

  contacts: Array<ContactName>;

  certifications: Array<Certification>;

  enhancements: Array<Enhancement>;

  id: number;

  dropboxLink: string;

  incidents: Array<Incident>;

  investmentDate: number;

  kmFromCapital: number;

  posInFund: String;

  riskRatings: Array<RiskRating>;

  documents: Array<Document>;

  towns: String;

  visitHistory: Array<VisitHistory>;

  developmentImpactStory: Text;

  eAndgCategory: any;

  otherPrimaryMarket: string;

  numberOfSites: number;

  sitesLocation: SiteLocation[] = [];

  riskLevels: RiskLevels = new RiskLevels();

  actionPlanStatus: Parameter;

  scoringAtEntry: any;

  currentScoring: any;

  scoringAtEntryCustom: string;

  currentScoringCustom: string;

  gradeAtEntry: any;

  currentGrade: any;

  submittedForm: SubmittedForm;
}
