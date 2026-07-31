import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable } from 'rxjs';
import { DeliverableTask } from '../models/deliverable-task';
import { PageRequest } from '../../utils/models/page-request';
import { PageQuery, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { QTableConfig } from '../QTableConfig';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';
import { TaskFilterDto } from '../models/task-filter-dto';

@Injectable({
  providedIn: 'root',
})
export class DeliverableTaskService extends BaseHttpService {
  tasksFilter: BehaviorSubject<TaskFilterDto | null> = new BehaviorSubject<TaskFilterDto | null>(new TaskFilterDto());
  constructor(
    private http: HttpClient,
    private toggle: FeatureToggleService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {
    super('');
  }

  public getTasksParameters(): Observable<any> {
    let url = `${this.baseResourceURI}/parameters/tasks`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  public getAllDeliverableTasks(page: PageRequest): Observable<any> {
    let url = `${this.baseResourceURI}/tasks`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page.pageNumber !== null) {
      params.page = page.pageNumber;
    }
    if (page.pageSize !== null) {
      params.itemPerPage = page.pageSize;
    }
    options.params = params;
    return this.http.get<any>(url, options);
  }

  public getAllDeliverableTasksForQTable = (requestedPage: PageQuery): Observable<any> => {
    let params: any = {};
    let url = `${this.baseResourceURI}/tasks/all`;
    let options = { ...this.options };
    let currentFilter = this.tasksFilter.getValue();

    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    options.withCredentials = true;
    options.params = params;
    return this.http.post<any>(url, currentFilter, options);
  };

  public saveTask(task: DeliverableTask): Observable<any> {
    let url = `${this.baseResourceURI}/tasks`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(url, task, options);
  }

  public deleteTask(id: number) {
    let url = `${this.baseResourceURI}/tasks/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<any>(url, options);
  }
  public setTaskDisabledStatus(id: number) {
    let url = `${this.baseResourceURI}/tasks/disable/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  getCompaniesAndUsersByProfile(companiesAndUsersProfiles): Observable<any> {
    let url = `${this.baseResourceURI}/tasks/profiles/companies-and-users`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(url, companiesAndUsersProfiles, options);
  }

  getMetricParams(taskInstanceId: number, category: string): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/instances/metric-parameters/${taskInstanceId}`;
    let options = { ...this.options };
    let params: any = {};
    params.category = category;
    options.params = params;
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  getTaskDetails(id: any) {
    let uri = `${this.baseResourceURI}/tasks/details/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  public checkCreationTask(task: DeliverableTask): Observable<any> {
    let url = `${this.baseResourceURI}/tasks/check-creation-task`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(url, task, options);
  }
  getDeliverableTableColumns = () => {
    let tableColumns = QTableConfig.getDeliverableTableColumns(this.toggle);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.DELIVERABLE_TASK,
      tableColumns,
    );
  };
}
