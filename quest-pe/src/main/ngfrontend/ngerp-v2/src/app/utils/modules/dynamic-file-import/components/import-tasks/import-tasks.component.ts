import { Component, OnInit } from '@angular/core';
import { ImportTask } from '../../models/importTask';
import { DynamicImportService } from '../../services/dynamic-import.service';
import { DynamicImportData } from '../../models/dynamicImportData';
import { ImportWizardComponent } from '../import-wizard/import-wizard.component';
import { WindowService, WindowConfigService, ConfirmationDialogService } from 'window-lib';
import { ImportUtil } from '../../utils/importUtil';
import { IMPORT_LARGE } from '../../../../components/import-file/import-window-config';
import { ImportInfoEnum } from '../../models/importInfoEnum';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-import-tasks',
  templateUrl: './import-tasks.component.html',
  styleUrls: ['./import-tasks.component.css'],
})
export class ImportTasksComponent implements OnInit {
  importUtil: ImportUtil;
  tasks: ImportTask[] = [];
  datesList = [];
  taskMap: Map<string, any[]>;

  constructor(
    private dynamicImportService: DynamicImportService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {
    this.importUtil = new ImportUtil();
  }

  ngOnInit(): void {
    this.getImportTasks();
  }

  getImportTasks() {
    this.dynamicImportService.getImportTasks().subscribe(
      (res: ImportTask[]) => {
        this.tasks = Array.from(res);
        this.initMap(res);
      },
      (error) => {},
    );
  }

  getTaskDetails(task: ImportTask) {
    this.openFileUploadWizardWindowSavedTask(task.id);
  }

  openFileUploadWizardWindowSavedTask(id: number) {
    this.dynamicImportService.getImportTask(id).subscribe((res: ImportTask) => {
      let data = new DynamicImportData(
        id,
        res.name,
        res.fileId,
        res.templateId,
        res.type,
        {
          selectedFileColumns: res.selectedFileColumns,
          selectedTemplateColumns: res.selectedTemplateColumns,
        },
        res.selectedSheets,
        res.enabledEntities,
        res.relatedData,
        res.relatedId,
        null,
      );
      this.windowService.openWindow(
        ImportWizardComponent,
        data,
        this.windowConfigService.createConfig(
          IMPORT_LARGE,
          this.importUtil.getImportInfo(res.type, ImportInfoEnum.WIZARDWINDOWNAME),
        ),
      );
    });
  }

  deleteImportFiles(fileId: number, templateId: number) {
    this.dynamicImportService.deleteImportFiles(fileId, templateId).subscribe(
      (res) => {},
      (err) => {},
    );
  }

  deleteTask(event, id) {
    event.stopPropagation();
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this task ?').subscribe(() => {
      this.dynamicImportService.deleteImportTask(id).subscribe(
        (res: ImportTask) => {
          this.deleteImportFiles(res.fileId, res.templateId);
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Task deleted.',
            'Success',
          );
          this.getImportTasks();
        },
        (err) => {},
      );
    });
  }

  initMap(mapTasks: ImportTask[]) {
    for (let task of mapTasks) {
      task.creationDate = new Date(task.creationDate.toDateString());
    }
    this.taskMap = new Map<string, any[]>();
    let groupedMap: Map<any, any> = new Map(Object.entries(this.groupBy(mapTasks, 'creationDate')));
    let datesList = [];
    Array.from(groupedMap.keys()).map((date) => {
      datesList.push(new Date(date));
    });
    this.sortDate(datesList);
    this.datesList = [...datesList].reverse();
    this.datesList.map((val) => {
      let tasks = groupedMap.get(String(val));
      this.setImportTaskCreationDate(tasks);
      this.taskMap.set(val, tasks);
    });
  }

  setImportTaskCreationDate(tasks: ImportTask[]): any {
    tasks.map((task) =>
      this.dynamicImportService.getImportTaskCreationDate(task.id).subscribe((res) => {
        task.creationDate = res;
      }),
    );
  }

  groupBy(taskList, key) {
    return taskList.reduce((result, currentItem) => {
      (result[currentItem[key]] = result[currentItem[key]] || []).push(currentItem);
      return result;
    }, {});
  }

  sortDate(list) {
    list.sort((a: Date, b: Date) => {
      return a.getTime() - b.getTime();
    });
  }
}
