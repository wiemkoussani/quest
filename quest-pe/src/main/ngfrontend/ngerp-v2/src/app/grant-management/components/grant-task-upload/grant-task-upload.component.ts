import { Component, EventEmitter, Input, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { GrantStepValidationService } from '../../services/grant-step-validation.service';
import { Window } from 'window-lib';

@Component({
  selector: 'app-grant-task-upload',
  templateUrl: './grant-task-upload.component.html',
  styleUrls: ['./grant-task-upload.component.css'],
})
export class GrantTaskUploadComponent extends Window implements OnInit {
  @Output() onUploadFinished: EventEmitter<any> = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  documents = [];
  @ViewChild('DocumentsContainer', { read: ViewContainerRef }) documentContainer: ViewContainerRef;
  taskProcessable = true;

  constructor(private grantStepValidationService: GrantStepValidationService) {
    super();
  }

  ngOnInit(): void {}

  uploadFinished() {
    this.onUploadFinished.emit(this.documents.length > 0);
  }

  public save() {
    if (this.isTaskProcessable()) {
      let documentIds = this.documents.map((element) => element.id);
      this.grantStepValidationService
        .validateUploadDocumentTask(
          this.data.task.grantTask.id,
          this.data.task.idStep,
          this.data.task.grantId,
          documentIds,
          this.data.task.unlockRequestHistory.requestedStatus,
        )
        .subscribe((res) => {
          this.dataChangeEvent.emit();
        });
      this.closeEvent.emit();
    }
  }

  isTaskProcessable() {
    if (this.taskProcessable) {
      this.taskProcessable = false;
      return true;
    }
    return false;
  }
}
