import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { DeliverableTask } from '../models/deliverable-task';
import { ScenarioPeriod } from '../models/scenario-period';
import { PageRequest } from '../../utils/models/page-request';

@Injectable({
  providedIn: 'root',
})
export class DeliverableTaskService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getTasksParameters(): Observable<any> {
    let url = `${this.baseResourceURI}/tasks/parameters`;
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

  public saveScenario(scenario: ScenarioPeriod): Observable<any> {
    let url = `${this.baseResourceURI}/tasks/period/scenario`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(url, scenario, options);
  }

  public getScenarioParameters(): Observable<any> {
    let url = `${this.baseResourceURI}/tasks/period/parameter`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  public setTaskDisabledStatus(id: number) {
    let url = `${this.baseResourceURI}/tasks/disable/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(url, options);
  }

  getCompaniesAndUsersByProfile(companiesAndUsersProfiles): Observable<any> {
    let url = `${this.baseResourceURI}/tasks/companiesAndUsersByProfile`;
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
}
