import { CustomChecklist } from './CustomChecklist';

export class ChecklistInstance {
  id: number;
  definition: string;
  components: any[];
  customChecklist: CustomChecklist; //deprecated
  checklistMetaData: CustomChecklist;
  constructor() {
    this.id = null;
    this.customChecklist = new CustomChecklist(); //deprecated
    this.checklistMetaData = new CustomChecklist();
    this.components = [];
  }
}
