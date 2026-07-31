import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { OperationUserAccess } from '../models/operation-user-access';
import { Observable } from 'rxjs';
import { FundDocumentAccessConfig } from '../models/fundDocumentAccessConfig';
import { DynamicConfiguration } from '../models/dynamic-configuration';

@Injectable({
  providedIn: 'root',
})
export class RoleAccessManagementService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public getAuthorizedUsersByOperation(accessDto: OperationUserAccess, dynamicConfigId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/authorized-users/operations`;
    let options = { ...this.options };
    let params: any = {};
    if (dynamicConfigId != null) {
      params.dynamicConfigId = dynamicConfigId;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post(uri, accessDto, options);
  }

  public getParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/access-management`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public saveConfiguration(entityId: number, configuration: DynamicConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/configurations/${entityId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, configuration, options);
  }

  public getConfigurations(entityId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/configurations/${entityId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getDealConfigurations(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/configurations/deals/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public saveDealConfiguration(dealId: number, configuration: DynamicConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/configurations/deals/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, configuration, options);
  }

  public saveFundDocumentAccessConfiguration(fundId: number, configuration: FundDocumentAccessConfig): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/document-access-config/funds/${fundId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, configuration, options);
  }

  public getFundDocumentAccessConfiguration(fundId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/document-access-config/funds/${fundId}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public saveDealDocumentAccessConfiguration(dealId: number, configuration: FundDocumentAccessConfig): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/document-access-config/deals/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, configuration, options);
  }

  public getDealDocumentAccessConfiguration(dealId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/document-access-config/deals/${dealId}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public generateNewConfigurationTask(entityId: number, configuration: DynamicConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/tasks/${entityId}/generate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, configuration, options);
  }

  public generateNewDealConfigurationTask(entityId: number, configuration: DynamicConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/tasks/deals/${entityId}/generate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, configuration, options);
  }

  public generateNewDealDocumentConfigurationTask(
    entityId: number,
    configuration: FundDocumentAccessConfig,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/tasks/deals/${entityId}/generate/documents`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, configuration, options);
  }

  public extractUserVariationByOperation(configs: OperationUserAccess[]): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/user-variation-between-configuration`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, configs, options);
  }

  public getAllDynamicRoles(): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/dynamic-roles/all`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  public getRelatedDynamicRole(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/access-management/dynamic-roles/related/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
}
