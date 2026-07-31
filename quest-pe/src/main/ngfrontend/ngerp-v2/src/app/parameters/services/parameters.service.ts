import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { ConfigurationTree } from '../models/configuration-tree';
import { DeleteConfigurationReferredUsers } from '../models/delete-configuration-referred-users';
import { keyframes } from '@angular/animations';
import { IPAddressRestrictionConfiguration } from '../models/ip-address-restriction-configuration';
import { BehavioralConfiguration } from '../models/behavioral-configuration';
import { param } from 'jquery';
import { ParameterTypeEnum } from '../enumerations/ParameterTypeEnum';
import { LanguageService } from 'utils-lib';

@Injectable()
export class ParametersService extends BaseHttpService {
  overviewFields: any[] = [];

  constructor(private http: HttpClient, private languageService: LanguageService) {
    super('');
  }
  get lang(): string {
    return this.languageService.lang;
  }
  public getConfigurationTree(): Observable<any> {
    let uri = `${this.baseResourceURI}/configurations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getAffiliateParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/configurations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveConfigurationTree(tree: ConfigurationTree): Observable<any> {
    let uri = `${this.baseResourceURI}/configurations/tree`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, tree, options);
  }

  public getCashflowParametersConfigurationByInstrumentType(instrumentType): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/cashflow-configurations/instrument/${instrumentType}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getCashflowFieldsByInstrumentType(instrumentType): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/cashflow-configurations/fields/${instrumentType}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getPositionParametersConfigurationByInstrumentType(instrumentType): Observable<any> {
    let uri = `${this.baseResourceURI}/positionFields/config/parameters/instrument/${instrumentType}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getCashflowParametersConfigurationByInstrumentTypeAtSpecificRevision(
    revisionId: number,
    instrumentType,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/cashflow-configurations/revision/${revisionId}/instrument/${instrumentType}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFieldsConfigurationByKey(key: string): Observable<any> {
    let uri = `${this.baseResourceURI}/overview-fields/configurations/fields/${key}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getDefaultParametersConfiguraton(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/default-configuration`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveCashflowParametersConfiguration(configuration: any): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/cashflow-configurations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, configuration, options);
  }

  public savePositionParametersConfiguration(configuration: any): Observable<any> {
    let uri = `${this.baseResourceURI}/positionFields/config/parameters`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, configuration, options);
  }

  public getOverviewConfiguration(workflowDefinitionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/overview-fields/configurations/${workflowDefinitionId}`;
    let options = { ...this.options };
    let params: any = {};
    params.lang = this.lang;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getOverviewConfigurationAtSpecificRevision(workflowDefinitionId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/overview-fields/configurations/${workflowDefinitionId}/revision/${revisionId}`;
    let options = { ...this.options };
    let params: any = {};
    params.lang = this.lang;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getAboutCompanyConfigurationParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/overview-fields/configurations/environment-about-company-fields-configuration`;
    let options = { ...this.options };
    let params: any = {};
    params.lang = this.lang;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getOverviewConfigurationParametersByCustomWorkflowId(customWorkflowId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/overview-fields/configuration`;
    let options = { ...this.options };
    let params: any = {};
    if (customWorkflowId != null) params.customWorkflowId = customWorkflowId;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public saveOverviewConfiguration(configuration: any): Observable<any> {
    let uri = `${this.baseResourceURI}/overview-fields/configurations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, configuration, options);
  }
  public saveAboutCompanyConfiguration(configuration: any): Observable<any> {
    let uri = `${this.baseResourceURI}/overview-fields/configurations/about-company`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, configuration, options);
  }
  public saveFundTeamDefinition(teamDefinition: any): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-teams/definition`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, teamDefinition, options);
  }

  public getFundLastTeamDefinition(): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-teams/definition/last-definition`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveDeleteConfigurations(configs: DeleteConfigurationReferredUsers[]): Observable<any> {
    let uri = `${this.baseResourceURI}/operation-validation/configurations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, configs, options);
  }

  public getDeleteConfigurations(): Observable<any> {
    let uri = `${this.baseResourceURI}/operation-validation/configurations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveIpRestrictionConfiguration(config: IPAddressRestrictionConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/access-configurations/ip-address-restriction`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, config, options);
  }

  public getIpRestrictionConfiguration(): Observable<any> {
    let uri = `${this.baseResourceURI}/access-configurations/ip-address-restriction`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveBehavioralConfiguration(config: BehavioralConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/access-configurations/behavioral`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, config, options);
  }

  public getBehavioralConfigurations(): Observable<any> {
    let uri = `${this.baseResourceURI}/access-configurations/behavioral`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getAllOverViewFields(destinationStatusId: number): Observable<any> {
    let uri = this.baseResourceURI;
    if (destinationStatusId != null) uri += `/parameters/overview-fields/${destinationStatusId}`;
    else uri += `/parameters/overview-fields`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getAllProcessOverViewFields(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/overview-fields/process`;
    let options = { ...this.options };
    let params: any = {};
    params.lang = this.lang;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getBidirectionalRelationParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/relations/bidirectional-relations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getParametersByType(type: ParameterTypeEnum): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/type`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, type, options);
  }
  public getContactFilterParametersByTypes(type: any[]): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/contact/filter/type`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, type, options);
  }
}
