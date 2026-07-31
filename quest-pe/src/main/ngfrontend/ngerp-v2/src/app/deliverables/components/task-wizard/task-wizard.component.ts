import { Component, ComponentFactoryResolver, ComponentRef, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { TaskMainInformationComponent } from '../task-main-information/task-main-information.component';
import { TaskTemplateSelectionComponent } from '../task-template-selection/task-template-selection.component';
import { TaskPeriodSelectionComponent } from '../task-period-selection/task-period-selection.component';
import { TaskCompanySelectionComponent } from '../task-company-selection/task-company-selection.component';
import { TaskPreSendingParamsComponent } from '../task-pre-sending-params/task-pre-sending-params.component';
import { TaskValidationParamsComponent } from '../task-validation-params/task-validation-params.component';
import { Window, ConfirmationDialogService } from 'window-lib';
import { DeliverableTask } from '../../models/deliverable-task';
import { TaskWizardService } from '../../services/task-wizard-service';
import { DeliverableTaskService } from '../../services/deliverable-task.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-task-wizard',
  templateUrl: './task-wizard.component.html',
  styleUrls: ['./task-wizard.component.css'],
})
export class TaskWizardComponent extends Window implements OnInit {
  @ViewChild('container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  private componentStepList: { componentRef: any; label: string }[] = [];
  translateData: any;
  task: DeliverableTask = new DeliverableTask();
  steps: any;
  active = 0;
  currentComponent: ComponentRef<any>;
  constructor(
    private cfr: ComponentFactoryResolver,
    private wizardService: TaskWizardService,
    private deliverableTaskService: DeliverableTaskService,
    private confirmationDialogService: ConfirmationDialogService,
    private translateService: TranslateService,
  ) {
    super();

    this.translateService.get('DELIVRABLES').subscribe((res) => {
      this.translateData = res;
    });

    this.componentStepList = [
      { componentRef: TaskMainInformationComponent, label: this.translateData.TASK_DESCRIPTION },
      { componentRef: TaskTemplateSelectionComponent, label: this.translateData.TEMPLATES },
      { componentRef: TaskPeriodSelectionComponent, label: this.translateData.PERIODS },
      { componentRef: TaskCompanySelectionComponent, label: this.translateData.COMPANIESS },
      { componentRef: TaskPreSendingParamsComponent, label: this.translateData.PRE_SENDING },
      { componentRef: TaskValidationParamsComponent, label: 'Validation' },
    ];
    this.steps = this.componentStepList;
  }

  ngOnInit() {
    this.currentComponent = this.inject(this.componentStepList[this.active].componentRef);
  }

  previous() {
    if (this.currentComponent.componentType == TaskPeriodSelectionComponent) {
      TaskWizardService.manageTemplateAutoSelectLabel(this.task, this.steps, this.active);
      if (this.task.templateSelectionStrategy == 'AutoSelect') {
        this.active--;
      }
    }
    this.active--;
    this.currentComponent = this.inject(this.componentStepList[this.active].componentRef);
  }

  next() {
    if (this.currentComponent.componentType == TaskMainInformationComponent) {
      TaskWizardService.manageTemplateAutoSelectLabel(this.task, this.steps, this.active);
      if (this.task.templateSelectionStrategy == 'AutoSelect') {
        this.active++;
      }
    }
    this.active++;
    this.currentComponent = this.inject(this.componentStepList[this.active].componentRef);
  }

  generateMessage(errorMessage: string, fieldName: string, stepName: string) {
    errorMessage = errorMessage.replace('${fieldName}', fieldName);
    return errorMessage.replace('${stepName}', stepName);
  }

  save() {
    if (this.task.name == undefined || this.task.name == '') {
      this.confirmationDialogService.displayAlertModal(
        this.generateMessage(
          this.translateData.ERROR_MESSAGE,
          this.translateData.TASK_LABEL,
          this.translateData.TASK_DESCRIPTION,
        ),
      );
      return;
    }
    if (this.task.templateList.length == 0 && this.task.templateSelectionStrategy !== 'AutoSelect') {
      this.confirmationDialogService.displayAlertModal(
        this.generateMessage(this.translateData.ERROR_MESSAGE, 'Selected', this.translateData.TEMPLATES),
      );
      return;
    }
    if (this.task.scenarioPeriods.length == 0) {
      this.confirmationDialogService.displayAlertModal(
        this.generateMessage(
          this.translateData.ERROR_MESSAGE,
          this.translateData.PERIOD_IDENTIFIERS,
          this.translateData.PERIODS,
        ),
      );
      return;
    }
    if (this.task.sentToCompanies.length == 0 && this.task.includedCompanies.length == 0) {
      this.confirmationDialogService.displayAlertModal(
        this.generateMessage(
          this.translateData.ERROR_MESSAGE,
          this.translateData.INCLUDED_COMPANIES,
          this.translateData.COMPANIESS,
        ),
      );
      return;
    }
    if (this.task.includedUsersBeforeSending == undefined) {
      this.confirmationDialogService.displayAlertModal(
        this.generateMessage(
          this.translateData.ERROR_MESSAGE,
          this.translateData.PRE_SENDING_TASKS_VALIDATORS,
          this.translateData.PRE_SENDING,
        ),
      );
      return;
    }
    if (this.task.includedUsersAfterSending == undefined && !this.task.validationResponsiblesChecked) {
      this.confirmationDialogService.displayAlertModal(
        this.generateMessage(
          this.translateData.ERROR_MESSAGE,
          this.translateData.INCLUDED_DELIVERABLE_VALIDATORS,
          'Validation',
        ),
      );
      return;
    }
    if (this.task.validationResponsiblesChecked) {
      this.deliverableTaskService.checkCreationTask(this.task).subscribe((res) => {
        if (!res) {
          this.confirmationDialogService.displayAlertModal(
            this.translateData.SOME_COMPANIES_ARE_MISSING_DELIVERABLE_VALIDATORS,
          );
          return;
        }
        this.deliverableTaskService.saveTask(this.task).subscribe((res) => {
          this.dataChangeEvent.emit();
          this.closeEvent.emit();
        });
      });
    } else {
      this.deliverableTaskService.saveTask(this.task).subscribe((res) => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
    }
  }

  stepChangedHandler(step: any) {
    let stepIndex = this.componentStepList.indexOf(step);
    if (stepIndex === 1 && this.task.templateSelectionStrategy == 'AutoSelect') return;
    this.active = stepIndex;
    this.currentComponent = this.inject(step.componentRef);
  }

  inject(componentRef): ComponentRef<{}> {
    if (this.container != undefined) {
      this.container.clear();
      const factory = this.cfr.resolveComponentFactory(componentRef);
      const component: ComponentRef<any> = factory.create(this.container.injector);
      component.instance.task = this.task;
      this.container.insert(component.hostView);
      return component;
    }
  }
}
