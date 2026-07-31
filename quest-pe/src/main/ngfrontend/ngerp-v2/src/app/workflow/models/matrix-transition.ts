export class MatrixTransition {
  id: number;
  active: boolean;
  checklistName: string;
  hasChecklist?: boolean;
  processDefinitionName: string;
  constructor() {
    this.id = null;
    this.active = false;
    this.hasChecklist = false;
  }
}
