import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import { UploadArtifactTaskBody } from '../../../../models/upload-artifact-task-body';
import { TasksService } from '../../../../services/tasks.service';
import { isNil } from 'lodash';

@Component({
  selector: 'app-upload-artifact',
  templateUrl: './upload-artifact.component.html',
  styleUrls: ['./upload-artifact.component.css'],
})
export class UploadArtifactComponent implements OnInit, OnChanges {
  @Input() artifactList: UploadArtifactTaskBody[] = [];
  @Input() relatedTo;
  @Input() dealDocumentSource;
  selectedArtifact: UploadArtifactTaskBody = new UploadArtifactTaskBody();
  documentsInput: any[] = [];
  @Output() onUploadFinished: EventEmitter<any> = new EventEmitter();
  constructor() {}

  ngOnInit() {
    if (this.artifactList[0] != undefined) {
      this.selectedArtifact = this.artifactList[0];
      if (this.selectedArtifact.documentDtoList != null && this.selectedArtifact.documentDtoList.length > 0) {
        this.documentsInput = this.selectedArtifact.documentDtoList;
      }
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (this.artifactList[0] != undefined) {
      this.selectedArtifact = this.artifactList[0];
      if (this.selectedArtifact.documentDtoList != null && this.selectedArtifact.documentDtoList.length > 0) {
        this.documentsInput = this.selectedArtifact.documentDtoList;
      }
    }
  }

  onSelectArtifact(artifact: UploadArtifactTaskBody) {
    this.selectedArtifact.documentDtoList = this.documentsInput;
    this.documentsInput = [];
    this.selectedArtifact = artifact;
    if (this.selectedArtifact.documentDtoList != null && this.selectedArtifact.documentDtoList.length > 0) {
      this.documentsInput = this.selectedArtifact.documentDtoList;
    }
  }

  onUploadDocumentFinishHandler() {
    this.selectedArtifact.documentDtoList = this.documentsInput;
    this.uploadFinishedEvent(this.selectedArtifact.documentDtoList);
    if (this.selectedArtifact.documentDtoList != null && this.selectedArtifact.documentDtoList.length > 0) {
      this.onUploadFinished.emit(true);
    }
  }
  documentDelete() {
    if (this.selectedArtifact.documentDtoList != null && this.selectedArtifact.documentDtoList.length == 0) {
      this.onUploadFinished.emit(false);
    }
  }
  handleSwitchInputChange($event: any) {
    console.log($event);
    if ($event) {
      this.documentsInput = [];
      this.selectedArtifact.documentDtoList = [];
      this.onUploadFinished.emit(true);
    } else {
      this.onUploadFinished.emit(false);
    }
  }
  uploadFinishedEvent(documents) {
    documents.forEach((file) => {
      file.relatedTo = [];
      if (!isNil(this.relatedTo)) {
        if (Array.isArray(this.relatedTo)) {
          file.relatedTo = [...this.relatedTo];
        } else {
          file.relatedTo.push(this.relatedTo);
        }
      }
      if (this.dealDocumentSource && this.dealDocumentSource) {
        file.documentSource = this.dealDocumentSource;
      }
    });
  }
}
