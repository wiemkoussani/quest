import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Observable, Subject } from 'rxjs';
import { TransitionItem } from '../models/transition-item';
import { TransitionSnapshot } from '../models/transitionSnapshot';
import { WorkflowRule } from '../models/workflow-rule';

@Injectable({
  providedIn: 'root',
})
export class WorkflowService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }
  private dealStatusChange = new Subject();
  $dealStatusChange = this.dealStatusChange.asObservable();
  public emitDealStatusChange() {
    this.dealStatusChange.next(true);
  }
  private workflowVersionChange = new Subject();
  $workflowVersionChange = this.workflowVersionChange.asObservable();
  public emitWorkflowVersionChange() {
    this.workflowVersionChange.next(true);
  }
  private newSnapshot = new Subject();
  $newSnapshot = this.newSnapshot.asObservable();
  public refreshNewSnapshot() {
    this.newSnapshot.next(true);
  }

  public updateCompanyStatusDefinition(companyStatusDefinition): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/definitions/company-configurations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, companyStatusDefinition, options);
  }
  public getLastCompanyStatusDefinition(): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/company-status-configuration/last`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public saveStatusGroup(customWorkflowId, statusesAndCoInvForkStatus): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflow/${customWorkflowId}/status`;
    console.log(statusesAndCoInvForkStatus);
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, statusesAndCoInvForkStatus, options);
  }
  public updateStatusGroup(
    workflowDefinitionId,
    statusesAndCoInvForkStatus,
    permitDeleteActiveRequest?: boolean,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/definitions/${workflowDefinitionId}/status`;
    let options = { ...this.options };
    let params: any = {};
    params.permitDeleteActiveRequest = permitDeleteActiveRequest;
    options.params = params;
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, statusesAndCoInvForkStatus, options);
  }
  public updateSplitStatus(workflowDefinitionId, splitStatus): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/definitions/${workflowDefinitionId}/status/split`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, splitStatus, options);
  }
  public getLastStatusGroupByCustomWorkflow(customWorkflowId): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/${customWorkflowId}/status/last`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getStatusGroupByWorkflowDefinition(workflowDefinitionId): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/definitions/${workflowDefinitionId}/status`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public saveTeamDefinition(customWorkflowId: number, teamDefinition): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflow/${customWorkflowId}/teams`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, teamDefinition, options);
  }
  public getTeamDefinitionByCustomWorkflowId(customWorkflowId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/${customWorkflowId}/team-definition`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public saveTransitionSnapshot(customWorkflowId: number, transitionItemList: TransitionItem[]): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflow/${customWorkflowId}/transitions`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, transitionItemList, options);
  }
  public addToTransitionSnapshot(workflowDefinitionId: number, transitionItemList: TransitionItem[]): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/definition/${workflowDefinitionId}/transitions`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, transitionItemList, options);
  }
  public saveTransitionSnapshotValidators(
    customWorkflowId: number,
    transitionItemList: TransitionItem[],
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflow/${customWorkflowId}/validators`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, transitionItemList, options);
  }
  public saveTransitionSnapshotMandatoryFields(
    customWorkflowId: number,
    transitionItemList: TransitionItem[],
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflow/${customWorkflowId}/mandatory-fields`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, transitionItemList, options);
  }
  public getLastTransitionSnapshotByCustomWorkflow(customWorkflowId): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/${customWorkflowId}/transitions/last-transitions-snapshot`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<TransitionSnapshot>>(uri, options);
  }
  public getTransitionSnapshotByWorkflowDefinition(workflowDefinitionId): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/definition/${workflowDefinitionId}/transitions`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<TransitionSnapshot>>(uri, options);
  }
  public getTransitionSnapshotByWorkflowDefinitionAtSpecificRevision(
    workflowDefinitionId,
    revisionId,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/definition/${workflowDefinitionId}/transitions/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<TransitionSnapshot>>(uri, options);
  }
  public getWorkflowDefinitionById(definitionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/definitions/${definitionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<TransitionSnapshot>>(uri, options);
  }
  public saveCustomWorkflow(customWorkflow: any): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, customWorkflow, options);
  }
  public getLastDefinitionByCustomWorkflow(customWorkflowId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/${customWorkflowId}/definitions/last-definition`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<TransitionSnapshot>>(uri, options);
  }
  public getCustomWorkflowPage(page: number, itemPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/page`;
    let options = { ...this.options };
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }
  public updateWorkflowDefinitionVersionName(workflowDefinitionId: number, version: string): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/definition/${workflowDefinitionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, version, options);
  }

  public updateTransitionsValidators(workflowDefinitionId: number, transitionsValidators: any[]) {
    let uri = `${this.baseResourceURI}/workflows/definition/${workflowDefinitionId}/validators`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, transitionsValidators, options);
  }
  public updatePlannedProcess(workflowDefinitionId: number, transitionsPlannedProcess: any[]) {
    let uri = `${this.baseResourceURI}/workflows/definition/${workflowDefinitionId}/planned-process`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, transitionsPlannedProcess, options);
  }

  getTeamDefinitionByWorkflowDefinition(workflowDefinitionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/definition/${workflowDefinitionId}/teams`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public updateTransitionsMandatoryFields(
    workflowDefinitionId: number,
    transitionsMandatoryFields: any[],
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/definition/${workflowDefinitionId}/mandatory-fields`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, transitionsMandatoryFields, options);
  }
  getLastWorkflowVersionIdByCustomWorkflow(customWorkflowId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/${customWorkflowId}/definitions/last`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getLastUsedCustomWorkflow(): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/last`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  saveTransitionSnapshotProcess(customWorkflowId: number, transitionItemList: TransitionItem[]): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflow/${customWorkflowId}/process`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, transitionItemList, options);
  }

  public getFollowOnConfiguration(customWorkflowId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/${customWorkflowId}/follow-on-configuration`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveFollowOnConfiguration(customWorkflowId: number, followOnConfiguration: any): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/${customWorkflowId}/follow-on-configuration`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, followOnConfiguration, options);
  }

  public getFollowOnConfigurationParameters(customWorkflowId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/${customWorkflowId}/follow-on-parameters`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveWorkflowRule(rule: WorkflowRule): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/rules`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, rule, options);
  }

  public deleteWorkflowRule(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/rules/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri, options);
  }

  public editWorkflowRule(rule: WorkflowRule): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/rules/${rule.id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, rule, options);
  }

  public changeWorkflowRuleRank(id: number, rankDir: 'up' | 'down'): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/rules/${id}/rank`;
    let options = { ...this.options };
    let params: any = {};
    params.action = rankDir == 'up' ? 1 : 0;
    options.params = params;
    options.withCredentials = true;
    console.log(options);
    return this.http.post<Observable<any>>(uri, {}, options);
  }

  public getAllWorkflowRules(): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/rules`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getCustomWorkflowByCompanyProfile(companyId): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/companies/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getAllCustomWorkflow(): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public checkWorkflowNameExistence(name: string): Observable<any> {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/name-existence`;
    let options = { ...this.options };
    let params: any = {};
    params.name = name;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public deleteCustomWorkflow = (customWorkflowId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/workflows/custom-workflows/${customWorkflowId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri, options);
  };

  public checkJointsOnDelete = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/workflows/check-entity-joints/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri + id, options);
  };
}
