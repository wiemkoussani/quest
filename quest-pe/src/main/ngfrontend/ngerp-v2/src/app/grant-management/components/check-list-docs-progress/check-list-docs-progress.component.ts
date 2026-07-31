import { Component, Input, OnInit } from '@angular/core';

@Component({
  selector: 'app-check-list-docs-progress',
  templateUrl: './check-list-docs-progress.component.html',
  styleUrls: ['./check-list-docs-progress.component.css'],
})
export class CheckListDocsProgressComponent implements OnInit {
  @Input() data: any;

  request: any;
  step: any;
  steps: any[] = [];
  list: any[] = [];
  validationDate: string;
  stepStatus: string;
  currentStep: any;
  reasonOfRejection = '';
  comment = '';
  responseIconList = {
    FINISHED: 'fa fa-check response-item',
    REFUSED: 'fa fa-times response-item',
    PENDING: 'fa fa-refresh response-item',
  };
  responseClassMap = {
    FINISHED: 'check',
    REFUSED: 'times',
    PENDING: 'refresh',
  };
  response: string[] = [];
  constructor() {}

  ngOnInit(): void {
    this.getCurrentStepByStepName();
  }

  getCurrentStepByStepName() {
    this.request = this.data.data.unlockRequestHistory.find((item) => item.id === this.data.data.requestId);
    this.list.push(this.request);

    const currentStepsList = this.request.steps.sort((a, b) => Number(a.id) - Number(b.id));

    const stepNameMap = {
      CHECKLIST_DOCUMENT_VERIFICATION: 'CHECKLIST_DOCUMENT_VERIFICATION',
      DATA_VERIFICATION: 'DATA_VERIFICATION',
      FOLDER_VERIFICATION_FINANCIAL_DIRECTION: 'FOLDER_VERIFICATION_FINANCIAL_DIRECTION',
      TRANSFER_ORDER_VALIDATION: 'TRANSFER_ORDER_VALIDATION',
    };

    const requestedStepName = stepNameMap[this.data.stepName] || '';

    this.currentStep = currentStepsList.find((step) => step.name === requestedStepName);
    this.stepStatus = this.currentStep ? this.currentStep.processStepStateEnum : null;

    this.response[0] = this.stepStatus || 'PENDING';
    this.reasonOfRejection = this.currentStep?.reasonOfRejection || '';
    this.comment = this.currentStep?.comment || '';
    this.validationDate = this.currentStep?.validationDate || null;
  }
}
