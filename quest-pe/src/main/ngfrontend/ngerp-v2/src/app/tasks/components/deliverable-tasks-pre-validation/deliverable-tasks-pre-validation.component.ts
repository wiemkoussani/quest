import { Component, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { Window } from 'window-lib';
import { CompanyValidationDto } from 'src/app/tasks/models/company-validation-dto';
import { UserValidationDto } from 'src/app/tasks/models/user-validation-dto';
import { TaskValidation } from 'src/app/tasks/models/task-validation';
import { TasksService } from 'src/app/tasks/services/tasks.service';
import { ComponentIdentifierForVisibilityEnum, NotificationStatusEnum, STableConfig, TableColumn } from 'models-lib';
import { ScenarioPeriod } from 'src/app/deliverables/models/scenario-period';
import { Template } from 'src/app/deliverables/models/template';
import { TemplateService } from 'src/app/deliverables/services/template.service';
import { DeliverableTaskService } from '../../../deliverables/services/deliverable-task.service';
import { DeliverableTasksParameters } from '../../../deliverables/models/deliverable-tasks-params';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TableColumnPreValidation } from '../../services/table-column-pre-validation';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';

@Component({
  selector: 'app-deliverable-tasks-pre-validation',
  templateUrl: './deliverable-tasks-pre-validation.component.html',
  styleUrls: ['./deliverable-tasks-pre-validation.component.css'],
})
export class DeliverableTasksPreValidationComponent extends Window implements OnInit {
  @ViewChild('period', { read: ViewContainerRef, static: true }) scenarioPeriodComponent: ViewContainerRef;
  companies: CompanyValidationDto[];
  users: UserValidationDto[];
  taskValidation: TaskValidation = new TaskValidation();
  submitted: boolean = false;
  identifiers: ScenarioPeriod[] = [];
  templates: Template[] = [];
  templateList: Template[] = [];
  parameters: DeliverableTasksParameters = new DeliverableTasksParameters();
  templateSelectionStrategy: 'Manually' | 'AutoSelect' = 'Manually';
  categoryList: any[] = [];
  userTableColumns = TableColumnPreValidation.getUserTableColumns();
  companyTableColumns = TableColumnPreValidation.getCompanyTableColumns();

  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: true,
    includeSort: true,
    isNoRecordsVisible: false,
    isSearchEnabled: false,
  };

  constructor(
    private taskService: TasksService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private globalMessageService: GlobalMessageService,
    private templateService: TemplateService,
    private deliverableTaskService: DeliverableTaskService,
  ) {
    super();
    this.companies = [];
    this.users = [];
  }

  ngOnInit() {
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.USER_PRE_VALIDATION_STABLE,
      this.userTableColumns,
    );
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.COMPANY_PRE_VALIDATION_STABLE,
      this.companyTableColumns,
    );
    this.templateService.getAllTemplates().subscribe((res) => {
      this.templateList = [...res];
    });
    this.taskService.getDeliverableTaskValidators(this.data.taskId).subscribe((res) => {
      res['companyValidators'].map((company) => {
        this.companies.push(Object.assign(new CompanyValidationDto(), company));
      });
      res['userValidators'].map((user) => {
        this.users.push(Object.assign(new UserValidationDto(), user));
      });
      this.identifiers = res['scenarioPeriods'];
      this.templates = res['templateList'];
      this.templateSelectionStrategy = res['templateSelectionStrategy'];
      this.categoryList = res['categoryList'];
    });
    this.getParameters();
  }
  cancel() {
    this.closeEvent.emit();
  }
  getParameters() {
    this.deliverableTaskService.getTasksParameters().subscribe((res) => {
      this.parameters = res;
    });
  }

  canValidate(): boolean {
    const atLeastUserChecked: boolean = this.users.some((user) => user.validated);
    const atLeastCompanyChecked: boolean = this.companies.some((company) => company.validated);
    return atLeastUserChecked || atLeastCompanyChecked;
  }

  sendTask() {
    if (!this.canValidate()) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'You must select at least one validator',
        'Validation Required',
      );
      return;
    }
    this.taskValidation.id = this.data.taskId;
    this.taskValidation.userValidators = this.users.filter((user) => user.validated);
    this.taskValidation.companyValidators = this.companies.filter((company) => company.validated);
    this.taskValidation.scenarioPeriods = this.identifiers;
    this.taskValidation.templateList = this.templates;
    this.taskValidation.templateSelectionStrategy = this.templateSelectionStrategy;
    this.taskValidation.categoryList = this.categoryList;
    console.log(this.taskValidation);
    this.taskService.validateDeliverableTask(this.taskValidation).subscribe(() => {
      this.closeEvent.emit();
      this.dataChangeEvent.emit('Validation');
    });
  }
  getIdentifiers(event: ScenarioPeriod[]) {
    this.taskValidation.scenarioPeriods = event;
  }
  updateUserPreValidationVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.USER_PRE_VALIDATION_STABLE)
      .subscribe();
  }
  updateCompanyPreValidationVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.COMPANY_PRE_VALIDATION_STABLE)
      .subscribe();
  }
}
