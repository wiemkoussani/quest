import { Component, ElementRef, Input, OnDestroy, OnInit, Renderer2 } from '@angular/core';
import { AuditComponent, LARGE, MEDIUM } from 'utils-lib';
import { SharedAuditService } from '../../../../../utils/services/shared-audit.service';
import { EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { RevisionsListComponent } from '../../../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../../../utils/config/audits.config';
import { ProcessInstanceService } from 'src/app/pipeline/services/process-instance.service';
import { ConfirmationDialogService, INTRO_CONFIG_PIPELINE, WindowConfigService, WindowService } from 'window-lib';
import { ProcessCatalogComponent } from '../process-catalog/process-catalog.component';
import { LaunchedProcessComponent } from '../launched-process/lanched-process/launched-process.component';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Observable, Subscription } from 'rxjs';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';
import { isNil } from 'lodash';

@Component({
  selector: 'app-extra-process',
  templateUrl: './extra-process.component.html',
  styleUrls: ['./extra-process.component.css'],
})
export class ExtraProcessComponent extends AuditComponent implements OnInit, OnDestroy {
  @Input() deal: { id: number; name: string };

  processInstanceList = [];
  selectedProcessInstance: any = {};
  processStepList: any[] = [];
  processList: any[] = [];
  cols = [];
  headers: any;
  curentSteps: any[];
  processLabel: string;
  translateData: any;
  subscriptions = new Subscription();

  constructor(
    private translateService: TranslateService,
    private processInstanceService: ProcessInstanceService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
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
    this.getProcessInstanceList(this.deal.id, this.data.revisionId).subscribe((res) => {
      this.processInstanceList = res;
      this.curentSteps = res.currentSteps;
    });
    this.subscriptions.add(
      this.processInstanceService.$refreshProcess.subscribe(() =>
        this.processInstanceService
          .getProcessInstanceList(this.deal.id)
          .subscribe((res) => (this.processInstanceList = res)),
      ),
    );
    this.processLabel = this.translateData.WORKFLOW_PROCESS;
    this.cols[0].header = `${this.processLabel} ${this.headers.INSTANCE}`;
    this.cols[1].header = `${this.processLabel} ${this.headers.STATUS}`;
  }

  getProcessInstanceList(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.processInstanceService.getProcessInstanceList(id);
    }
    return this.processInstanceService.getProcessInstanceListAtSpecificRevision(id, revisionId);
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
  }

  openProcessCatalogWindow() {
    let title: string;
    this.translateService.get('PROCESS_DEFINITION_DETAIL').subscribe((translation) => {
      title = translation.CATALOG + this.processLabel;
    });
    let windowConf = { ...MEDIUM };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.launchExceptionalProcess;
    this.windowService
      .openWindowDeprecated(
        ProcessCatalogComponent,
        { dealId: this.deal.id },
        this.windowConfigService.createConfig(windowConf, title),
      )
      .then((window) =>
        window.onDataChange.subscribe((processDefinitionId) => {
          this.processInstanceService.createProcessInstance(processDefinitionId, this.deal.id).subscribe(
            (res) => {
              this.processInstanceService
                .getProcessInstanceList(this.deal.id)
                .subscribe((res) => (this.processInstanceList = res));
            },
            (err) => {
              this.confirmationDialogService.displayAlertModal(err.error);
            },
          );
        }),
      );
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
    let reachedRanks: number[] = this.selectedProcessInstance.reachedStepList.map(
      (reached) => reached.reachedStepNumber,
    );
    for (
      let j = this.selectedProcessInstance.reachedStepList.length - 1;
      j < this.selectedProcessInstance.processDefinition.processStepList.length;
      j++
    ) {
      if (reachedRanks.indexOf(this.selectedProcessInstance.processDefinition.processStepList[j].rank) == -1)
        this.processStepList.push(this.selectedProcessInstance.processDefinition.processStepList[j]);
    }
  }

  editProcess(process) {
    this.selectedProcessInstance = process;
    this.mergeStepList();
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editProcess;
    const data = {
      process,
      unreachedSteps: this.processStepList,
      dealName: this.deal.name,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
    };
    console.log({ data });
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
      .displayConfirmModal(`Do you want to pause this ${this.processLabel} instance ?`)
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
      .displayConfirmModal(`Do you want to stop this ${this.processLabel} instance ?`)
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
