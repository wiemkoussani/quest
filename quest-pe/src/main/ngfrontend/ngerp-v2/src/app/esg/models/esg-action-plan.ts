import { CompanyName } from './company-name';
import { DocumentInfo, AfricinvestEntity } from 'models-lib';
import { EsgActionPlanHistory } from './esg-action-plan-history';
import { Parameter } from './parameter';
import { ActionPlanCategoryParameterDto } from '../../parameters/models/ActionPlanCategoryParameter';

export class EsgActionPlan {
  deliverable: String;

  correctiveAction: Text;

  comment: Text;

  company: CompanyName;

  completionIndicator: any;

  history: EsgActionPlanHistory[];

  id: number;

  standardPerformance: Parameter;

  progress: number;

  plannedStartDate: number;

  plannedCompletionDate: number;

  otherResponsible: String;

  responsibles: Parameter[];

  responsibleCategory: Parameter;

  responsiblesNames: string;

  reviewDate: number;

  severity: Parameter;

  documents: DocumentInfo[];

  plannedCompletionDateState: String;

  concernedCountry: any;

  issue: Text;

  resourcesOpEx: number;

  resourcesCapEx: number;

  finding: number;

  actionPlanCategory: ActionPlanCategoryParameterDto;

  quarterProgress: Parameter;

  expectedCost: number;

  realStartDate: number;

  realEndDate: number;

  benefitsForCompany: string;

  responsiblesIdentities: AfricinvestEntity[] = [];

  constructor() {
    this.history = [];
    this.documents = [];
    this.responsibles = [];
  }
}
