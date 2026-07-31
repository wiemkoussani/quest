import { Component, ElementRef, Input, OnDestroy, OnInit, Renderer2 } from '@angular/core';
import { ProcessInstanceService } from 'src/app/pipeline/services/process-instance.service';
import { WindowService, WindowConfigService, ConfirmationDialogService, INTRO_CONFIG_PIPELINE } from 'window-lib';
import { NotificationStatusEnum, EntityAuditEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { LARGE, MEDIUM, AuditComponent } from 'utils-lib';
import { LaunchedProcessComponent } from '../launched-process/lanched-process/launched-process.component';
import { Subscription } from 'rxjs';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from '../../../../../utils/services/shared-audit.service';
import { RevisionsListComponent } from '../../../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../../../utils/config/audits.config';

@Component({
  selector: 'app-planned-process',
  templateUrl: './planned-process.component.html',
  styleUrls: ['./planned-process.component.css'],
})
export class PlannedProcessComponent extends AuditComponent implements OnInit, OnDestroy {
  @Input() deal: { id: number; name: string };
  processInstanceList = [];
  selectedProcessInstance: any = {};
  processStepList: any[] = [];
  processLabel: string;
  cols = [];
  headers: any;
  translateData: any;
  subscriptions = new Subscription();
  constructor(
    private processInstanceService: ProcessInstanceService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private translateService: TranslateService,
    private globalMessageService: GlobalMessageService,
    private featureToggleService: FeatureToggleService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    this.translateService.get('WORKFLOW').subscribe((res) => {
      this.translateData = res;
    });
    this.translateService.get('TABLE').subscribe((res) => {
      this.headers = res;
    });
  }
  ngOnInit() {
    this.cols = [
      { field: 'name', header: this.headers.PROCESS_INSTANCE, width: '10%' },
      { field: 'state', header: this.headers.PROCESS_STATE, width: '10%' },
    ];
    this.processInstanceService
      .getPlannedProcessInstanceList(this.deal.id)
      .subscribe((res) => (this.processInstanceList = res));
    this.subscriptions.add(
      this.processInstanceService.$refreshProcess.subscribe(() =>
        this.processInstanceService
          .getPlannedProcessInstanceList(this.deal.id)
          .subscribe((res) => (this.processInstanceList = res)),
      ),
    );
    this.processLabel = this.translateData.WORKFLOW_PROCESS;
    this.cols[0].header = `${this.processLabel} ${this.headers.INSTANCE}`;
    this.cols[1].header = `${this.processLabel} ${this.headers.STATUS}`;
  }
  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
  }

  previewProcess(process) {
    this.selectedProcessInstance = process;
    this.mergeStepList();
  }

  mergeStepList() {
    const compareFn = (n1, n2) => {
      if (n1.rank > n2.rank) {
        return 1;
      }

      if (n1.rank < n2.rank) {
        return -1;
      }

      return 0;
    };
    this.selectedProcessInstance.processDefinition.processStepList.sort(compareFn);
    this.selectedProcessInstance.reachedStepList.sort(compareFn);
    this.processStepList = [];
    let i = 0;
    this.selectedProcessInstance.reachedStepList.forEach((element) => {
      i += 1;
    });
    for (let j = i; j < this.selectedProcessInstance.processDefinition.processStepList.length; j++) {
      this.processStepList.push(this.selectedProcessInstance.processDefinition.processStepList[j]);
    }
  }

  editProcess(process) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editProcess;
    this.selectedProcessInstance = process;
    this.mergeStepList();
    const data = {
      process,
      deal: this.deal,
      unreachedSteps: this.processStepList,
      dealName: this.deal.name,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
    };
    this.windowService.openWindowDeprecated(
      LaunchedProcessComponent,
      data,
      this.windowConfigService.createConfig(windowConf, `${this.processLabel} Instance Details`),
    );
  }
  viewHistory(process?) {
    let title = 'Revisions';
    var data = {
      entity: process,
      entityName: EntityAuditEnum.PROCESS,
      deal: this.deal,
      unreachedSteps: this.processStepList,
      dealName: this.deal.name,
    };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  pauseProcessInstance(process) {
    this.confirmationDialogService
      .displayConfirmModal(`Do you want to pause this ${this.processLabel.toLowerCase()} instance ?`)
      .subscribe(() => {
        this.processInstanceService.pauseProcessInstance(process.id).subscribe(() => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Paused successfully',
            'Success',
          );
          this.processInstanceService.emitRefreshProcess();
        });
      });
  }
  resumeProcessInstance(process) {
    this.confirmationDialogService
      .displayConfirmModal(`Do you want to resume this ${this.processLabel} instance ?`)
      .subscribe(() => {
        this.processInstanceService.resumeProcessInstance(process.id).subscribe(() => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Resumed successfully',
            'Success',
          );
          this.processInstanceService.emitRefreshProcess();
        });
      });
  }

  killProcessInstance(process) {
    this.confirmationDialogService
      .displayConfirmModal(`Do you want to stop this ${this.processLabel.toLowerCase()} instance ?`)
      .subscribe(() => {
        this.processInstanceService.killProcessInstance(process.id).subscribe(() => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'killed successfully',
            'Success',
          );
          this.processInstanceService.emitRefreshProcess();
        });
      });
  }
  responseIconList(state: string): string {
    switch (state) {
      case 'CURRENT':
        return 'fa fa-refresh response-item';
      case 'PENDING':
      case 'WAITING_FOR_UPLOAD':
        return 'fa fa-refresh response-item';
      case 'REFUSED':
        return 'fa fa-times response-item';
      case 'OBSOLETE':
        return 'fa fa-ban response-item';
      case 'WAITING_FOR_VALIDATION':
      case 'WAITING':
        return 'fa fa-ban response-item';
      case 'VALIDATED':
        return 'fa fa-check response-item';
      case 'FINISHED':
        return 'fa fa-check response-item';
      case 'SKIPPED':
        return 'fa fa-check response-item';
    }
  }
  responseClassMap(state: string): string {
    switch (state) {
      case 'CURRENT':
        return 'refresh';
      case 'PENDING':
      case 'WAITING_FOR_UPLOAD':
        return 'refresh';
      case 'REFUSED':
        return 'times';
      case 'OBSOLETE':
        return 'ban';
      case 'WAITING_FOR_VALIDATION':
      case 'WAITING':
        return 'ban';

      case 'VALIDATED':
        return 'check';
      case 'FINISHED':
        return 'check';
      case 'SKIPPED':
        return 'check';
    }
  }
  rankToLetter(number: number) {
    return String.fromCharCode(96 + number);
  }
  getStateClass(state: any): string {
    switch (state) {
      case 'IN_PROGRESS':
        return 'in-progress';
      case 'PAUSED':
        return 'paused';
      case 'DEAD':
        return 'dead';
      case 'FINISHED':
        return 'finished';
    }
  }
  enumToReadable(state: any): string {
    switch (state) {
      case 'IN_PROGRESS':
        return 'In Progress';
      case 'PAUSED':
        return 'Paused';
      case 'DEAD':
        return 'Dead';
      case 'FINISHED':
        return 'Finished';
    }
  }
}
