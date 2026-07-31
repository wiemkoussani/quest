import { Component, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ChecklistComponent } from 'src/app/custom-checklist-builder/components/renderer/checklist/checklist.component';
import { CustomChecklistService } from 'src/app/custom-checklist-builder/services/custom-checklist.service';
import { ReachedStep } from 'src/app/pipeline/models/reached-step';
import { TasksService } from 'src/app/tasks/services/tasks.service';
import { Window, ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { isNil, isUndefined } from 'lodash';
import { ChecklistInstance } from '../../../../custom-checklist-builder/models/ChecklistInstance';
import { ChecklistData } from '../../../../custom-checklist-builder/models/ChecklistData';
import { ChecklistDataContext } from 'src/app/tasks/models/checklist-data-context.enum';
import { ObsoleteSelectionComponent } from '../obsolete-selection/obsolete-selection.component';
import { SearchService } from 'src/app/utils/services/search.service';

@Component({
  selector: 'app-checklist-task',
  templateUrl: './checklist-task.component.html',
  styleUrls: ['./checklist-task.component.css'],
})
export class ChecklistTaskComponent extends Window implements OnInit {
  taskDetails: ChecklistTaskBody = new ChecklistTaskBody();
  lastReachedRank: number;
  reachedSteps: ReachedStep[] = [];
  processInstance: any = [];
  footerShown: boolean = true;
  comment: string;
  processChecklistComponent: ChecklistComponent;
  checklistData: ChecklistData;
  validation: boolean;
  relatedTo: any;
  @ViewChild('ChecklistContainer', { read: ViewContainerRef }) checklistContainer: ViewContainerRef;

  constructor(
    private moduleLoadService: ModuleLoadService,
    private tasksService: TasksService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private customChecklistService: CustomChecklistService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    public searchService: SearchService,
  ) {
    super();
  }

  ngOnInit(): void {
    this.validation = this.data.validationChecklistTaskId == null;
    console.log(this.data);
    if (!isNil(this.data.checklistTaskId)) {
      this.tasksService.getChecklistProcessTask(this.data.checklistTaskId).subscribe((res) => {
        console.log('getChecklistProcessTask');
        console.log(res);
        this.taskDetails = res;
        this.taskDetails.workflowDefinition = res.workflowDefinitionDto;
        this.lastReachedRank = res.currentStepRank;
        this.taskDetails.checklistInstance = res.checklistInstance;
        this.initRelatedTo(res);
        this.insertChecklistComponent();
      });
      this.tasksService.getProcessInstanceByCheclistTask(this.data.checklistTaskId).subscribe((res) => {
        console.log(res);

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
    } else if (!isNil(this.data.validationChecklistTaskId)) {
      this.tasksService.getValidationChecklistProcessTask(this.data.validationChecklistTaskId).subscribe((res) => {
        this.taskDetails = res;
        this.taskDetails.workflowDefinition = res.workflowDefinitionDto;
        this.lastReachedRank = res.currentStepRank;
        this.taskDetails.checklistInstance = res.checklistInstance;
        console.log(this.taskDetails, res);

        this.insertValidationChecklistComponent();
      });
      this.tasksService
        .getProcessInstanceByValidationChecklistTask(this.data.validationChecklistTaskId)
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
            this.reachedSteps[reachedRanks.indexOf(element.rank)].submissionDate = element.submissionDate;
          });
        });
    }
  }
  initRelatedTo(res) {
    let ids = [];
    if (res && res.companyId) ids.push(res.companyId);
    if (res && res.fundId) ids.push(res.fundId);
    this.searchService.getEntitiesByIds(ids).subscribe((res) => {
      this.relatedTo = res;
    });
  }
  insertChecklistComponent() {
    console.log(this.taskDetails);
    console.log(this.data);
    if (!this.relatedTo) {
      this.initRelatedTo(this.taskDetails);
    }
    this.moduleLoadService.loadModule(ChecklistComponent).then(() => {
      const checklistWindowData = {
        taskId: this.taskDetails.id,
        checklistInstance: this.taskDetails.checklistInstance,
        mode: ChecklistDataContext.Request_Mode,
        checkListData: this.data.checklistData,
        validation: this.data.validation,
        deal: this.data.deal,
        relatedToEntity: this.relatedTo,
      };
      const checklistFactory = this.moduleLoadService.cfr.resolveComponentFactory(ChecklistComponent);

      const checklistComponent = checklistFactory.create(this.checklistContainer.parentInjector);
      checklistComponent.instance.data = checklistWindowData;
      checklistComponent.instance.dataChangeEvent.subscribe((res) => {
        this.checklistData = res;
        console.log(this.checklistData);
        if (isNil(res.saved)) {
          this.save();
        } else {
          this.dataChangeEvent.emit();
        }
        //  this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
      this.processChecklistComponent = checklistComponent.instance;
      this.checklistContainer.insert(checklistComponent.hostView);
    });
  }

  insertValidationChecklistComponent() {
    this.moduleLoadService.loadModule(ChecklistComponent).then(() => {
      console.log(this.taskDetails);
      const checklistWindowData = {
        taskId: this.taskDetails.id,
        validationTaskId: this.taskDetails.id,

        checklistInstance: this.taskDetails.checklistDataDto.checklistInstanceDto,
        checkListData: this.taskDetails.checklistDataDto,
        dealId: this.taskDetails.dealId,
        deal: this.data.deal,
        mode: 'view',
        workflowInstanceId: this.taskDetails.checklistDataDto.workflowInstanceId,
      };
      console.log(checklistWindowData);

      const checklistFactory = this.moduleLoadService.cfr.resolveComponentFactory(ChecklistComponent);

      const checklistComponent = checklistFactory.create(this.checklistContainer.parentInjector);
      checklistComponent.instance.data = checklistWindowData;
      checklistComponent.instance.dataChangeEvent.subscribe((res) => {
        this.checklistData = res;
        console.log(this.checklistData);

        this.save();
      });
      this.processChecklistComponent = checklistComponent.instance;
      this.checklistContainer.insert(checklistComponent.hostView);
    });
  }

  save() {
    console.log(this.checklistData);
    if (!isNil(this.data.checklistTaskId)) {
      this.checklistData.id == null;
      console.log(this.checklistData);
      this.tasksService
        .respondToChecklistTask(
          {
            isSkipped: false,
            checklistData: this.checklistData,
          },
          this.data.checklistTaskId,
        )
        .subscribe((res) => console.log(res));
    } else {
      this.tasksService
        .respondToValidationChecklistTask({
          id: this.data.validationChecklistTaskId,
          valid: true,
        })
        .subscribe(() => {});
    }
    this.dataChangeEvent.emit();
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
                rejectedValidationChecklistId: null,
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
              obsoleteElements.rejectedValidationChecklistId = this.taskDetails.id;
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
export class ChecklistTaskBody {
  id: number;
  processInstanceId: number;
  reachedStepId: number;
  dealName: string;
  asigneeName: string;
  dealId: number;
  processName: string;
  processDescription: string;
  stepName: string;
  currentStepRank: number;
  totalProcessStep: number;
  stepDescription: string;
  workflowDefinition: any;
  checklistInstance: ChecklistInstance;
  checklistDataDto: ChecklistData;
  reasonOfRejection: string;
  submissionDate: Date;
}
