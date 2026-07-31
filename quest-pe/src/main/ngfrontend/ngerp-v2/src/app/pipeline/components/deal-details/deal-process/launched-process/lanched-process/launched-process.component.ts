import {
  Component,
  ElementRef,
  EventEmitter,
  OnDestroy,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { ProcessInstanceService } from 'src/app/pipeline/services/process-instance.service';
import { ReachedStep } from 'src/app/pipeline/models/reached-step';
import { ReachedArtifact } from 'src/app/pipeline/models/reached-artifact';
import { isNil, isUndefined } from 'lodash';
import { ConfirmationDialogService } from 'window-lib';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { Subscription } from 'rxjs';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';
import { TasksService } from 'src/app/tasks/services/tasks.service';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { FillMandatoryFieldsComponent } from 'src/app/pipeline/components/fill-mandatory-fields/fill-mandatory-fields.component';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-launched-process',
  templateUrl: './launched-process.component.html',
  styleUrls: ['./launched-process.component.css'],
})
export class LaunchedProcessComponent extends AuditComponent implements OnInit, OnDestroy {
  @Output() closeEvent = new EventEmitter();
  process: any = {};
  processInstance: any = { processInstanceReachedSteps: [] };
  selectedStep: ReachedStep = new ReachedStep();
  steps: any = [];
  artifacts: any = [];
  reachedArtifactList: any = [];
  lastReachedRank: number = 0;
  reachedSteps: ReachedStep[] = [];
  unreachedSteps: ReachedStep[] = [];
  processLabel: string;
  translateData: any;
  processFieldsFormComponent: FillMandatoryFieldsComponent;
  selectStepDefenition: any;
  @ViewChild('FillMandatoryFieldsFormContainer', { read: ViewContainerRef })
  fillMandatoryFieldsFormContainer: ViewContainerRef;
  private subscription: Subscription = new Subscription();

  constructor(
    private moduleLoadService: ModuleLoadService,
    private tasksService: TasksService,
    private processInstanceService: ProcessInstanceService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    private featureToggleService: FeatureToggleService,
    private translateService: TranslateService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    this.translateService.get('WORKFLOW').subscribe((res) => {
      this.translateData = res;
    });
  }

  async ngOnInit() {
    this.subscription.add(
      this.processInstanceService.$refreshProcess.subscribe(() => {
        this.ngOnInit();
      }),
    );

    console.log(this.processInstanceService.$refreshProcess);
    this.process = this.data.process;
    console.log('async ngOnInit()', this.process);
    if (!this.data.readOnly) {
      await this.processInstanceService
        .getProcessInstance(this.process.id)
        .toPromise()
        .then((res) => {
          this.reachedSteps = [];
          this.processInstance = res;
          console.log(res);
          this.lastReachedRank =
            this.processInstance.processInstanceReachedSteps[
              this.processInstance.processInstanceReachedSteps.length - 1
            ].rank;
          this.processInstance.processDefinitionDto.processStepList.forEach((element) => {
            this.reachedSteps.push(element);
          });
          let reachedRanks: number[] = this.reachedSteps.map((reached) => reached.rank);
          this.processInstance.processInstanceReachedSteps.forEach((element) => {
            let type: string = this.reachedSteps[reachedRanks.indexOf(element.rank)].type;
            console.log(type);
            this.reachedSteps[reachedRanks.indexOf(element.rank)] = new ReachedStep(
              element.stepId,
              element.rank,
              element.stepName,
              element.stepName,
              element.state,
              element.reachedArtifactList,
            );
            this.reachedSteps[reachedRanks.indexOf(element.rank)].type = type;
            if (type == 'MANDATORY_FIELDS_fORM') {
              this.reachedSteps[reachedRanks.indexOf(element.rank)].dealDetails = element.dealDetails;
              this.reachedSteps[reachedRanks.indexOf(element.rank)].companyDetails = element.companyDetails;
              this.reachedSteps[reachedRanks.indexOf(element.rank)].submissionDate = element.submissionDate;
              this.reachedSteps[reachedRanks.indexOf(element.rank)].validationDate = element.validationDate;
              this.reachedSteps[reachedRanks.indexOf(element.rank)].assigneeName = element.assigneeName;
              this.reachedSteps[reachedRanks.indexOf(element.rank)].validatorName = element.validatorName;

              console.log(this.reachedSteps[reachedRanks.indexOf(element.rank)]);
            }
            if (type == 'CHECKLIST') {
              this.reachedSteps[reachedRanks.indexOf(element.rank)].submissionDate = element.submissionDate;
              this.reachedSteps[reachedRanks.indexOf(element.rank)].validationDate = element.validationDate;
              this.reachedSteps[reachedRanks.indexOf(element.rank)].assigneeName = element.assigneeName;
              this.reachedSteps[reachedRanks.indexOf(element.rank)].validatorName = element.validatorName;
            }
            if (type == 'VALIDATION') {
              this.reachedSteps[reachedRanks.indexOf(element.rank)].validationDate = element.validationDate;
              this.reachedSteps[reachedRanks.indexOf(element.rank)].validatorName = element.validatorName;
              this.reachedSteps[reachedRanks.indexOf(element.rank)].comment = element.comment;
            }
          });
        });
    }

    this.processLabel = this.translateData.WORKFLOW_PROCESS;
  }

  setItems() {
    this.process = this.data.processInstance.processInstanceSummaryDto;
    this.processInstance = this.data.processInstance.processLaunchedInstanceDto;
    this.lastReachedRank = this.process.reachedStepList.length;

    this.reachedSteps = [];
    let i = 1;

    this.processInstance.processInstanceReachedSteps.forEach((element) => {
      this.reachedSteps.push(
        new ReachedStep(
          element.stepId,
          i,
          element.stepName,
          element.stepName,
          element.state,
          element.reachedArtifactList,
          element.onGoingRequest.validators,
          element.comment,
        ),
      );
      i++;
    });
    this.unreachedSteps.forEach((element) => {
      this.reachedSteps.push(element);
    });
  }

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }

  refreshCurrentItem(step: ReachedStep) {
    this.fillMandatoryFieldsFormContainer.detach();
    this.selectStepDefenition = this.process.processDefinition.processStepList.find((el) => el.rank == step.rank);
    console.log(this.selectStepDefenition);
    if (isNil(step.stepId)) step.stepId = step.id;
    this.artifacts = [];
    this.selectedStep = step;
    if (this.data.readOnly) {
      this.processInstance = this.data.processInstance.processLaunchedInstanceDto;
      if (
        !isUndefined(
          this.processInstance.processInstanceReachedSteps.find((el) => el.stepName == this.selectedStep.label),
        )
      ) {
        this.reachedArtifactList = this.processInstance.processInstanceReachedSteps.find(
          (el) => el.stepName == this.selectedStep.label,
        ).reachedArtifactList;
      }
      this.reachedArtifactList.forEach((element) => {
        this.artifacts.push(element.versionDto);
      });
    } else {
      if (
        !isUndefined(
          this.processInstance.processInstanceReachedSteps.find((el) => el.stepName == this.selectedStep.label),
        )
      ) {
        this.reachedArtifactList = this.processInstance.processInstanceReachedSteps.find(
          (el) => el.stepName == this.selectedStep.label,
        ).reachedArtifactList;
      }
      this.reachedArtifactList.forEach((element) => {
        this.artifacts.push(element.versionDto);
      });
      if (this.selectedStep.type == 'MANDATORY_FIELDS_fORM') {
        this.insertFieldFormComponent();
      }
    }
  }

  onTabChange() {}

  cancel() {
    this.closeEvent.emit();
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

  pauseProcessInstance(process) {
    this.confirmationDialogService
      .displayConfirmModal(`Do you want to pause this ${this.processLabel} instance ?`)
      .subscribe(() => {
        this.processInstanceService.pauseProcessInstance(process.id).subscribe(() => {
          this.process.state = 'PAUSED';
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
          this.process.state = 'IN_PROGRESS';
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
          this.process.state = 'DEAD';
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
      case 'OnGoing':
        return 'fa fa-refresh response-item';
      case 'Current':
        return 'fa fa-refresh response-item';
      case 'Pending':
        return 'fa fa-refresh response-item';
      case 'Refused':
        return 'fa fa-times response-item';
      case 'Obsolete':
        return 'fa fa-ban response-item';
      case 'Waiting':
        return 'fa fa-refresh response-item';
      case 'Validated':
        return 'fa fa-check response-item';
      case 'Finished':
        return 'fa fa-check response-item';
      case 'Skipped':
        return 'fa fa-check response-item';
    }
  }

  responseClassMap(state: string): string {
    switch (state) {
      case 'OnGoing':
        return 'refresh';
      case 'Pending':
        return 'refresh';
      case 'Refused':
        return 'times';
      case 'Obsolete':
        return 'ban';
      case 'Waiting':
        return 'refresh';
      case 'Validated':
        return 'check';
      case 'Finished':
        return 'check';
      case 'Skipped':
        return 'check';
    }
  }

  insertFieldFormComponent() {
    this.moduleLoadService.loadModule(FillMandatoryFieldsComponent).then(() => {
      let reachedStep = this.reachedSteps.filter((rs) => rs.rank == this.selectStepDefenition.rank)[0];
      let processMandatoryFieldsDef: any = this.selectStepDefenition.processMandatoryFieldsDefinition;
      let dealDetails: any = this.selectedStep.dealDetails;
      let companyDetails: any = this.selectedStep.companyDetails;
      let unFilledList: any = processMandatoryFieldsDef.mandatoryFields;
      let iCAproval: any = processMandatoryFieldsDef.dynamicICApprovalMandatoryFields;
      let subICApproval: any = processMandatoryFieldsDef.dynamicSubICApprovalMandatoryFields;
      let dynamicCompanyKeyDateDto: any = processMandatoryFieldsDef.dynamicCompanyKeyDatesMandatoryFields;
      let dynamicDealMainTermDto: any = processMandatoryFieldsDef.dealMainTermsMandatoryFields;
      let customKeyFigureFields: any = processMandatoryFieldsDef.customKeyFigureFields;
      let customOtherDealInfoFields: any = processMandatoryFieldsDef.customOtherDealInfoFields;
      let customValuationAtEntryFields: any = processMandatoryFieldsDef.customValuationAtEntryFields;
      let customDealOverviewFields: any = processMandatoryFieldsDef.customDealOverviewFields;
      let submissionDate: any = reachedStep.submissionDate;
      let assigneeName: any = reachedStep.assigneeName;
      let validationDate: any = reachedStep.validationDate;
      let validatorName: any = reachedStep.validatorName;

      const worlflowDetails = {
        requestedStatus: null,
        dynamicLifeCycle: { workflowDefinition: null, workflowInstance: { currentStatus: { label: null } } },
      };
      if (!isNil(companyDetails.countriesOfOperations))
        dealDetails.countriesOfOperations = companyDetails.countriesOfOperations;
      const windowData = {
        deal: dealDetails,
        dealDetails,
        company: companyDetails,
        relatedValidationTaskId: null,
        relatedTaskId: null,
        unFilledList,
        iCAproval,
        subICApproval,
        dynamicCompanyKeyDateDto,
        dynamicDealMainTermDto,
        customKeyFigureFields,
        customOtherDealInfoFields,
        customValuationAtEntryFields,
        customDealOverviewFields,
        viewStepContext: true,
        submissionDate,
        assigneeName,
        validationDate,
        validatorName,
      };
      const fillMandatoryFieldsFormFactory =
        this.moduleLoadService.cfr.resolveComponentFactory(FillMandatoryFieldsComponent);
      console.log(windowData);

      const fillMandatoryFieldsFormComponent = fillMandatoryFieldsFormFactory.create(
        this.fillMandatoryFieldsFormContainer.parentInjector,
      );
      fillMandatoryFieldsFormComponent.instance.data = windowData;
      fillMandatoryFieldsFormComponent.instance.dataChangeEvent.subscribe(() => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
      this.processFieldsFormComponent = fillMandatoryFieldsFormComponent.instance;
      this.fillMandatoryFieldsFormContainer.insert(fillMandatoryFieldsFormComponent.hostView);
    });
  }
}
