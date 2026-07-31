import { Injectable } from '@angular/core';
import { Observable, Subject } from 'rxjs';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class ProcessInstanceService extends BaseHttpService {
  private refreshProcess = new Subject();
  $refreshProcess = this.refreshProcess.asObservable();

  constructor(private httpClient: HttpClient) {
    super('');
  }

  getProcessDefinitionListByDealId(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/definitions/deals/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  getProcessDefinitionListByWorkflowId(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/definitions/custom-workflows/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  getProcessInstanceList(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/deals/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }
  getProcessInstanceListAtSpecificRevision(dealId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/deals/${dealId}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  getPlannedProcessInstanceList(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/deals/${dealId}/planned`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  createProcessInstance(processDefinitionId, dealId): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(
      uri,
      {
        processDefinitionId,
        dealId,
      },
      options,
    );
  }

  getProcessInstance(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  pauseProcessInstance(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/pause/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put(uri, options);
  }

  resumeProcessInstance(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/resume/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put(uri, options);
  }

  killProcessInstance(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/kill/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put<Observable<any>>(uri, options);
  }

  public emitRefreshProcess() {
    console.log('Hello');

    this.refreshProcess.next(true);
  }

  saveStepComment(stepOrArtifactId: number, requestComment: string): Observable<any> {
    let uri = `${this.baseResourceURI}/process/comments/step`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, { stepId: stepOrArtifactId, content: requestComment }, options);
  }

  saveArtifactComment(stepOrArtifactId: number, requestComment: string): Observable<any> {
    let uri = `${this.baseResourceURI}/process/comments/artifact`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(
      uri,
      {
        artifactId: stepOrArtifactId,
        content: requestComment,
      },
      options,
    );
  }

  saveCommentReply(commentId: number, parentCommentId: number, requestComment: string, type: string): Observable<any> {
    let uri = `${this.baseResourceURI}/process/comments/reply`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(
      uri,
      {
        id: commentId,
        parentCommentId,
        content: requestComment,
        type,
      },
      options,
    );
  }

  replaceFile(replacedDocumentId: number, recentDocumentsIdList): Observable<any> {
    let uri = `${this.baseResourceURI}/process/document/${replacedDocumentId}/recent-versions`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, recentDocumentsIdList, options);
  }

  getStepDiscussion(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/discussion/step/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  getArtifactDiscussion(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/discussion/artifact/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  getArtifactVersions(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/artifact/versions/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  getFontAwesomeIconByState(state: string): string {
    switch (state) {
      case 'CURRENT':
        return 'fa fa-refresh response-item';
      case 'PENDING':
      case 'WAITING_FOR_VALIDATION':
        return 'fa fa-refresh response-item';
      case 'REFUSED':
        return 'fa fa-times response-item';
      case 'OBSOLETE':
        return 'fa fa-ban response-item';
      case 'WAITING':
        return 'fa fa-refresh response-item';
      case 'VALIDATED':
        return 'fa fa-check response-item';
      case 'FINISHED':
        return 'fa fa-check response-item';
      case 'SKIPPED':
        return 'fa fa-check response-item';
    }
  }

  responseClassMap(state: string): string {
    switch (state) {
      case 'CURRENT':
        return 'refresh';
      case 'PENDING':
      case 'WAITING_FOR_VALIDATION':
        return 'refresh';
      case 'REFUSED':
        return 'times';
      case 'OBSOLETE':
        return 'ban';
      case 'WAITING':
        return 'refresh';
      case 'VALIDATED':
        return 'check';
      case 'FINISHED':
        return 'check';
      case 'SKIPPED':
        return 'check';
    }
  }

  public getCustomKeyFigures(validationTaskId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/tasks/task-form-deal/custom-key-figures/${validationTaskId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getCustomValuationAtEntry(validationTaskId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/tasks/task-form-deal/custom-valuation-at-entry/${validationTaskId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getCustomDealInfo(validationTaskId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/tasks/task-form-deal/custom-deal-info/${validationTaskId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getCustomDealOverview(validationTaskId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/tasks/task-form-deal/custom-deal-overview/${validationTaskId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}
