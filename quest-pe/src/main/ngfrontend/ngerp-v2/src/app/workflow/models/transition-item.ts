import { TeamMember, Status } from 'models-lib';
import { CustomChecklist } from '../../custom-checklist-builder/models/CustomChecklist';
import { ChecklistInstance } from '../../custom-checklist-builder/models/ChecklistInstance';
import { ProcessDefinition } from '../../process-builder/models/process-definition';

export class TransitionItem {
  id: number;
  source: Status;
  destination: Status;
  mandatoryFields: string[];
  dynamicICApprovalMandatoryFields: number[];
  dynamicSubICApprovalMandatoryFields: number[];
  dynamicCompanyKeyDatesMandatoryFields: number[];
  dynamicDealMainTermMandatoryFields: number[];
  customKeyFigureFields: number[];
  customValuationAtEntryFields: number[];
  customOtherDealInfoFields: number[];
  customDealOverviewFields: number[];
  validators: TeamMember[];
  required: boolean;
  checklistInstance: ChecklistInstance;
  processDefinition: ProcessDefinition;
  constructor();
  constructor(r: number, c: number, statuses: Status[]);
  constructor(r?: number, c?: number, statuses?: Status[]) {
    this.id = null;
    if (r != undefined) {
      this.source = statuses[r];
      this.destination = statuses[c];
    }
    this.mandatoryFields = [];
    this.required = false;
    this.dynamicICApprovalMandatoryFields = [];
    this.dynamicSubICApprovalMandatoryFields = [];
    this.dynamicCompanyKeyDatesMandatoryFields = [];
    this.dynamicDealMainTermMandatoryFields = [];
    this.customKeyFigureFields = [];
    this.customValuationAtEntryFields = [];
    this.customOtherDealInfoFields = [];
    this.customDealOverviewFields = [];
    this.validators = [];
    this.checklistInstance = null;
    this.processDefinition = null;
  }
}
