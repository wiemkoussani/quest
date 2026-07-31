import { TranslateService } from '@ngx-translate/core';
import { AfterViewInit, Component, OnInit, Type, ViewChild } from '@angular/core';
import { ConfirmationDialogService, INTRO_CONFIG_DELIVERABLE, WindowConfigService, WindowService } from 'window-lib';
import { Table } from 'primeng/table';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { DeliverableTask } from '../../models/deliverable-task';
import { ComponentIdentifierForVisibilityEnum, NotificationStatusEnum, TableUtil } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { DeliverableTaskService } from '../../services/deliverable-task.service';
import { PageRequest } from '../../../utils/models/page-request';
import { isNil } from 'lodash';
import { TaskWizardComponent } from '../task-wizard/task-wizard.component';
import {
  CustomSearchEntityEnum,
  LARGE,
  MEDIUM,
  TableColumnEditorWindowComponent,
  TableDirective,
  X_SMALL,
} from 'utils-lib';
import { CompanyTaskListComponent } from '../company-task-list/company-task-list.component';
import { OverlayPanel } from 'primeng/overlaypanel';
import { QTableConfig } from '../../QTableConfig';
import { TableColumn } from '../../../utils/models/table-column';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { FormGroup, UntypedFormBuilder } from '@angular/forms';
import { formControlProperty } from 'src/app/utils/models/table/form-control-property';
import { FilterCalculatorService } from 'src/app/utils/services/table/filterCalculator';
import { SearchService } from 'src/app/utils/services/search.service';

@Component({
  selector: 'app-deliverable-tasks-list',
  templateUrl: './deliverable-tasks-list.component.html',
  styleUrls: ['./deliverable-tasks-list.component.css'],
})
export class DeliverableTasksListComponent implements OnInit {
  @ViewChild('Table', { static: true }) table: Table;
  tasks: DeliverableTask[] = [];
  totalRecords: number;
  disabled: Boolean = false;
  nbOfRows: number = 20;
  selectedTask: any = {};
  event: any;
  tableUtil: TableUtil;
  tableDirective: TableDirective;
  items: any[] = [];
  displaySearch: boolean = false;
  filterForm: FormGroup = this.fb.group({
    dealName: [[]],
    sendDate: [],
  });
  totalOfFilteredElements = 0;
  formControlProperties: formControlProperty[] = [
    { name: 'dealName', isPresent: false, value: 'Deal name', content: [], field: 'name' },
    { name: 'sendDate', isPresent: false, value: 'Sending Date', content: [], field: null },
  ];

  constructor(
    private windowService: WindowService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private windowConfigService: WindowConfigService,
    private taskService: DeliverableTaskService,
    private permissionService: PermissionService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    private translateService: TranslateService,
    private fb: UntypedFormBuilder,
    private filterCalculatorService: FilterCalculatorService,
    public searchService: SearchService,
  ) {}

  ngOnInit() {
    this.initButtons();
    this.tableUtil = new TableUtil(
      this.taskService.getAllDeliverableTasksForQTable,
      this.taskService.getDeliverableTableColumns,
      null,
      this.getFieldMapping(),
    );
    this.initTasksList();
  }
  hasPermission(operation: string) {
    return this.permissionService.hasPermission(operation);
  }

  async initTasksList() {
    await this.getAllTasks();
    for (var i = this.tasks.length; i < this.totalRecords; i++) {
      this.tasks.push(new DeliverableTask());
    }
  }

  async getAllTasks() {
    if (!isNil(this.table)) {
      this.table.first = 0;
    }
    await this.taskService
      .getAllDeliverableTasks(new PageRequest(1, this.nbOfRows))
      .toPromise()
      .then((res) => {
        res.results.map((task) => {
          this.tasks.push(task);
        });
        this.totalRecords = res.count;
        this.totalRecords = res.count;
      });
  }

  onPageChange(event) {
    this.event = event;
    this.taskService
      .getAllDeliverableTasks(new PageRequest(event.first / this.nbOfRows + 1, this.nbOfRows))
      .subscribe((res) => {
        this.setPage(res['results'], Math.floor(event.first / this.nbOfRows) + 1);
      });
  }

  setPage(data, page) {
    let index: number = (page - 1) * this.nbOfRows;

    data.map((task) => {
      this.tasks[index] = task;
      index++;
    });
  }

  displayTask(task?: DeliverableTask) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.addTask;
    let translateData;
    this.translateService.get('DELIVRABLES').subscribe((res) => {
      translateData = res;
    });
    let data: any = { task };
    this.windowService
      .openWindowDeprecated(
        TaskWizardComponent,
        null,
        this.windowConfigService.createConfig(windowConf, translateData.DELIVRABLE_TASK),
      )
      .then((taskWindow) => {
        taskWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Deliverable Task successfully saved',
            'Success',
          );

          this.tableDirective.reloadTable();
        });
      });
  }

  delete(task: DeliverableTask) {
    this.confirmationDialogService.displayConfirmModal('Do you want really to delete this task').subscribe(() => {
      this.taskService.deleteTask(task.id).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Deliverable Task had been successfully deleted',
          'Success',
        );
        this.tableDirective.reloadTable();
      });
    });
  }

  handleChange(event, task: DeliverableTask) {
    var msg: string = task.disabled
      ? 'Do you really want to enable this Task ?'
      : 'Do you really want to disable this Task ?';
    this.confirmationDialogService.displayConfirmModal(msg).subscribe(() => {
      task.disabled = event.checked;
      this.taskService.setTaskDisabledStatus(task.id).subscribe(() => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Changes have been saved',
          'Success',
        );
        this.tableDirective.reloadTable();
      });
    });
  }

  displayTaskDetails(event, task, overlaypanel: OverlayPanel) {
    this.taskService.getTaskDetails(task.id).subscribe((res) => {
      this.selectedTask = res;
      overlaypanel.toggle(event);
    });
  }

  extractValidatorLabelList(validators: any) {
    if (validators != null) {
      const labelValidators = validators.map(
        (validator) => `${DeliverableTasksListComponent.generateIcon('user')} ${validator.name}`,
      );
      return labelValidators.join('<br>');
    }
  }

  extractIdentifierLabelList(identifiers: any[]) {
    if (identifiers != null) {
      const labelValidators = identifiers.map(
        (identifier) => `${DeliverableTasksListComponent.generateIcon('calendar')} ${identifier}`,
      );
      return labelValidators.join('<br>');
    }
  }

  static generateIcon(icon: string) {
    if (icon == 'user') return "<i class='fas fa-user-edit' style='color: #62696b'></i> ";
    if (icon == 'calendar') return "<i class='far fa-calendar-alt' style='color: #62696b'></i> ";
  }

  viewCompaniesDetails(taskDetails: any) {
    this.windowService.openWindowDeprecated(
      CompanyTaskListComponent,
      taskDetails,
      this.windowConfigService.createConfig(MEDIUM, 'Companies Tasks'),
    );
  }

  getStateClass(state: any): string {
    switch (state) {
      case 'In Progress':
        return 'in-progress';
      case 'Finished':
        return 'finished';
      case 'Pre-Sending':
        return 'paused';
    }
  }
  initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: 'column modifier',
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fas fa-glasses',
        command: () =>
          this.tableColumnVisibilityModifier
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.DELIVERABLE_TASK)
            .subscribe(),
      },
    ];
  }
  public getFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    return fieldMapping;
  };

  closeFilterSideBar() {
    this.displaySearch = false;
  }

  onFilterClick() {
    this.updateQTableFilter(this.filterForm.value);
    this.updateFilterCounter();
    this.reloadTable();
    this.closeFilterSideBar();
  }

  reloadTable() {
    this.tableDirective.reloadTable();
  }

  updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }

  updateQTableFilter(tasksFilter: any) {
    this.taskService.tasksFilter.next(tasksFilter);
  }

  resetFilter() {
    this.cleanForm();
    this.closeFilterSideBar();
    this.updateQTableFilter(this.filterForm.value);
    this.updateFilterCounter();
    this.reloadTable();
  }

  cleanForm() {
    this.filterForm.patchValue({
      dealName: [],
      sendDate: null,
    });
  }
}
