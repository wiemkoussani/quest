import { Component, OnInit } from '@angular/core';
import { TasksService } from '../../../services/tasks.service';
import { Window } from 'window-lib';

@Component({
  selector: 'app-upload-document-task',
  templateUrl: './process-update-document-task.component.html',
  styleUrls: ['./process-update-document-task.component.css'],
})
export class ProcessUpdateDocumentTaskComponent extends Window implements OnInit {
  taskDetails: any;
  toBeObsolete: any[] = [];
  recentVersionList: any[] = [];
  footerShown: boolean = true;
  constructor(private tasksService: TasksService) {
    super();
  }

  ngOnInit() {
    this.tasksService.getUpdateDocumentProcessTask(this.data.editDocumentTaskId).subscribe((res) => {
      this.taskDetails = res;
      this.toBeObsolete.push(this.taskDetails.toBeObsolete);
      this.recentVersionList = this.taskDetails.recentVersionList;
    });
  }

  cancel() {
    this.closeEvent.emit();
  }

  validate() {
    this.tasksService
      .respondToUpdateDocumentTask({ id: this.taskDetails.editDocumentTaskId, valid: true })
      .subscribe(() => {
        this.dataChangeEvent.emit(true);
        this.closeEvent.emit();
      });
  }
  reject() {
    this.tasksService
      .respondToUpdateDocumentTask({ id: this.taskDetails.editDocumentTaskId, valid: false })
      .subscribe(() => {
        this.dataChangeEvent.emit(false);
        this.closeEvent.emit();
      });
  }
}
