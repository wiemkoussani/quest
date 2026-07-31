import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { PageRequest } from '../../utils/models/page-request';

@Injectable({
  providedIn: 'root',
})
export class TaskService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  getDeliverableTasks(): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/periodic/companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  getArchivedDeliverableTasks() {
    let uri = `${this.baseResourceURI}/tasks/periodic/companies/archived`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getTaskRelatedTemplateInstance(taskId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/instances/last-template-instance/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  deleteDeliverableTask(taskId) {
    let uri = `${this.baseResourceURI}/tasks/periodic/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri, options);
  }
  archiveTask(taskId) {
    let uri = `${this.baseResourceURI}/tasks/periodic/companies/archived/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  submitTask(taskId): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/submit/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, options);
  }
  getDeliverableTasksHistory(page: PageRequest): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/periodic/companies/history`;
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
    return this.http.get<any>(uri, options);
  }
  getTaskStatusHistory(taskId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/periodic/companies/history/task-instance/${taskId}/details`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
}
