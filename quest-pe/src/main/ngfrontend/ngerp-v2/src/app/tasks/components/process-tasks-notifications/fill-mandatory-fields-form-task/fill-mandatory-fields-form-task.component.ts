import { Component, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { FillMandatoryFieldsComponent } from 'src/app/pipeline/components/fill-mandatory-fields/fill-mandatory-fields.component';
import { DealOverview } from 'src/app/pipeline/models/deal-overview';
import { ReachedStep } from 'src/app/pipeline/models/reached-step';
import { SpecificTaskTypeEnum } from 'src/app/tasks/models/specific-task-type.enum';
import { TasksService } from 'src/app/tasks/services/tasks.service';
import { Window, ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { isNil, isUndefined } from 'lodash';
import { ObsoleteSelectionComponent } from '../obsolete-selection/obsolete-selection.component';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';

@Component({
  selector: 'app-fill-mandatory-fields-form-task',
  templateUrl: './fill-mandatory-fields-form-task.component.html',
  styleUrls: ['./fill-mandatory-fields-form-task.component.css'],
})
export class FillMandatoryFieldsFormTaskComponent extends Window implements OnInit {
  taskDetails: FillMandatoryFieldsFormTaskBody = new FillMandatoryFieldsFormTaskBody();
  lastReachedRank: number;
  reachedSteps: ReachedStep[] = [];
  processInstance: any = [];
  footerShown: boolean = true;
  comment: string;
  processFieldsFormComponent: FillMandatoryFieldsComponent;
  hasMandatoryFieldsToFill: boolean = false;

  @ViewChild('FillMandatoryFieldsFormContainer', { read: ViewContainerRef })
  fillMandatoryFieldsFormContainer: ViewContainerRef;

  constructor(
    private moduleLoadService: ModuleLoadService,
    private tasksService: TasksService,
    private taskService: TasksService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {
    super();
  }

  ngOnInit(): void {
    console.log(this.data);
    let fields = this.data.formFields;
    this.hasMandatoryFieldsToFill =
      fields.unFilledList.length != 0 ||
      fields.iCAproval.length != 0 ||
      fields.subICApproval.length != 0 ||
      (!isNil(fields.dynamicCompanyKeyDateDto) && fields.dynamicCompanyKeyDateDto.length > 0) ||
      fields.dynamicDealMainTermDto.length != 0 ||
      fields.customKeyFigureFields.length != 0 ||
      fields.customOtherDealInfoFields.length != 0 ||
      fields.customValuationAtEntryFields.length != 0 ||
      fields.customDealOverviewFields.length != 0;
    console.log(this.hasMandatoryFieldsToFill);
    if (!isNil(this.data.fillMandatoryFieldsFormTaskId)) {
      this.tasksService.getFillFieldsFormProcessTask(this.data.fillMandatoryFieldsFormTaskId).subscribe((res) => {
        this.taskDetails = res;
        this.taskDetails.dealCompanyOverview = new DealOverview();
        this.taskDetails.workflowDefinition = res.workflowDefinitionDto;
        this.taskDetails.dealCompanyOverview.id = res.dealCompanyOverviewDto.id;
        this.taskDetails.dealCompanyOverview.company = res.dealCompanyOverviewDto.companyProfile;
        this.lastReachedRank = res.currentStepRank;
        this.insertMandatoryFieldFormComponent();
      });
      this.tasksService
        .getProcessInstanceByMandatoryFieldsFormTask(this.data.fillMandatoryFieldsFormTaskId)
        .subscribe((res) => {
          this.processInstance = res;
          this.processInstance.processDefinitionDto.processStepList.forEach((element) => {
            this.reachedSteps.push(element);
          });
          let reachedRanks: number[] = this.reachedSteps.map((reached) => reached.rank);

          this.processInstance.processInstanceReachedSteps.forEach((element) => {
            this.reachedSteps[reachedRanks.indexOf(element.rank)] = new ReachedStep(
              element.stepId,
              element.rank,
              element.stepName,
              element.stepName,
              element.state,
              element.reachedArtifactList,
            );
          });
        });
    } else if (!isNil(this.data.validationFormTaskId)) {
      this.tasksService.getValidationFieldsFormProcessTask(this.data.validationFormTaskId).subscribe((res) => {
        this.taskDetails = res;
        this.taskDetails.dealCompanyOverview = new DealOverview();
        this.taskDetails.workflowDefinition = res.workflowDefinitionDto;
        this.taskDetails.dealCompanyOverview.id = res.dealCompanyOverviewDto.id;
        this.taskDetails.dealCompanyOverview.company = res.dealCompanyOverviewDto.companyProfile;
        this.lastReachedRank = res.currentStepRank;
        this.insertValidationFieldFormComponent();
      });

      this.tasksService
        .getProcessInstanceByValidationFieldsFormTask(this.data.validationFormTaskId)
        .subscribe((res) => {
          this.processInstance = res;
          this.processInstance.processDefinitionDto.processStepList.forEach((element) => {
            this.reachedSteps.push(element);
          });
          let reachedRanks: number[] = this.reachedSteps.map((reached) => reached.rank);

          this.processInstance.processInstanceReachedSteps.forEach((element) => {
            this.reachedSteps[reachedRanks.indexOf(element.rank)] = new ReachedStep(
              element.stepId,
              element.rank,
              element.stepName,
              element.stepName,
              element.state,
              element.reachedArtifactList,
            );
          });
        });
    }
  }

  insertMandatoryFieldFormComponent() {
    console.log(this.taskDetails);
    console.log('this.data.formFields');
    console.log(this.data.formFields);
    this.moduleLoadService.loadModule(FillMandatoryFieldsComponent).then(() => {
      const worlflowDetails = {
        requestedStatus: null,
        ...this.taskDetails.dealCompanyOverview,
        dynamicLifeCycle: {
          workflowDefinition: this.taskDetails.workflowDefinition,
          workflowInstance: { currentStatus: { label: null } },
        },
      };
      const windowData = {
        relatedTaskId: this.taskDetails.id,
        dealDetails: worlflowDetails,
        deal: this.taskDetails.dealDetailsDto,
        company: this.taskDetails.companyDetailsDto,
        unFilledList: this.data.formFields.unFilledList,
        iCAproval: this.data.formFields.iCAproval,
        subICApproval: this.data.formFields.subICApproval,
        dynamicCompanyKeyDateDto: this.data.formFields.dynamicCompanyKeyDateDto,
        dynamicDealMainTermDto: this.data.formFields.dynamicDealMainTermDto,
        customKeyFigureFields: this.data.formFields.customKeyFigureFields,
        customOtherDealInfoFields: this.data.formFields.customOtherDealInfoFields,
        customValuationAtEntryFields: this.data.formFields.customValuationAtEntryFields,
        customDealOverviewFields: this.data.formFields.customDealOverviewFields,
        isCalledByFillMandatoryFieldsFromTaskComponent: true,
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

  insertValidationFieldFormComponent() {
    console.log(this.taskDetails);
    console.log(this.data.formFields);

    this.moduleLoadService.loadModule(FillMandatoryFieldsComponent).then(() => {
      const worlflowDetails = {
        requestedStatus: null,
        ...this.taskDetails.dealCompanyOverview,
        dynamicLifeCycle: {
          workflowDefinition: this.taskDetails.workflowDefinition,
          workflowInstance: { currentStatus: { label: null } },
        },
      };
      const windowData = {
        deal: this.data.formFields.dealDetails,
        company: this.data.formFields.companyDetails,
        relatedValidationTaskId: this.data.validationFormTaskId,
        relatedTaskId: this.taskDetails.id,
        dealDetails: worlflowDetails,
        unFilledList: this.data.formFields.unFilledList,
        iCAproval: this.data.formFields.iCAproval,
        subICApproval: this.data.formFields.subICApproval,
        dynamicCompanyKeyDateDto: this.data.formFields.dynamicCompanyKeyDateDto,
        dynamicDealMainTermDto: this.data.formFields.dynamicDealMainTermDto,
        customKeyFigureFields: this.data.formFields.customKeyFigureFields,
        customOtherDealInfoFields: this.data.formFields.customOtherDealInfoFields,
        customValuationAtEntryFields: this.data.formFields.customValuationAtEntryFields,
        customDealOverviewFields: this.data.formFields.customDealOverviewFields,
        isCalledByFillMandatoryFieldsFromTaskComponent: true,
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

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    if (this.data.taskType == SpecificTaskTypeEnum.FILL_MANDATORY_FIELDS_FORM_TASK) {
      const data: any = this.processFieldsFormComponent.saveDealAndCompany();
      console.log(data);

      this.taskService.validFieldsFormTask(data.taskFormFields, data.relatedTaskId).subscribe((res) => {
        if (!res['result']) {
          this.taskService.updateFieldsFormTask(data.taskFormFields, data.relatedTaskId).subscribe(
            (res) => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                'Task Validated Successfully!',
              );
              this.dataChangeEvent.emit();
              this.closeEvent.emit();
            },
            (error) => {
              this.processFieldsFormComponent.updateTaskIcApprovals();
            },
          );
        } else {
          this.processFieldsFormComponent.updateTaskIcApprovals();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'You need to fill all mandatory Fields',
            'Missed data',
          );
        }
      });
    } else {
      this.tasksService
        .respondToValidationFormTask({
          id: this.data.validationFormTaskId,
          valid: true,
        })
        .subscribe(() => {
          this.dataChangeEvent.emit();
          this.closeEvent.emit();
        });
    }
  }

  reject() {
    this.tasksService.getProcessInstanceObsoleteParameters(this.taskDetails.reachedStepId).subscribe((res) => {
      const data = {
        parameters: res.parameters,
        obsoleteSteps: res.obsoleteSteps,
        obsoleteArtifacts: res.obsoleteArtifacts,
      };
      this.windowService
        .openWindowDeprecated(
          ObsoleteSelectionComponent,
          data,
          this.windowConfigService.createConfig({ width: 900 }, 'Amend previous steps'),
        )
        .then((window) =>
          window.onDataChange.subscribe((res: any) => {
            if (res == 'rejection') {
              this.confirmationDialogService.displayConfirmModal('Do you want to reject this task ?').subscribe(() => {
                this.tasksService
                  .respondToStepArtifactTask({
                    id: this.taskDetails.id,
                    valid: false,
                  })
                  .subscribe(() => {
                    this.dataChangeEvent.emit('Rejection');
                    this.closeEvent.emit();
                  });
              });
            } else {
              const obsoleteElements = {
                obsoleteSteps: [],
                obsoleteArtifacts: [],
                rejectedValidationFormStepId: null,
                rejectedValidationStepId: null,
                reasonOfRejection: null,
              };
              obsoleteElements.obsoleteSteps = [];
              obsoleteElements.obsoleteArtifacts = [];
              console.log(res);
              res.selectedNodes.map((selection) => {
                console.log(selection.data);
                const isStep = !isUndefined(selection.data.artifacts);
                const isArtifact = isUndefined(selection.data.artifacts);
                if (isStep) {
                  const stepDoesntExist = isUndefined(
                    obsoleteElements.obsoleteSteps.find((itrStep) => itrStep.id == selection.data.id),
                  );
                  if (stepDoesntExist) {
                    obsoleteElements.obsoleteSteps.push(selection.data.id);
                  }
                } else if (isArtifact) {
                  obsoleteElements.obsoleteArtifacts.push(selection.data.id);
                  const stepDoesntExist = isUndefined(
                    obsoleteElements.obsoleteSteps.find((itrStep) => itrStep.id == selection.parent.data.id),
                  );
                  if (stepDoesntExist) {
                    obsoleteElements.obsoleteSteps.push(selection.parent.data.id);
                  }
                }
              });
              console.log({ id: this.taskDetails.id, obsoleteElements });
              obsoleteElements.rejectedValidationFormStepId = this.taskDetails.id;
              obsoleteElements.reasonOfRejection = res.reasonOfRejection;
              this.tasksService.startAmendment(this.taskDetails.processInstanceId, obsoleteElements).subscribe(() => {
                this.dataChangeEvent.emit('Rejection');
                this.closeEvent.emit();
              });
            }
          }),
        );
    });
  }
}

export class FillMandatoryFieldsFormTaskBody {
  id: number;
  processInstanceId: number;
  reachedStepId: number;
  dealName: string;
  reasonOfRejection: string;
  processName: string;
  asigneeName: string;

  processDescription: string;
  stepName: string;
  currentStepRank: number;
  totalProcessStep: number;
  stepDescription: string;
  workflowDefinition: any;
  dealCompanyOverview: DealOverview;
  dealDetailsDto: any;
  companyDetailsDto: any;
  submissionDate: Date;
}
