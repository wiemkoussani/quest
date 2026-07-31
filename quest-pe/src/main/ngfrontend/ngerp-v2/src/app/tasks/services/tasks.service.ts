import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Observable, forkJoin, BehaviorSubject, Subject, noop } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { TaskValidation } from '../models/task-validation';
import { UploadArtifactResponse } from '../components/process-tasks-notifications/instance-task-uploder/process-upload-task-group.component';
import { ManualTask } from '../models/manual-task';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { ResultWrapper } from 'src/app/utils/models/result-wrapper.model';
import { SpecificTaskTypeEnum } from '../models/specific-task-type.enum';
import { TableConfig } from '../tasks.config';
import { TranslateService } from '@ngx-translate/core';
import { DeliverableTaskInstanceRejected } from '../models/deliverable-task-instance-rejected';

@Injectable({
  providedIn: 'root',
})
export class TasksService extends BaseHttpService {
  constructor(private http: HttpClient, private translate?: TranslateService) {
    super('');
  }

  rejectRequest(reqId: number, message: Text): Observable<any> {
    let uri = `${this.baseResourceURI}/process/requests/reject/${reqId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, message, options);
  }
  validateRequest(reqId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/requests/validate/${reqId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getArchiveTasksSize() {
    let uri = `${this.baseResourceURI}/status/archives/request-size`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getDeliverableTasks(): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/periodic/users`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getDeliverableTaskValidators(taskId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/periodic/validators/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  validateDeliverableTask(taskValidation: TaskValidation) {
    let uri = `${this.baseResourceURI}/tasks/validate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, taskValidation, options);
  }

  deleteDeliverableTask(taskId) {
    let uri = `${this.baseResourceURI}/tasks/periodic/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri, options);
  }

  submitTask(taskId): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/submit/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, options);
  }

  rejectDeliverableTask(taskRejected: DeliverableTaskInstanceRejected): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/reject`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, taskRejected, options);
  }

  getArchivedDeliverableTasks() {
    let uri = `${this.baseResourceURI}/tasks/periodic/users/archived`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getAllTasks(): Observable<any> {
    return forkJoin(
      this.getDynamicValidationRequest(),
      this.getDynamicMoreInformatioRequests(),
      this.loadInboxManualTasks(),
      this.getAllDeliverableTasks(),
      this.getProcessTasks(),
    );
  }

  getDynamicValidationRequest() {
    let uri = `${this.baseResourceURI}/status/validation-requests`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  rejectDynamicRequest(reqId: number, message: string): Observable<any> {
    let uri = `${this.baseResourceURI}/status/requests/reject/${reqId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, message, options);
  }
  validateDynamicRequest(reqId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/status/requests/validate/${reqId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  answerToDynamicMoreInformationRequest(reqId: number, message: string): Observable<any> {
    let uri = `${this.baseResourceURI}/status/more-information-requests/${reqId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, message, options);
  }
  postDynamicMoreInformationRequest(reqId: number, mirId: number, message: string): Observable<any> {
    let uri = `${this.baseResourceURI}/status/validation-request/more-information-request/${reqId}`;
    let options = { ...this.options };
    let params: any = {};
    if (mirId != null) {
      params.mirId = mirId;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.post(uri, message, options);
  }
  getDynamicMoreInformatioRequests(): Observable<any> {
    let uri = `${this.baseResourceURI}/status/more-information-requests`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getProcessTasks(): Observable<any> {
    return forkJoin(
      this.getUploadArtifactProcessTasksNotifications(),
      this.getValidateArtifactProcessTasksNotifications(),
      this.getValidateStepProcessTasksNotifications(),
      this.getUpdateProcessDocumentTasksNotifications(),
    );
  }

  getAllDeliverableTasks(): Observable<any> {
    return forkJoin(this.getDeliverableTasks(), this.getArchivedDeliverableTasks());
  }

  getUploadArtifactProcessTasksNotifications(): Observable<any> {
    let uri = `${this.baseResourceURI}/process/upload-tasks/headers`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getUpdateProcessDocumentTasksNotifications(): Observable<any> {
    let uri = `${this.baseResourceURI}/process/document-tasks/headers`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getValidateArtifactProcessTasksNotifications(): Observable<any> {
    let uri = `${this.baseResourceURI}/process/artifact-validation-tasks/headers`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getValidateStepProcessTasksNotifications(): Observable<any> {
    let uri = `${this.baseResourceURI}/process/step-validation-tasks/headers`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getUploadTasksGroupedByProcessStep(uploadTasksIds: number[]): Observable<any> {
    let uri = `${this.baseResourceURI}/process/upload-tasks/process-step `;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, uploadTasksIds, options);
  }

  respondToUploadTask(uploadArtifactResponse: UploadArtifactResponse) {
    let uri = `${this.baseResourceURI}/process/upload-tasks `;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, uploadArtifactResponse, options);
  }

  respondToValidateArtifactTask(validateArtifactResponse: any) {
    let uri = `${this.baseResourceURI}/process/artifact-validation-tasks`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, validateArtifactResponse, options);
  }

  respondToStepArtifactTask(validateStepResponse: any) {
    let uri = `${this.baseResourceURI}/process/step-validation-tasks`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, validateStepResponse, options);
  }
  respondToValidationFormTask(validateStepResponse: any) {
    let uri = `${this.baseResourceURI}/process/fields-form-tasks/respond`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, validateStepResponse, options);
  }

  respondToValidationChecklistTask(validateResponse: any) {
    let uri = `${this.baseResourceURI}/process/checklist-tasks/validate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, validateResponse, options);
  }

  getValidateArtifactProcessTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/artifact-validation-tasks/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getUpdateDocumentProcessTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/document-tasks/validate/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getValidateStepProcessTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/step-validation-tasks/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  getFillFieldsFormProcessTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/fields-form-tasks/fill/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getChecklistProcessTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/checklist-tasks/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  getValidationFieldsFormProcessTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/fields-form-tasks/validate/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getValidationChecklistProcessTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/checklist-tasks/validate/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  getProcessState(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/upload-tasks/${id}/steps-state`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  getProcessInstanceByValidationTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/validation-task/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  getProcessInstanceByMandatoryFieldsFormTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/mandatory-fields-form-task/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  getProcessInstanceByCheclistTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/checklist-task/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  getProcessInstanceByValidationFieldsFormTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/validation-fields-form-task/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  getProcessInstanceByValidationChecklistTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/validation-checklist-task/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  getProcessInstanceByValidationStepTask(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/validation-step-task/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  private refresh = new Subject();
  $refresh = this.refresh.asObservable();
  public emitRefresh() {
    this.refresh.next(true);
  }

  getProcessInstanceObsoleteParameters(processInstanceId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/${processInstanceId}/obsolete-parameters/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  startAmendment(processInstanceId: number, obsoleteElementsAndReasonOfRejection: any): Observable<any> {
    let uri = `${this.baseResourceURI}/process/instances/${processInstanceId}/amendment/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, obsoleteElementsAndReasonOfRejection, options);
  }
  confirmDeliverableTask(taskId, overwriteConflicts): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/terminate/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.overwriteConflicts = overwriteConflicts;
    options.params = params;
    return this.http.post<any>(uri, {}, options);
  }
  getNewTasksCount(): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/count`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  markTasksSeen(): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/mark-seen`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.patch<Observable<any>>(uri, options);
  }

  saveTask(task: ManualTask): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/manual-tasks`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, task, options);
  }

  loadOutboxManualTasks = (pageRequested: PageQuery, followUpId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/tasks/manual-tasks`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = pageRequested.pageSize;
    params.page = pageRequested.pageNumber;
    if (followUpId != null) {
      params.followUpId = followUpId;
    }

    !isNil(pageRequested.sortField) ? (params.sortField = pageRequested.sortField) : noop();
    if (!isNil(pageRequested.sortOrder)) {
      params.order = pageRequested.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(pageRequested.groupByField) ? (params.groupByField = pageRequested.groupByField) : noop();
    !isNil(pageRequested.searchTerm) ? (params.searchTerm = pageRequested.searchTerm) : noop();

    options.params = params;
    options.withCredentials = true;
    return this.http.get<ResultWrapper<ManualTask>>(uri, options);
  };

  loadInboxManualTasks = (): Observable<any> => {
    let uri = `${this.baseResourceURI}/tasks/manual-tasks/inbox`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<ResultWrapper<ManualTask>>(uri, options);
  };

  validateManualTask(taskId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/manual-tasks/validate/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  rejectManualTask(taskId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/manual-tasks/reject/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  delegateTask(task: any): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks/delegate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, task, options);
  }

  respondToUpdateDocumentTask(param: { valid: boolean; id: any }) {
    let uri = `${this.baseResourceURI}/process/document-tasks/${param.id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, param.valid, options);
  }

  removeUpdateDocumentTask(id: number) {
    let uri = `${this.baseResourceURI}/process/document-tasks/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri, options);
  }

  getAllGlobalTasks(): Observable<any> {
    let uri = `${this.baseResourceURI}/global-tasks`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  archiveTask(taskId: number, specificType: SpecificTaskTypeEnum, changeToCurrentTasks: Boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/global-tasks/archive/${taskId}`;
    let options = { ...this.options };
    let params: any = {};
    if (specificType != null) {
      params.specificType = specificType;
    }
    if (changeToCurrentTasks != null) {
      params.changeToCurrentTasks = changeToCurrentTasks;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  getTaskDetails(taskId: number, specificType: SpecificTaskTypeEnum): Observable<any> {
    let uri = `${this.baseResourceURI}/global-tasks/details/${taskId}`;
    let options = { ...this.options };
    let params: any = {};
    if (specificType != null) {
      params.specificType = specificType;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  setUpdateTaskActive(taskId: number): Observable<any> {
    console.log('m in update , hello !');
    console.log(taskId);

    let uri = `${this.baseResourceURI}/global-tasks/${taskId}`;
    console.log(uri);

    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put(uri, options);
  }
  getManualTaskTableColumns = () => {
    return TableConfig.getManualTaskTableColumns(this.translate);
  };
  updateFieldsFormTask(taskDealDetails, taskId): Observable<any> {
    let uri = `${this.baseResourceURI}/process/fields-form-tasks/fill/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.http.post(uri, taskDealDetails, options);
  }

  validFieldsFormTask(taskDealDetails, taskId): Observable<any> {
    let uri = `${this.baseResourceURI}/process/fields-form-tasks/validate/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.http.post(uri, taskDealDetails, options);
  }
  saveChecklist(taskDetails, taskId): Observable<any> {
    let uri = `${this.baseResourceURI}/process/checklist-tasks/checklist/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.http.post(uri, taskDetails, options);
  }
  respondToChecklistTask(taskDetails, taskId): Observable<any> {
    let uri = `${this.baseResourceURI}/process/checklist-tasks/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.http.post(uri, taskDetails, options);
  }

  getGrantTaskDetails(taskId) {
    let uri = `${this.baseResourceURI}/grant/tasks/${taskId}`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.http.get(uri, options);
  }

  rejectTaskOpportunity(taskOpportunity): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks-opportunities/reject-opportunity`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.http.post(uri, taskOpportunity, options);
  }

  sendEvaluation(evaluation): Observable<any> {
    let uri = `${this.baseResourceURI}/tasks-opportunities/send-evaluation`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.http.post(uri, evaluation, options);
  }
}
