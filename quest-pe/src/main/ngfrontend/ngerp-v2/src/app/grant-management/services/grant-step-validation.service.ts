import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { GrantTask } from '../models/GrantTask';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class GrantStepValidationService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public saveDocumentsValidation(
    grantTask: GrantTask,
    stepId: number,
    comment: string,
    rejectionReason: string,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/validation/document-validation`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.stepId = stepId;
    params.comment = comment;
    params.rejectionReason = rejectionReason;
    options.params = params;
    return this.httpClient.post<Observable<any>>(uri, grantTask, options);
  }

  public saveStepValidation(
    grantTask: GrantTask,
    stepId: number,
    comment: string,
    rejectionReason: string,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/validation/step-validation`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.stepId = stepId;
    params.comment = comment;
    params.rejectionReason = rejectionReason;
    options.params = params;
    return this.httpClient.post<Observable<any>>(uri, grantTask, options);
  }

  public saveOrderGeneration(grantTask: GrantTask, stepId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/validation/order-generation`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.stepId = stepId;
    options.params = params;
    return this.httpClient.post<Observable<any>>(uri, grantTask, options);
  }

  validateUploadDocumentTask(taskId, stepId, grantId, id, requestStatus) {
    let uri = `${this.baseResourceURI}/grant/validation/upload-document-task`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.grantId = grantId;
    params.taskId = taskId;
    params.stepId = stepId;
    params.documentIds = id;
    options.params = params;
    return this.httpClient.post<Observable<any>>(uri, requestStatus, options);
  }
}
