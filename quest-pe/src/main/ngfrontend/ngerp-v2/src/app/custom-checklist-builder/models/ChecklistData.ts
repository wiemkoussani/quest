import { ChecklistInstance } from './ChecklistInstance';

export class ChecklistData {
  id: number;
  submission: string;
  documents: any[];
  checklistInstanceDto: ChecklistInstance;
  workflowInstanceId: number;
  dealId: number;

  constructor() {
    this.checklistInstanceDto = new ChecklistInstance();
    this.documents = [];
  }
}
