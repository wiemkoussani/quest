import { Component, OnInit } from '@angular/core';
import { Window, ConfirmationDialogService, WindowService, WindowConfigService } from 'window-lib';
import { ObsoleteSelectionComponent } from '../obsolete-selection/obsolete-selection.component';
import { isUndefined } from 'lodash';
import { ReachedStep } from 'src/app/pipeline/models/reached-step';
import { TasksService } from '../../../services/tasks.service';

class ValidationArtifactTaskBody {
  id: number;
  processInstanceId: number;
  reachedStepId: number;
  dealName: string;
  processName: string;
  processDescription: string;
  stepName: string;
  asigneeName: string;

  currentStepRank: number;
  totalProcessStep: number;
  stepDescription: string;
  artifactName: string;
  requiredArtifact: boolean;
  documentList: any[];
  comment: string;
}

@Component({
  selector: 'app-process-validate-artifact-task',
  templateUrl: './process-validate-artifact-task.component.html',
  styleUrls: ['./process-validate-artifact-task.component.css'],
})
export class ProcessValidateArtifactTaskComponent extends Window implements OnInit {
  taskDetails: ValidationArtifactTaskBody = new ValidationArtifactTaskBody();
  documentsInput: any[] = [];
  lastReachedRank: number;
  reachedSteps: ReachedStep[] = [];
  processInstance: any = [];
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
    this.tasksService.getValidateArtifactProcessTask(this.data.validationArtifactTaskId).subscribe((res) => {
      this.taskDetails = res;
      this.documentsInput = this.taskDetails.documentList;
      this.lastReachedRank = res.currentStepRank;
    });
    this.tasksService.getProcessInstanceByValidationTask(this.data.validationArtifactTaskId).subscribe((res) => {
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
  validate() {
    this.tasksService.respondToValidateArtifactTask({ id: this.taskDetails.id, valid: true }).subscribe(() => {
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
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
            const obsoleteElements = {
              obsoleteSteps: [],
              obsoleteArtifacts: [],
              rejectedValidationArtifactId: null,
              reasonOfRejection: null,
            };
            obsoleteElements.obsoleteSteps = [];
            obsoleteElements.obsoleteArtifacts = [];
            res.selectedNodes.map((selection) => {
              console.log(selection);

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
                if (obsoleteElements.obsoleteSteps.indexOf(selection.parent.data.id) == -1)
                  obsoleteElements.obsoleteSteps.push(selection.parent.data.id);
              }
            });
            console.log({ id: this.taskDetails.id, obsoleteElements });
            obsoleteElements.rejectedValidationArtifactId = this.taskDetails.id;
            obsoleteElements.reasonOfRejection = res.reasonOfRejection;
            this.tasksService.startAmendment(this.taskDetails.processInstanceId, obsoleteElements).subscribe(() => {
              this.dataChangeEvent.emit('Rejection');
              this.closeEvent.emit();
            });
          }),
        );
    });
  }
}
