import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { AddManualTaskComponent } from '../add-manual-task/add-manual-task.component';
import { WindowService, WindowConfigService, Window, INTRO_CONFIG_CONTACT } from 'window-lib';
import { NotificationStatusEnum, PageQuery } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ADD_ACTIVITY_CONFIG } from 'src/app/crm-activity/crm-activity.config';
import { TableUtil } from 'src/app/utils/models/table-util';
import { TasksService } from '../../services/tasks.service';
import { TableConfig } from '../../tasks.config';
import { AuditComponent, TableDirective } from 'utils-lib';
import { ManualTask } from '../../models/manual-task';
import { isNil } from 'lodash';
import { TranslateService } from '@ngx-translate/core';
import { FollowUp } from 'src/app/follow-up/models/follow-up';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-manual-task',
  templateUrl: './manual-task.component.html',
  styleUrls: ['./manual-task.component.css'],
})
export class ManualTaskComponent extends AuditComponent {
  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  tableDirective: TableDirective;
  @Input() followUp: FollowUp;
  manualTasks: ManualTask[] = [];
  componentName: any;

  loadTasks = (pageRequested: PageQuery) => {
    return this.taskService.loadOutboxManualTasks(pageRequested, this.followUp?.id);
  };

  tableUtil = new TableUtil(
    this.loadTasks,
    this.taskService.getManualTaskTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );

  constructor(
    private translateService: TranslateService,
    private taskService: TasksService,
    private windowService: WindowService,
    private globalMessageService: GlobalMessageService,
    private windowConfigService: WindowConfigService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedService: SharedAuditService,
  ) {
    super(sharedService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  editTask(manualTask?) {
    let data = {
      task: manualTask,
      followUp: this.followUp,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
      readOnly: this.data?.readOnly,
    };
    let windowConf = {
      ...ADD_ACTIVITY_CONFIG,
      tutoInfo: INTRO_CONFIG_CONTACT.tasks,
    };
    this.windowService
      .openWindowDeprecated(
        AddManualTaskComponent,
        data,
        this.windowConfigService.createConfig(
          windowConf,
          `${isNil(manualTask) ? this.componentName.ADD_TASK : this.componentName.EDIT_TASK}`,
        ),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Task had been saved successfully',
            'Success',
          );
          console.log('result=>', res);
          this.tableDirective.reloadTable();
          this.dataChangeEvent.emit();
        });
      });
  }
  addTask() {
    this.editTask();
  }
}
