import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { ProcessStep } from '../../models/process-step';
import { WindowService, WindowConfigService, ConfirmationDialogService } from 'window-lib';
import { EditValidatorsComponent } from '../../../workflow/components/validators/edit-validators/edit-validators.component';
import { ProcessStepParameters } from '../process-definition-details/process-definition-details.component';
import { ObsoleteStepDefinitionComponent } from '../obsolete-step-definition/obsolete-step-definition.component';
import { isUndefined, isNil } from 'lodash';
import { AuditComponent, LARGE } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { EditMondatoryComponent } from 'src/app/workflow/components/mondatory-fields/edit-mondatory/edit-mondatory.component';
import { TranslateService } from '@ngx-translate/core';
import { TransitionItem } from '../../../workflow/models/transition-item';
import { ProcessFieldsFormDetailsComponent } from '../process-fields-form-details/process-fields-form-details.component';
import { ProcessFieldsForm } from '../../models/process-fields-form';
import { StepType } from '../../models/step-type';
import { ChecklistSelectionComponent } from 'src/app/workflow/components/transitions/checklist-selection/checklist-selection.component';
import { CustomChecklistService } from 'src/app/custom-checklist-builder/services/custom-checklist.service';
import { ProcessCheckList } from '../../models/process-check-list';

@Component({
  selector: 'app-process-step-details',
  templateUrl: './process-step-details.component.html',
  styleUrls: ['./process-step-details.component.css'],
})
export class ProcessStepDetailsComponent extends AuditComponent implements OnInit {
  @Input() data;

  @Input() step: ProcessStep;
  @Input() parameters: ProcessStepParameters;
  @Input() saveIsClicked: boolean;
  constructor(
    private customChecklistBuilder: CustomChecklistService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private translateService: TranslateService,
    private windowConfigService: WindowConfigService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }
  ngOnInit() {}

  openMandatoryFields() {
    let title: string;
    let res1: any;
    this.translateService.get('WORKFLOW').subscribe((res) => {
      res1 = res;
      title = res.WORKFLOW_ITEMS.MANDATORY_FIELDS;
    });

    this.windowService
      .openWindowDeprecated(
        EditMondatoryComponent,
        this.step.processMandatoryFieldsDefinition,
        this.windowConfigService.createConfig(LARGE, title),
      )
      .then((editMandatoryWindow) =>
        editMandatoryWindow.onDataChange.subscribe((data) => {
          if (isNil(this.step.processMandatoryFieldsDefinition))
            this.step.processMandatoryFieldsDefinition = new ProcessFieldsForm();

          this.step.processMandatoryFieldsDefinition.mandatoryFields = data.mandatoryFields;
          this.step.processMandatoryFieldsDefinition.dynamicICApprovalMandatoryFields =
            data.dynamicICApprovalMandatoryFields;
          this.step.processMandatoryFieldsDefinition.dynamicSubICApprovalMandatoryFields =
            data.dynamicSubICApprovalMandatoryFields;
          this.step.processMandatoryFieldsDefinition.dynamicCompanyKeyDatesMandatoryFields =
            data.dynamicCompanyKeyDatesMandatoryFields;
          this.step.processMandatoryFieldsDefinition.dynamicDealMainTermMandatoryFields =
            data.dynamicDealMainTermMandatoryFields;
          this.step.processMandatoryFieldsDefinition.customKeyFigureFields = data.customKeyFigureFields;
          this.step.processMandatoryFieldsDefinition.customValuationAtEntryFields = data.customValuationAtEntryFields;
          this.step.processMandatoryFieldsDefinition.customOtherDealInfoFields = data.customOtherDealInfoFields;
          this.step.processMandatoryFieldsDefinition.customDealOverviewFields = data.customDealOverviewFields;
          console.log(this.step.processMandatoryFieldsDefinition);
        }),
      );
  }

  openChecklists() {
    const transitionItem = this.step.processChecklistDefinitionDto;
    this.windowService
      .openWindowDeprecated(
        ChecklistSelectionComponent,
        { ...transitionItem, ...this.data },
        this.windowConfigService.createConfig(LARGE, 'Select Checklist '),
      )
      .then((window) => {
        window.onDataChange.subscribe((customChecklist) => {
          if (customChecklist != null) {
            this.customChecklistBuilder
              .getChecklistInstanceByChecklistMetaDataId(customChecklist.id)
              .subscribe((checklistInstance) => {
                this.step.processChecklistDefinitionDto.checklistInstance = checklistInstance;
              });
          } else {
            this.step.processChecklistDefinitionDto.checklistInstance = null;
          }
        });
      });
  }

  chooseDocumentsType() {
    this.step.type = StepType.DOCUMENTS;
    this.step.validators = [];
    this.step.processMandatoryFieldsDefinition = null;
  }
  chooseChecklistType() {
    this.step.type = StepType.CHECKLIST;
    if (isNil(this.step.processChecklistDefinitionDto))
      this.step.processChecklistDefinitionDto = new ProcessCheckList();
  }
  chooseMandatoryFieldsType() {
    this.step.type = StepType.MANDATORY_FIELDS_fORM;
    if (isNil(this.step.processMandatoryFieldsDefinition))
      this.step.processMandatoryFieldsDefinition = new ProcessFieldsForm();
  }
  openAddStepValidatorsWindow() {
    const data = {
      memberType: 'Validators',
      transitionItem: { validators: this.step.validators },
      lastTeamGroupList: this.parameters.teamGroups,
      showValidationContext: false,
    };
    console.log(data);
    this.windowService
      .openWindowDeprecated(
        EditValidatorsComponent,
        data,
        this.windowConfigService.createConfig({ width: 550 }, 'Validators'),
      )
      .then((window) =>
        window.onDataChange.subscribe((data) => {
          this.step.validators = data;
          if (this.step.validators.length > 0 && this.step.requiredValidations == 0) this.step.requiredValidations = 1;
          if (this.step.requiredValidations > data.length) this.step.requiredValidations = data.length;
        }),
      );
  }
  openSetObsoleteWindow() {
    const data = {
      parameters: this.parameters.obsoleteParameters,
      obsoleteSteps: this.step.obsoleteSteps,
      obsoleteArtifacts: this.step.obsoleteArtifacts,
    };
    this.windowService
      .openWindowDeprecated(
        ObsoleteStepDefinitionComponent,
        data,
        this.windowConfigService.createConfig({ width: 900 }, 'Obsolete Step / Document'),
      )
      .then((window) =>
        window.onDataChange.subscribe((selectedStepAndArtifactList: any[]) => {
          this.step.obsoleteSteps = [];
          this.step.obsoleteArtifacts = [];
          selectedStepAndArtifactList.map((selection) => {
            const isStep = !isUndefined(selection.data.artifacts);
            const isArtifact = isUndefined(selection.data.artifacts);
            if (
              isStep &&
              isUndefined(this.step.obsoleteSteps.find((itrStep) => itrStep.label == selection.data.label))
            ) {
              this.step.obsoleteSteps.push({ label: selection.data.label });
            } else if (isArtifact) {
              const hasParent = !isUndefined(selection.parent);
              if (hasParent) {
                this.step.obsoleteArtifacts.push({ label: selection.data.label, step: selection.parent.label });
              } else {
                const obsoleteArtifact = { label: selection.data.label, step: null };
                const selectedStepsOnly = selectedStepAndArtifactList.filter(
                  (stepOrArtifact) => stepOrArtifact.children != undefined,
                );
                obsoleteArtifact.step = selectedStepsOnly.find((step) => {
                  return step.children.find((child) => child.data.id == selection.data.id);
                }).label;
                this.step.obsoleteArtifacts.push(obsoleteArtifact);
              }
            }
          });
        }),
      );
  }
}
