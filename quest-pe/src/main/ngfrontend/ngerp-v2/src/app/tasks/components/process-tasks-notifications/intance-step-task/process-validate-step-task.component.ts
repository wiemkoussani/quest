import { Component, OnInit } from '@angular/core';
import { Window, ConfirmationDialogService, WindowService, WindowConfigService } from 'window-lib';
import { TasksService } from '../../../services/tasks.service';
import { ObsoleteSelectionComponent } from '../obsolete-selection/obsolete-selection.component';
import { isUndefined } from 'lodash';
import { ReachedStep } from 'src/app/pipeline/models/reached-step';
@Component({
  selector: 'app-process-validate-step-task',
  templateUrl: './process-validate-step-task.component.html',
  styleUrls: ['./process-validate-step-task.component.css'],
})
export class ProcessValidateStepTaskComponent extends Window implements OnInit {
  taskDetails: ValidationStepTaskBody = new ValidationStepTaskBody();
  lastReachedRank: number;
  reachedSteps: ReachedStep[] = [];
  processInstance: any = [];
  comment: string;
  footerShown: boolean = true;

  constructor(
    private tasksService: TasksService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {
    super();
  }

  ngOnInit() {
    this.tasksService.getValidateStepProcessTask(this.data.validationStepTaskId).subscribe((res) => {
      this.taskDetails = res;
      console.log(res);

      this.lastReachedRank = res.currentStepRank;
    });
    this.tasksService.getProcessInstanceByValidationStepTask(this.data.validationStepTaskId).subscribe((res) => {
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
  cancel() {
    this.closeEvent.emit();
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
                this.tasksService.respondToStepArtifactTask({ id: this.taskDetails.id, valid: false }).subscribe(() => {
                  this.dataChangeEvent.emit('Rejection');
                  this.closeEvent.emit();
                });
              });
            } else {
              const obsoleteElements = {
                obsoleteSteps: [],
                obsoleteArtifacts: [],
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
              obsoleteElements.rejectedValidationStepId = this.taskDetails.id;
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
  validate() {
    this.tasksService
      .respondToStepArtifactTask({ id: this.taskDetails.id, valid: true, comment: this.comment })
      .subscribe(() => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
  }
}
class ValidationStepTaskBody {
  id: number;
  processInstanceId: number;
  reachedStepId: number;
  dealName: string;
  processName: string;
  processDescription: string;
  stepName: string;
  currentStepRank: number;
  totalProcessStep: number;
  stepDescription: string;
  reasonOfRejection: string;
}
