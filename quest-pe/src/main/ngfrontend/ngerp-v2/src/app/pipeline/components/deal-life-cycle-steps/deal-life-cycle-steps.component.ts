import { Component, EventEmitter, Input, OnInit, Output, ViewEncapsulation } from '@angular/core';
import { MenuItem } from 'primeng/api';
import { WorkflowMondatoryFieldsService } from '../../services/workflow-mondatory-fields.service';
import { WindowService, ConfirmationDialogService, WindowConfigService } from 'window-lib';
import { TeamService } from '../../../team/services/team.service';
import { DealLifeCycleService } from '../../services/deal-life-cycle.service';
import { MONDATORY_FIELDS_CONFIG } from '../../pipeline.config';
import { PipelineService } from '../../services/pipeline.service';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { TasksService } from 'src/app/tasks/services/tasks.service';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { DynamicDealLifeCycleService } from '../../services/dynamic-deal-life-cycle.service';
import { FillMandatoryFieldsComponent } from '../fill-mandatory-fields/fill-mandatory-fields.component';
import { ChecklistInstance } from '../../../custom-checklist-builder/models/ChecklistInstance';
import { ChecklistComponent } from '../../../custom-checklist-builder/components/renderer/checklist/checklist.component';
import { LARGE } from 'utils-lib';

import { ChecklistDataContext } from '../../../tasks/models/checklist-data-context.enum';
import { DealOverview } from '../../models/deal-overview';
import { ProcessInstanceService } from '../../services/process-instance.service';
import { ChecklistData } from '../../../custom-checklist-builder/models/ChecklistData';
import { isNil } from 'lodash';
import { noop } from 'rxjs';
import { CompanyDetails } from 'models-lib';
import { AboutTheCompanyService } from '../../services/about-the-company.service';

enum StepItemState {
  ACTIVE,
  REQUESTED,
  PASSED,
  INACTIVE,
  TEMPORARY,
  NEXT,
  CONFIGURATION,
}
enum SMRResponse {
  NotPermittedTransition,
  MissingTeamMembers,
  MissingMandatoryFields,
  RequireChecklist,
  RequestSent,
  RequestSentAndAutoValidated,
  ProcessLanched,
  NotPermittedTransitionWithoutFund,
  NotPermittedTransitionWithOngoingProcess,
}
@Component({
  selector: 'app-deal-life-cycle-steps',
  templateUrl: './deal-life-cycle-steps.component.html',
  styleUrls: ['./deal-life-cycle-steps.component.css'],
  encapsulation: ViewEncapsulation.None,
})
export class DealLifeCycleStepsComponent implements OnInit {
  public items: MenuItem[];
  public status: EventEmitter<any> = new EventEmitter<any>();
  @Input('workflow-details')
  set workflowDetails(workflowDetails: any) {
    if (workflowDetails != undefined) {
      this.deal = workflowDetails;
      this.refreshDealLifeCycleStepsMenuItems(this.isPreviewMode);
    }
  }

  @Input() isPreviewMode: Boolean = false;
  @Input() readOnly: Boolean;
  @Output() onDealStatusChange = new EventEmitter();
  deal: DealOverview;
  currentStatusLabel: string;
  requestedStatusLabel: string = null;
  nextStatusLabelList: string[] = [];
  statusLabelToStatus: Map<string, any>;
  company: CompanyDetails = new CompanyDetails();
  updatedMandatoryFields: boolean = false;
  constructor(
    private confirmationService: ConfirmationDialogService,
    private mondatoryFieldsService: WorkflowMondatoryFieldsService,
    private dealTeamService: TeamService,
    private windowService: WindowService,
    private dealLifeCycleService: DealLifeCycleService,
    private windowConfigService: WindowConfigService,
    private pipelineService: PipelineService,
    private moduleLoadService: ModuleLoadService,
    private taskService: TasksService,
    private notificationService: NotificationService,
    private dynamicDealLifeCycleService: DynamicDealLifeCycleService,
    private aboutTheCompanyService: AboutTheCompanyService,
    private confirmationDialogService: ConfirmationDialogService,
    private processInstanceService: ProcessInstanceService,
  ) {}

  ngOnInit() {
    this.dynamicDealLifeCycleService.taskIsSubmitted.subscribe((res) => {
      this.refreshWorkflowStatus();
      this.getCompany();
    });
  }
  async getCompany() {
    let res = await this.aboutTheCompanyService.getCompany(this.deal.id).toPromise();
    this.company.convertToCompany(res);
    if (!isNil(this.company.companyOwners)) {
      this.company.companyOwners.forEach((owner) => {
        owner.name = `${owner.firstName} ${owner.lastName}`;
      });
    }
  }
  static mapItemStateToClassName(state: StepItemState): string {
    const classNameMap: Map<StepItemState, string> = new Map<StepItemState, string>([
      [StepItemState.ACTIVE, 'active-item'],
      [StepItemState.INACTIVE, 'inactive-item'],
      [StepItemState.PASSED, 'passed-item'],
      [StepItemState.REQUESTED, 'requested-item'],
      [StepItemState.TEMPORARY, 'temporary-item'],
      [StepItemState.NEXT, 'next-item'],
      [StepItemState.CONFIGURATION, 'requested-item'],
    ]);
    return classNameMap.get(state);
  }

  refreshTasksCounter() {
    let tasks: any = 0;
    this.taskService.getArchiveTasksSize().subscribe((res) => {
      tasks = res;
      // this.notificationService.updateTasksNumber(tasks);
    });
  }

  private refreshDealLifeCycleStepsMenuItems(isPreviewMode) {
    console.log(this.deal);
    if (this.deal.dynamicLifeCycle != undefined && !this.isPreviewMode) {
      this.currentStatusLabel = this.deal.dynamicLifeCycle.workflowInstance.currentStatus.label;
      if (this.deal.requestedStatus != null) {
        this.requestedStatusLabel = this.deal.requestedStatus.label;
      } else {
        this.requestedStatusLabel = null;
      }
      this.nextStatusLabelList = this.deal.nextStatusList.map((statusDto) => statusDto.label);
    }
    this.initDealLifeCycleStepsMenuItems(isPreviewMode);
  }

  private initDealLifeCycleStepsMenuItems(isPreviewMode) {
    console.log({ isPreviewMode });
    if (this.isDealStepsDefined()) {
      this.statusLabelToStatus = new Map<string, Object>();
      const statuses = this.deal.dynamicLifeCycle.workflowDefinition.statusGroup.status.sort((a, b) =>
        a.rank > b.rank ? 1 : -1,
      );
      statuses.map((status) =>
        this.statusLabelToStatus.set(status.label, { id: status.id, order: status.rank - 1, label: status.label }),
      );
      this.items = [];
      if (this.readOnly) {
        for (let statusLabel of this.statusLabelToStatus.keys()) {
          this.items.push({
            id: statusLabel,
            label: this.calculateItemLabel(statusLabel, isPreviewMode),
            styleClass: DealLifeCycleStepsComponent.mapItemStateToClassName(this.calculateStepItemState(statusLabel)),
            command: () => {},
          });
        }
      } else {
        for (let statusLabel of this.statusLabelToStatus.keys()) {
          this.items.push({
            id: statusLabel,
            label: this.calculateItemLabel(statusLabel, isPreviewMode),
            styleClass: isPreviewMode
              ? DealLifeCycleStepsComponent.mapItemStateToClassName(StepItemState.CONFIGURATION)
              : DealLifeCycleStepsComponent.mapItemStateToClassName(this.calculateStepItemState(statusLabel)),
            command: isPreviewMode
              ? () => {}
              : (event: any) => {
                  if (this.requestedStatusLabel == null)
                    this.sendStatusModificationRequest(this.statusLabelToStatus.get(statusLabel));
                  else this.confirmationService.displayAlertModal(`You already have a pending request`);
                },
          });
        }
      }
    }
  }
  private isDealStepsDefined() {
    return this.deal.dynamicLifeCycle.workflowDefinition.statusGroup != null;
  }
  private calculateItemLabel(statusLabel, isPreviewMode) {
    let result = statusLabel;
    const splitStatus = this.deal.dynamicLifeCycle.workflowDefinition.coInvForkStatus;
    if (isPreviewMode && splitStatus != null && splitStatus.label == statusLabel) result += '*';
    // else  if(this.requestedStatusLabel != null && this.requestedStatusLabel == statusLabel)
    //   result += ' (pending)';
    return result;
  }
  private calculateStepItemState(dealStatus: string): StepItemState {
    console.log(this.currentStatusLabel);
    let aStepItemState;
    if (this.currentStatusLabel === dealStatus) {
      this.requestedStatusLabel == null
        ? (aStepItemState = StepItemState.ACTIVE)
        : (aStepItemState = StepItemState.PASSED);
    } else if (this.requestedStatusLabel === dealStatus) {
      aStepItemState = StepItemState.REQUESTED;
    } else if (this.nextStatusLabelList.some((status) => status == dealStatus)) {
      aStepItemState = StepItemState.NEXT;
    } else if (
      this.statusLabelToStatus.get(dealStatus).order < this.statusLabelToStatus.get(this.currentStatusLabel).order
    ) {
      aStepItemState = StepItemState.PASSED;
    } else {
      aStepItemState = StepItemState.INACTIVE;
    }
    return aStepItemState;
  }
  private sendStatusModificationRequest(requestedStatus: any, checklistData = null) {
    const dynamicConfirmModal = this.confirmationService.displayDynamicConfirmModal(
      `Would you really want to go to ${requestedStatus.label} status`,
    );

    dynamicConfirmModal.acceptEventEmitter.subscribe(() => {
      this.dynamicDealLifeCycleService
        .submitStatusModificationRequest(this.deal.id, requestedStatus.id, checklistData)
        .subscribe(this.handleSMRResponse(requestedStatus, checklistData), (err) => {
          this.confirmationDialogService.displayAlertModal(err.error);
        });
      this.dynamicDealLifeCycleService.taskIsSubmitted.subscribe((res) => {
        this.refreshWorkflowStatus();
      });
    });
    dynamicConfirmModal.closedEventEmitter.subscribe(() => {
      if (this.updatedMandatoryFields) {
        this.updatedMandatoryFields = false;
        this.onDealStatusChange.emit();
      }
    });
  }
  private refreshWorkflowStatus() {
    if (!isNil(this.deal.id)) {
      this.pipelineService.getWorkflowDetails(this.deal.id).subscribe((res) => {
        this.deal = Object.assign(new DealOverview(), res);
        this.refreshDealLifeCycleStepsMenuItems(false);
      });
    }
  }

  private handleSMRResponse(requestedStatus: any, checklistData: any = null) {
    return async (res) => {
      console.log('handleSMRResponse');
      console.log(res);
      switch (res.response) {
        case SMRResponse[SMRResponse.NotPermittedTransition]: {
          this.confirmationService.displayAlertModal(
            `There is no transition from ${this.currentStatusLabel} to ${requestedStatus.label}`,
          );
          break;
        }
        case SMRResponse[SMRResponse.NotPermittedTransitionWithoutFund]: {
          this.confirmationService.displayAlertModal(`The transition requires a Fund`);
          break;
        }
        case SMRResponse[SMRResponse.NotPermittedTransitionWithOngoingProcess]: {
          this.confirmationService.displayAlertModal(`The transition requires all processes to be finished`);
          break;
        }
        case SMRResponse[SMRResponse.MissingTeamMembers]: {
          let msg = '';
          res.missingTeamMembers.map((teamMember) => (msg += `${teamMember.label}<br>`));
          this.confirmationService.displayAlertModal(`The transition require unfilled team members:  ${msg}`);
          break;
        }
        case SMRResponse[SMRResponse.MissingMandatoryFields]: {
          await this.getCompany();
          const windowData = {
            dealDetails: this.deal,
            company: this.company,
            unFilledList: res.missingMandatoryFields,
            iCAproval: res.icApprovalInstrumentTypeDtos,
            subICApproval: res.subICApprovalInstrumentTypeDtos,
            dynamicCompanyKeyDateDto: res.dynamicCompanyKeyDateDto,
            dynamicDealMainTermDto: res.dynamicDealMainTermDto,
            customKeyFigureFields: res.customKeyFigureFields ? res.customKeyFigureFields : [],
            customValuationAtEntryFields: res.customValuationAtEntryFields ? res.customValuationAtEntryFields : [],
            customOtherDealInfoFields: res.customOtherDealInfoFields ? res.customOtherDealInfoFields : [],
            customDealOverviewFields: res.customDealOverviewFields ? res.customDealOverviewFields : [],
          };
          if (this.updatedMandatoryFields) {
            this.updatedMandatoryFields = false;
            this.onDealStatusChange.emit();
          }
          this.windowService
            .openWindowDeprecated(FillMandatoryFieldsComponent, windowData, MONDATORY_FIELDS_CONFIG)
            .then((window) =>
              window.onDataChange.subscribe((value) => {
                this.updatedMandatoryFields = true;
                this.sendStatusModificationRequest(requestedStatus, checklistData);
              }),
            );
          break;
        }
        case SMRResponse[SMRResponse.RequireChecklist]: {
          this.saveCustomChecklist(requestedStatus, res.checklistInstance, res.checklistData);
          break;
        }
        case SMRResponse[SMRResponse.RequestSent]: {
          this.requestedStatusLabel = requestedStatus.label;
          this.processInstanceService.emitRefreshProcess();
          this.initDealLifeCycleStepsMenuItems(this.isPreviewMode);
          break;
        }
        case SMRResponse[SMRResponse.ProcessLanched]: {
          this.requestedStatusLabel = requestedStatus.label;
          this.processInstanceService.emitRefreshProcess();
          this.initDealLifeCycleStepsMenuItems(this.isPreviewMode);
          break;
        }
        case SMRResponse[SMRResponse.RequestSentAndAutoValidated]: {
          this.currentStatusLabel = requestedStatus.label;
          this.processInstanceService.emitRefreshProcess();
          this.initDealLifeCycleStepsMenuItems(this.isPreviewMode);
          this.refreshTasksCounter();
          this.onDealStatusChange.emit();
        }
      }
    };
  }
  saveCustomChecklist(requestedStatus: any, checklistInstance: ChecklistInstance, checklistData: ChecklistData) {
    const data = {
      checklistInstance,
      workflowInstanceId: this.deal.dynamicLifeCycle.workflowInstance.id,
      dealId: this.deal.id,
      requestedStatusId: requestedStatus.id,
      mode: ChecklistDataContext.Request_Mode,
      deal: this.deal,
      checkListData: checklistData,
    };
    let title = checklistData.id == null ? 'Checklist ' : 'Checklist refinement ';
    this.windowService
      .openWindowDeprecated(
        ChecklistComponent,
        data,
        this.windowConfigService.createConfig(LARGE, title + checklistInstance.checklistMetaData.name),
      )
      .then((window) =>
        window.onDataChange.subscribe((checklistData) => {
          if (checklistData != null) {
            this.sendStatusModificationRequest(requestedStatus, checklistData);
          }
        }),
      );
  }
}
