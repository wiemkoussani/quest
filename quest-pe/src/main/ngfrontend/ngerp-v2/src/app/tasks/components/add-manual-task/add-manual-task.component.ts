import { Component, OnInit, Input, Output, EventEmitter, ElementRef, Renderer2 } from '@angular/core';
import { SearchService } from 'src/app/utils/services/search.service';
import { NotificationStatusEnum } from 'models-lib';
import { ManualTask } from '../../models/manual-task';
import { isNil } from 'lodash';
import { TasksService } from '../../services/tasks.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AuditComponent, SearchableEntityEnum } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { SelectItemGroup } from 'primeng/api';

@Component({
  selector: 'app-add-manual-task',
  templateUrl: './add-manual-task.component.html',
  styleUrls: ['./add-manual-task.component.css'],
})
export class AddManualTaskComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data;
  constructor(
    public taskservice: TasksService,
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedService: SharedAuditService,
  ) {
    super(sharedService);
  }

  calendarMinDate: Date = new Date();
  manualTask: ManualTask = new ManualTask();
  submitted = false;

  ngOnInit() {
    this.calendarMinDate = new Date();
    this.manualTask = this.data.task == null ? new ManualTask() : this.data.task;
    this.manualTask.followUp = this.data.task == null ? this.data?.followUp : this.manualTask.followUp;
  }

  convertToName(entity) {
    entity.name = `${entity.firstName} ${entity.lastName}`;
    return entity;
  }

  validSave(invalidForm: boolean): boolean {
    let isValid =
      !isNil(this.manualTask.deadlineDate) &&
      !isNil(this.manualTask.assignees) &&
      this.manualTask.assignees.length > 0 &&
      !isNil(this.manualTask.subject) &&
      this.manualTask.subject.length > 0;
    if (isValid && invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      isValid = false;
    }

    return isValid;
  }

  save(invalidForm: boolean) {
    this.submitted = true;
    if (!this.validSave(invalidForm)) {
      return;
    }
    console.log(this.manualTask);
    this.taskservice.saveTask(this.manualTask).subscribe((res) => {
      console.log(res);
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }

  cancel() {
    this.closeEvent.emit();
  }
}
