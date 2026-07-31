import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';

import { GrantFirstSliceComponent } from '../grant-first-slice/grant-first-slice.component';
import { GrantSecondSliceComponent } from '../grant-second-slice/grant-second-slice.component';
import { DatePipe } from '@angular/common';
import { GrantManagementService } from '../../services/grant-management.service';
import { GrantDates } from '../../models/GrantDates';
import { TranslateService } from '@ngx-translate/core';
import { ConfirmationDialogService } from 'window-lib';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-grant-process',
  templateUrl: './grant-process.component.html',
  styleUrls: ['./grant-process.component.css'],
})
export class GrantProcessComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @ViewChild('grantFirstSlice') grantFirstSliceComponent: GrantFirstSliceComponent;
  @ViewChild('grantSecondSlice') grantSecondSliceComponent: GrantSecondSliceComponent;

  tabConfigMap: Map<number, any> = new Map<number, any>();
  allRequests: any;
  initDateList: string[];
  finishDateList: string[];
  secondRequestDateList: string[];
  isFirstUnlockRequest = false;
  isSecondUnlockRequest = false;
  idUnlockRequestFinished = false;
  isRejectedRequest = false;
  isInfrastructureExpensesFirstProcessLaunchable = false;
  isInfrastructureExpensesSecondProcessLaunchable = false;
  datesReady = false;
  dataToProcess: any;
  grantDates: GrantDates;
  idUnlockRequestPending = false;
  selectedStepIndex: number = 1;
  isInfrastructureGrant = false;
  steps: any;
  translatedItems: any;
  processTranslatedItems: any;

  constructor(
    private datePipe: DatePipe,
    private grantManagementService: GrantManagementService,
    private translateService: TranslateService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
  ) {
    this.getTranslatedItems();
  }
  ngOnInit(): void {
    this.initializeSteps();
    this.setDataToProcess();
    this.getUnlockRequests(this.dataToProcess.id);
    this.getGrantDates(this.dataToProcess.id);
    this.checkInfrastructureGrantType();
  }

  setDataToProcess() {
    this.dataToProcess = this.data;
  }
  initializeSteps() {
    this.steps = [
      { label: 'Décision', styleClass: 'step-1' },
      {
        label: this.translatedItems.FIRST_PAYMENT_UNLOCKED,
        command: () => this.launchFirstInfrustructureUnlockRequest(),
      },
      {
        label: this.translatedItems.SECOND_PAYMENT_UNLOCKED,
        command: () => this.launchSecondInfrustructureUnlockRequest(),
      },
    ];
  }

  getUnlockRequests(id: number) {
    this.grantManagementService.getUnlockRequests(id).subscribe((res) => {
      this.allRequests = res;

      this.allRequests.sort((a, b) => (Number(a.id) > Number(b.id) ? 1 : -1));
      this.updateBlocsStepsStatus();
      this.checkInfrastructureExpensesFirstProcessLaunchable();
      this.checkInfrastructureExpensesSecondProcessLaunchable();
    });
  }
  checkInfrastructureGrantType() {
    this.isInfrastructureGrant = this.data.benefitName == 'INFRASTRUCTURE_EXPENSES';
  }

  getTranslatedItems() {
    this.translateService.get('GRANT').subscribe((res) => (this.translatedItems = res));
    this.translateService.get('GRANT_PROCESS').subscribe((res) => (this.processTranslatedItems = res));
  }
  launchFirstInfrustructureUnlockRequest() {
    if (this.isInfrastructureExpensesFirstProcessLaunchable) {
      this.confirmationDialogService
        .displayConfirmModal(this.processTranslatedItems.FIRST_REQUEST_CONFIRMATION)
        .subscribe(() => {
          this.grantManagementService
            .launchInfrastructureExpensesProcessFirstBLock(this.dataToProcess.id)
            .subscribe(() => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                this.processTranslatedItems.FIRST_REQUEST_NOTIFICATION,
              );
              this.ngOnInit();
            });
        });
    }
  }
  launchSecondInfrustructureUnlockRequest() {
    if (this.isInfrastructureExpensesSecondProcessLaunchable) {
      this.confirmationDialogService
        .displayConfirmModal(this.processTranslatedItems.SECOND_REQUEST_CONFIRMATION)
        .subscribe(() => {
          this.grantManagementService
            .launchInfrastructureExpensesProcessSecondBLock(this.dataToProcess.id)
            .subscribe(() => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                this.processTranslatedItems.SECOND_REQUEST_NOTIFICATION,
              );
              this.ngOnInit();
            });
        });
    }
  }
  checkInfrastructureExpensesFirstProcessLaunchable() {
    if (
      (!this.isFirstUnlockRequest &&
        !this.isSecondUnlockRequest &&
        !this.idUnlockRequestFinished &&
        !this.idUnlockRequestPending) ||
      (this.isFirstUnlockRequest && !this.isSecondUnlockRequest && this.isRejectedRequest)
    ) {
      this.isInfrastructureExpensesFirstProcessLaunchable = true;
    } else {
      this.isInfrastructureExpensesFirstProcessLaunchable = false;
    }
  }
  checkInfrastructureExpensesSecondProcessLaunchable() {
    if (this.isFirstUnlockRequest && !this.isSecondUnlockRequest && this.idUnlockRequestFinished) {
      this.isInfrastructureExpensesSecondProcessLaunchable = true;
    } else {
      this.isInfrastructureExpensesSecondProcessLaunchable = false;
    }
  }
  getGrantDates(id: number) {
    this.grantManagementService.getGrantDates(id).subscribe((res) => {
      this.grantDates = res;
      this.formatDates();
      this.datesReady = true;
    });
  }

  checkLastRequestBlock() {
    let lastRequest;
    if (this.allRequests.length > 0) {
      lastRequest = this.allRequests[this.allRequests.length - 1];
      if (lastRequest.requestedStatus == 'FIRST_UNLOCK_REQUEST') {
        this.isFirstUnlockRequest = true;
      } else if (lastRequest.requestedStatus == 'SECOND_UNLOCK_REQUEST') {
        this.isFirstUnlockRequest = false;
        this.isSecondUnlockRequest = true;
      } else {
        this.isFirstUnlockRequest = false;
        this.isSecondUnlockRequest = false;
      }
    } else {
      this.isFirstUnlockRequest = false;
      this.isSecondUnlockRequest = false;
    }
  }
  checkLastRequestStatus() {
    if (this.allRequests.length > 0) {
      let lastRequest = this.allRequests[this.allRequests.length - 1];
      this.idUnlockRequestFinished =
        lastRequest.status == 'FINISHED' &&
        (lastRequest.requestedStatus == 'FIRST_UNLOCK_REQUEST' ||
          lastRequest.requestedStatus == 'SECOND_UNLOCK_REQUEST');
      this.idUnlockRequestPending =
        lastRequest.status == 'PENDING' &&
        (lastRequest.requestedStatus == 'FIRST_UNLOCK_REQUEST' ||
          lastRequest.requestedStatus == 'SECOND_UNLOCK_REQUEST');
    }
  }
  checkLastRequestRejectedStatus() {
    if (this.allRequests.length > 0) {
      let lastRequest = this.allRequests[this.allRequests.length - 1];
      this.isRejectedRequest =
        lastRequest.status == 'REJECTED' &&
        (lastRequest.requestedStatus == 'FIRST_UNLOCK_REQUEST' ||
          lastRequest.requestedStatus == 'SECOND_UNLOCK_REQUEST');
    }
  }
  updateBlocsStepsStatus() {
    this.checkLastRequestBlock();
    this.checkLastRequestStatus();
    this.checkLastRequestRejectedStatus();
    if (!this.isFirstUnlockRequest && !this.isSecondUnlockRequest && !this.idUnlockRequestFinished) {
      this.steps[1].styleClass = 'step-2-1';
      this.steps[2].styleClass = '';
      this.selectedStepIndex = 1;
    } else if (this.isFirstUnlockRequest && !this.isSecondUnlockRequest && !this.idUnlockRequestFinished) {
      this.steps[1].styleClass = '';
      this.steps[2].styleClass = '';
    } else if (this.isFirstUnlockRequest && !this.isSecondUnlockRequest && this.idUnlockRequestFinished) {
      this.steps[1].styleClass = 'step-2';
      this.steps[2].styleClass = 'step-3-1';
      this.selectedStepIndex = 2;
    } else if (!this.isFirstUnlockRequest && this.isSecondUnlockRequest && !this.idUnlockRequestFinished) {
      this.steps[1].styleClass = 'step-2';
      this.steps[2].styleClass = '';
      this.selectedStepIndex = 2;
    } else if (!this.isFirstUnlockRequest && this.isSecondUnlockRequest && this.idUnlockRequestFinished) {
      this.steps[1].styleClass = 'step-2';
      this.steps[2].styleClass = 'step-2';
      this.selectedStepIndex = -1;
    }
    if (this.isFirstUnlockRequest && !this.isSecondUnlockRequest && this.isRejectedRequest) {
      this.steps[1].styleClass = 'step-2-1';
      this.steps[2].styleClass = '';
      this.selectedStepIndex = 1;
    } else if (!this.isFirstUnlockRequest && this.isSecondUnlockRequest && this.isRejectedRequest) {
      this.steps[1].styleClass = 'step-2';
      this.steps[2].styleClass = 'step-2-1';
      this.selectedStepIndex = 2;
    }
    this.steps = [...this.steps];
  }

  formatDates() {
    let initTimestamps = this.grantDates.firstRequestInitiationDays;
    this.initDateList = initTimestamps.map((timestamp) => this.datePipe.transform(timestamp, 'dd/MM/yyyy'));

    let finishTimestamps = this.grantDates.finishDays;
    this.finishDateList = finishTimestamps.map((timestamp) => this.datePipe.transform(timestamp, 'dd/MM/yyyy'));

    let secondRequestTimestamps = this.grantDates.secondRequestInitiationDays;
    this.secondRequestDateList = secondRequestTimestamps.map((timestamp) =>
      this.datePipe.transform(timestamp, 'dd/MM/yyyy'),
    );
  }
}
