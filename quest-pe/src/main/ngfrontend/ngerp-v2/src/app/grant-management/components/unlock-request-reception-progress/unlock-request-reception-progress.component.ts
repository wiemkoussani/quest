import { Component, Input, OnInit } from '@angular/core';
import { UnlockRequestHistory } from '../../models/UnlockRequestHistory';
import { OverlayPanel } from 'primeng/overlaypanel';

@Component({
  selector: 'app-unlock-request-reception-progress',
  templateUrl: './unlock-request-reception-progress.component.html',
  styleUrls: ['./unlock-request-reception-progress.component.css'],
})
export class UnlockRequestReceptionProgressComponent implements OnInit {
  @Input() data: any;
  request: any;
  unlockRequestHistory: UnlockRequestHistory[] = [];
  stepStatus: string;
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
    this.getCurrentStep();
  }

  getCurrentStep() {
    this.request = this.data.unlockRequestHistory.find((item) => item.id === this.data.requestId);
    this.unlockRequestHistory.push(this.request);
    let currentStepsList: Array<any> = this.request.steps.sort((a, b) => (Number(a.id) > Number(b.id) ? 1 : -1));
    let currentStep = currentStepsList.find((step) => step.name === 'RECEIVE_UNLOCK_REQUEST');
    this.stepStatus = currentStep.processStepStateEnum;

    if (this.stepStatus) {
      this.response[0] = this.stepStatus;
    } else {
      this.response[0] = 'PENDING';
    }
  }
  getRequestedStatusValue(requestedStatus: string) {
    if (requestedStatus == 'FIRST_UNLOCK_REQUEST') {
      return '1ère Tranche';
    } else if (requestedStatus == 'SECOND_UNLOCK_REQUEST') {
      return '2ème Tranche';
    }
    return '';
  }
}
