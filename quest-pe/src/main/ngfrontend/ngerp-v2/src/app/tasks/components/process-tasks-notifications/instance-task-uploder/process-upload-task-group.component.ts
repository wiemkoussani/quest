import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { TasksService } from '../../../services/tasks.service';
import { Window } from 'window-lib';
import { UploadTaskRequiredArtifact } from '../../../models/uploadTaskRequiredArtifact';
import { UploadArtifactTaskBody } from '../../../models/upload-artifact-task-body';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ReachedStep } from 'src/app/pipeline/models/reached-step';
import { SearchService } from 'src/app/utils/services/search.service';
import { DocumentSourceDto } from 'src/app/documents/models/documentSourceDto';
import { DocumentsService } from 'src/app/documents/services/documents.service';

@Component({
  selector: 'app-process-upload-task-group',
  templateUrl: './process-upload-task-group.component.html',
  styleUrls: ['./process-upload-task-group.component.css'],
})
export class ProcessUploadTaskGroupComponent extends Window implements OnInit {
  taskDetails: UploadTaskRequiredArtifact = new UploadTaskRequiredArtifact();
  lastReachedRank: number;
  reachedSteps: ReachedStep[] = [];
  processInstance: any = [];
  footerShown: boolean = true;
  @Output() onUploadFinished: EventEmitter<any> = new EventEmitter();
  relatedTo: any;
  documentSources: any[] = [];
  dealDocumentSource: any;
  constructor(
    private tasksService: TasksService,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
    public documentService: DocumentsService,
  ) {
    super();
  }

  uploadFinished(event) {
    this.onUploadFinished.emit(event);
  }
  // uploadFinishedEvent($event) {
  //   this.documents.forEach((file) => {
  //     file.relatedTo = [];
  //     if (this.relatedTo) {
  //       if (Array.isArray(this.data.relatedToEntity)) {
  //         file.relatedTo = [...this.data.relatedToEntity];
  //       } else {
  //         file.relatedTo.push(this.data.relatedToEntity);
  //       }
  //     }
  //     if (this.data && this.data.documentSource) {
  //       file.documentSource = this.data.documentSource;
  //     }
  //   });
  // }
  ngOnInit() {
    this.tasksService.getUploadTasksGroupedByProcessStep(this.data.uploadArtifactTaskIdList).subscribe((res) => {
      this.taskDetails = res;
      this.lastReachedRank = res.currentStepRank;
      console.log(this.lastReachedRank);
      this.initRelatedTo(res);
      this.getDealDocumentSources();
    });
    this.tasksService.getProcessState(this.data.uploadArtifactTaskIdList[0]).subscribe((res) => {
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
  initRelatedTo(res) {
    let ids = [];
    if (res && res.companyId) ids.push(res.companyId);
    if (res && res.fundsIds) ids.push(...res.fundsIds);
    this.searchService.getEntitiesByIds(ids).subscribe((res) => {
      this.relatedTo = res;
    });
  }
  getDealDocumentSources() {
    let sourceRelated = new DocumentSourceDto('DEAL', null);
    this.documentService.getDocumentsSources(sourceRelated).subscribe((res) => {
      console.log(res);
      this.documentSources = res;
      this.dealDocumentSource = this.documentService.findBySectionName(
        this.documentSources,
        'DEAL.DEAL_ITEMS.DOCUMENTS',
      );
    });
  }
  cancel() {
    this.closeEvent.emit();
  }

  save() {
    const reqStack = this.taskDetails.artifactToUploadList.filter(
      (artifact) =>
        (artifact.documentDtoList != null && artifact.documentDtoList.length > 0) ||
        artifact.isSkipped ||
        artifact.required,
    );
    if (this.sendUploadResponse(reqStack)) {
      this.closeEvent.emit();
    }
  }

  private sendUploadResponse(reqStack: UploadArtifactTaskBody[]): boolean {
    if (reqStack.length == 0) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        '`Documents had been added successfuly`',
        'Success',
      );
      this.dataChangeEvent.emit();
      return true;
    }
    const artifact = reqStack.pop();
    const uploadArtifactResponse: UploadArtifactResponse = new UploadArtifactResponse();
    if (artifact.documentDtoList != null && artifact.documentDtoList.length > 0) {
      uploadArtifactResponse.dealId = this.taskDetails.dealId;
      uploadArtifactResponse.uploaderId = this.taskDetails.teamMemberInstanceId;
      uploadArtifactResponse.uploadArtifactTaskId = artifact.uploadArtifactTaskId;
      uploadArtifactResponse.comment = artifact.comment;
      uploadArtifactResponse.documentIdList = artifact.documentDtoList.map((document) => document.id);
      uploadArtifactResponse.skipped = false;
      console.log(uploadArtifactResponse);
    } else {
      if (artifact.required && !artifact.isSkipped) {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          `Document ${artifact.name} is required`,
          'Failed',
        );
        return false;
      }
      uploadArtifactResponse.dealId = this.taskDetails.dealId;
      uploadArtifactResponse.uploaderId = this.taskDetails.teamMemberInstanceId;
      uploadArtifactResponse.uploadArtifactTaskId = artifact.uploadArtifactTaskId;
      uploadArtifactResponse.comment = null;
      uploadArtifactResponse.documentIdList = [];
      uploadArtifactResponse.skipped = true;
      console.log(uploadArtifactResponse);
    }
    this.tasksService.respondToUploadTask(uploadArtifactResponse).subscribe(() => {
      this.sendUploadResponse(reqStack);
    });
  }
}
export class UploadArtifactResponse {
  uploadArtifactTaskId: number;
  documentIdList: number[];
  comment: string;
  uploaderId: number;
  dealId: number;
  skipped: boolean;
}
