import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { ProcessDefinition } from '../../models/process-definition';
import { ProcessStep } from '../../models/process-step';
import { Item } from '../../../utils/components/process-items/ordered-items.component';
import { TeamGroup, NotificationStatusEnum, CustomWorkflow } from 'models-lib';
import { ProcessBuilderService } from '../../services/process-builder.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { WorkflowService } from '../../../workflow/services/workflow.service';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { ProcessStepTransitionsComponent } from '../process-step-transitions/process-step-transitions.component';
import { StepType } from '../../models/step-type';
import { isNil } from 'lodash';
import { ProcessFieldsForm } from '../../models/process-fields-form';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-process-definition-details',
  templateUrl: './process-definition-details.component.html',
  styleUrls: ['./process-definition-details.component.css'],
})
export class ProcessDefinitionDetailsComponent extends AuditComponent implements OnInit {
  processDefinition: ProcessDefinition = new ProcessDefinition();
  selectedStep: ProcessStep;
  processStepsParameters: ProcessStepParameters = new ProcessStepParameters();
  invalidForm: boolean = false;
  saveIsClicked: boolean = false;
  processLabel: string;
  customWorkflowList: CustomWorkflow[] = [];
  translateData: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data;
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private processBuilderService: ProcessBuilderService,
    private globalMessageService: GlobalMessageService,
    private workflowService: WorkflowService,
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

  ngOnInit() {
    const isEditProcessMode = this.data != null;
    if (isEditProcessMode) {
      this.processDefinition = this.data.processDefinition;
      this.loadTeamDefinitionByCustomWorkflow(this.processDefinition.workflow);
    }

    this.selectedStep = this.processDefinition.processStepList.find((step) => step.rank == 1);
    this.processLabel = this.translateData.WORKFLOW_PROCESS;
    this.workflowService.getAllCustomWorkflow().subscribe((res) => {
      this.customWorkflowList = res;
      console.log(res);
    });
  }

  refreshCurrentItem(step: Item) {
    this.processStepsParameters.obsoleteParameters = this.processDefinition.processStepList.filter(
      (itrStep) => itrStep.rank < step.rank,
    );
    this.selectedStep = step;
  }

  validSave(): boolean {
    let valid = true;
    console.log('this.processDefinition.processStepList');
    console.log(this.processDefinition.processStepList);
    this.processDefinition.processStepList.forEach((processStep) => {
      console.log(processStep);

      if (
        (processStep.type == StepType.DOCUMENTS && processStep.artifacts.length == 0) ||
        (processStep.type == StepType.VALIDATION && processStep.validators.length == 0) ||
        (processStep.type == StepType.MANDATORY_FIELDS_fORM &&
          processStep.processMandatoryFieldsDefinition.assignees.length == 0) ||
        (processStep.type == StepType.CHECKLIST && processStep.processChecklistDefinitionDto.assignees.length == 0)
      ) {
        valid = false;
      }
    });
    if (this.processDefinition.processStepList.length == 0) {
      valid = false;
    }
    return valid;
  }

  configureStepsOrder() {
    this.windowService
      .openWindow(
        ProcessStepTransitionsComponent,
        { steps: this.processDefinition.processStepList },
        this.windowConfigService.createConfig({ width: 500 }, 'Process Steps Order '),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.processDefinition.processStepList = res.Steps;
        });
      });
  }

  save(valid: boolean) {
    this.saveIsClicked = true;

    if (this.checkMandatoryFieldsFormAndChecklistRequirements()) {
      if (this.validSave()) {
        if (!valid) {
          console.log('not valid');

          this.removeUselessInformation(this.processDefinition);
          if (this.processDefinition.id == null) {
            console.log(this.processDefinition);

            this.processBuilderService.saveProcessDefinition(this.processDefinition).subscribe((res) => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                `${this.processLabel} Definition saved`,
              );
              this.dataChangeEvent.emit(res);
              this.closeEvent.emit();
            });
          } else {
            this.processBuilderService.updateProcessDefinition(this.processDefinition).subscribe(
              (res) => {
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Success,
                  '`${this.processLabel} Definition updated`',
                  'Success',
                );
                this.dataChangeEvent.emit(res);
                this.closeEvent.emit();
              },
              (err) => {
                this.confirmationDialogService.displayAlertModal(`${this.processLabel} has launched instance`);
              },
            );
          }
          this.saveIsClicked = false;
        } else {
          this.invalidForm = true;
        }
      } else {
        this.confirmationDialogService.displayAlertModal('Steps documents ,assignees and validators are required');
      }
    } else {
      return;
    }
  }

  checkMandatoryFieldsFormAndChecklistRequirements() {
    let emptyForm = false;
    let missingTitle = false;
    for (let processStep of this.processDefinition.processStepList) {
      console.log(processStep);

      if (
        processStep.type == StepType.MANDATORY_FIELDS_fORM &&
        (isNil(processStep.processMandatoryFieldsDefinition.mandatoryFields) ||
          processStep.processMandatoryFieldsDefinition.mandatoryFields.length == 0) &&
        (isNil(processStep.processMandatoryFieldsDefinition.dynamicSubICApprovalMandatoryFields) ||
          processStep.processMandatoryFieldsDefinition.dynamicSubICApprovalMandatoryFields.length == 0) &&
        (isNil(processStep.processMandatoryFieldsDefinition.dynamicICApprovalMandatoryFields) ||
          processStep.processMandatoryFieldsDefinition.dynamicICApprovalMandatoryFields.length == 0) &&
        (isNil(processStep.processMandatoryFieldsDefinition.dynamicDealMainTermMandatoryFields) ||
          processStep.processMandatoryFieldsDefinition.dynamicDealMainTermMandatoryFields.length == 0) &&
        (isNil(processStep.processMandatoryFieldsDefinition.dynamicCompanyKeyDatesMandatoryFields) ||
          processStep.processMandatoryFieldsDefinition.dynamicCompanyKeyDatesMandatoryFields.length == 0) &&
        this.checkCustomMandatoryFields(processStep.processMandatoryFieldsDefinition)
      ) {
        this.confirmationDialogService.displayAlertModal(`${processStep.label}: At  least one field must be selected `);
        emptyForm = true;
        break;
      }
      if (
        processStep.type == StepType.CHECKLIST &&
        isNil(processStep.processChecklistDefinitionDto.checklistInstance)
      ) {
        this.confirmationDialogService.displayAlertModal(`${processStep.label}: Checklist must be selected `);
        emptyForm = true;
        break;
      }

      if (
        (processStep.type == StepType.MANDATORY_FIELDS_fORM &&
          (isNil(processStep.processMandatoryFieldsDefinition.label) ||
            processStep.processMandatoryFieldsDefinition.label == '')) ||
        (processStep.type == StepType.CHECKLIST &&
          (isNil(processStep.processChecklistDefinitionDto.label) ||
            processStep.processChecklistDefinitionDto.label == ''))
      ) {
        this.confirmationDialogService.displayAlertModal(`${processStep.type} Step title is required `);
        missingTitle = true;
        break;
      }
    }
    return !emptyForm && !missingTitle;
  }

  checkCustomMandatoryFields(processFieldsForm: ProcessFieldsForm) {
    return (
      (isNil(processFieldsForm.customKeyFigureFields) || processFieldsForm.customKeyFigureFields.length == 0) &&
      (isNil(processFieldsForm.customValuationAtEntryFields) ||
        processFieldsForm.customValuationAtEntryFields.length == 0) &&
      (isNil(processFieldsForm.customOtherDealInfoFields) || processFieldsForm.customOtherDealInfoFields.length == 0) &&
      (isNil(processFieldsForm.customDealOverviewFields) || processFieldsForm.customDealOverviewFields.length == 0)
    );
  }

  cancel() {
    this.closeEvent.emit();
  }

  loadTeamDefinitionByCustomWorkflow($event: any) {
    this.workflowService.getTeamDefinitionByCustomWorkflowId($event.id).subscribe((res) => {
      this.processStepsParameters.teamGroups = res.teamGroupList;
      console.log('this.processStepsParameters');
      console.log(this.processStepsParameters);
    });
  }

  isWorkflowLocked(): boolean {
    if (this.processDefinition.id != null) return true;
    if (
      this.processDefinition.processStepList.some((processStep) => {
        if (processStep.hasArtifacts) {
          processStep.artifacts.some((artifact) => {
            return artifact.validators.length > 0 || artifact.uploaders.length > 0;
          });
        } else {
          return processStep.validators.length > 0;
        }
      })
    ) {
      return true;
    }
    return false;
  }

  private removeUselessInformation(processDefinition: ProcessDefinition) {
    this.processDefinition.processStepList.map((processStep) => {
      if (processStep.type == StepType.DOCUMENTS) {
        processStep.validators = [];
        processStep.requiredValidations = 0;
        processStep.processMandatoryFieldsDefinition = null;
        processStep.processChecklistDefinitionDto = null;
      } else {
        if (processStep.type == StepType.VALIDATION) {
          processDefinition.processStepList.map((step) => {
            step.obsoleteArtifacts = step.obsoleteArtifacts.filter(
              (obsoleteArtifact) => obsoleteArtifact.step != processStep.label,
            );
          });
          processStep.artifacts = [];
          processStep.processMandatoryFieldsDefinition = null;
          processStep.processChecklistDefinitionDto = null;
        } else if (processStep.type == StepType.MANDATORY_FIELDS_fORM) {
          processStep.artifacts = [];
          processStep.validators = [];
          processStep.processChecklistDefinitionDto = null;
          processStep.requiredValidations = 0;
        } else if (processStep.type == StepType.CHECKLIST) {
          processStep.artifacts = [];
          processStep.validators = [];
          processStep.requiredValidations = 0;
          processStep.processMandatoryFieldsDefinition = null;
        }
      }
    });
  }
}

export class ProcessStepParameters {
  teamGroups: TeamGroup[];
  obsoleteParameters: ProcessStep[];

  constructor() {
    this.teamGroups = [];
    this.obsoleteParameters = [];
  }
}
