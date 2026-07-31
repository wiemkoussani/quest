import { Component, Input, OnInit, SimpleChanges } from '@angular/core';
import { ProcessInstanceService } from 'src/app/pipeline/services/process-instance.service';
import { ConfirmationDialogService } from 'window-lib';
import { TasksService } from '../../../../../../tasks/services/tasks.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-artifact-list',
  templateUrl: './artifact-list.component.html',
  styleUrls: ['./artifact-list.component.css'],
})
export class ArtifactListComponent implements OnInit {
  @Input() artifactList: any[] = [];
  selectedArtifact: any = [];
  documentsInput: any[] = [];
  validators: any[];
  uploaders: any[];
  updateTasks: any[] = [];
  @Input() data: any;
  constructor(
    public processInstanceService: ProcessInstanceService,
    private confirmationDialogService: ConfirmationDialogService,
    private taskService: TasksService,
    private globalMessageService: GlobalMessageService,
  ) {}

  ngOnInit() {
    this.documentsInput = [];
    if (this.artifactList[0] != undefined) {
      this.selectedArtifact = this.artifactList[0];
      this.uploaders = this.selectedArtifact.onGoingRequest.uploaders;
      this.validators = this.selectedArtifact.onGoingRequest.validators;
      this.updateTasks = this.selectedArtifact.onGoingRequest.updateTasks;
      if (this.selectedArtifact.versionDto.length != 0) {
        if (
          this.selectedArtifact.versionDto[0].documents != null &&
          this.selectedArtifact.versionDto[0].documents.length > 0
        ) {
          for (let i = this.selectedArtifact.versionDto.length - 1; i >= 0; i--) {
            this.documentsInput = [...this.documentsInput, ...this.selectedArtifact.versionDto[i].documents];
          }
        }
      }
    }
  }
  ngOnChanges(changes: SimpleChanges): void {
    this.documentsInput = [];
    if (this.artifactList[0] != undefined) {
      this.selectedArtifact = this.artifactList[0];
      this.uploaders = this.selectedArtifact.onGoingRequest.uploaders;
      this.validators = this.selectedArtifact.onGoingRequest.validators;
      this.updateTasks = this.selectedArtifact.onGoingRequest.updateTasks;
    }
    this.processInstanceService.getArtifactVersions(this.selectedArtifact.id).subscribe((res) => {
      this.selectedArtifact.versionDto = res;
      if (this.selectedArtifact.versionDto.length != 0) {
        if (
          this.selectedArtifact.versionDto[0].documents != null &&
          this.selectedArtifact.versionDto[0].documents.length > 0
        ) {
          this.documentsInput = [];
          for (let i = this.selectedArtifact.versionDto.length - 1; i >= 0; i--) {
            this.documentsInput = [...this.documentsInput, ...this.selectedArtifact.versionDto[i].documents];
          }
        }
      }
      console.log({ AAAdocumentsInput: this.documentsInput });
      console.log({ AAAselectedArtifact: this.selectedArtifact });
    });
  }

  onSelectArtifact(artifact) {
    console.log({ documentsInput: this.documentsInput });
    console.log({ selectedArtifact: this.selectedArtifact });
    this.documentsInput = [];
    this.selectedArtifact = artifact;
    if (this.data.readOnly) {
      if (this.selectedArtifact.versionDto.length != 0) {
        if (
          this.selectedArtifact.versionDto[0].documents != null &&
          this.selectedArtifact.versionDto[0].documents.length > 0
        ) {
          this.documentsInput = [];
          for (let i = this.selectedArtifact.versionDto.length - 1; i >= 0; i--) {
            this.documentsInput = [...this.documentsInput, ...this.selectedArtifact.versionDto[i].documents];
          }
        }
      }
    } else {
      this.processInstanceService.getArtifactVersions(this.selectedArtifact.id).subscribe((res) => {
        this.selectedArtifact.versionDto = res;

        if (this.selectedArtifact.versionDto.length != 0) {
          if (
            this.selectedArtifact.versionDto[0].documents != null &&
            this.selectedArtifact.versionDto[0].documents.length > 0
          ) {
            for (let i = this.selectedArtifact.versionDto.length - 1; i >= 0; i--) {
              this.documentsInput = [...this.documentsInput, ...this.selectedArtifact.versionDto[i].documents];
            }
          }
        }
      });
    }
    this.uploaders = this.selectedArtifact.onGoingRequest.uploaders;
    this.validators = this.selectedArtifact.onGoingRequest.validators;
    this.updateTasks = this.selectedArtifact.onGoingRequest.updateTasks;
  }

  deleteUpdateTask(task) {
    this.confirmationDialogService.displayConfirmModal('Are you sure you want to delete this task ?').subscribe(() => {
      console.log(task);
      this.taskService.removeUpdateDocumentTask(task.editDocumentTaskId).subscribe(() => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Task had been deleted successfully',
          'Success',
        );
        this.updateTasks.splice(this.updateTasks.indexOf(task), 1);
      });
    });
  }
}
