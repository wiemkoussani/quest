export class ActionPlan {
  id: number;
  deliverable: string;
  performanceStandard: string;
  correctiveAction: string;
  severity: string;
  progress: number;
  responsible: string;
  completionIndicator: string;
  startDate: Date;
  plannedCompletionDate: Date;
  reviewDate: Date;
  comment: string;

  constructor() {}

  convertToActionPlan(data: any) {
    this.id = data.id;
    this.deliverable = data.deliverable;
    if (data.standardPerformance != null) {
      this.performanceStandard = data.standardPerformance.value;
    }
    this.correctiveAction = data.correctiveAction;
    if (data.severity != null) {
      this.severity = data.severity.value;
    }
    this.progress = data.progress;
    this.responsible = data.responsible;
    if (data.completionIndicator != null) {
      this.completionIndicator = data.completionIndicator.value;
    }
    this.startDate = data.plannedStartDate;
    this.plannedCompletionDate = data.plannedCompletionDate;
    this.reviewDate = data.reviewDate;
    this.comment = data.comment;
  }
}
