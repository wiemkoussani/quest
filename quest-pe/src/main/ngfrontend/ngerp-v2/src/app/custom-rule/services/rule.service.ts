import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { noop, Observable } from 'rxjs';
import { ComplianceEntity, PageQuery, Rule, ComplianceEntityFieldFilter } from 'models-lib';
import { ResultWrapper } from '../../utils/models/result-wrapper.model';
import { isNil } from 'lodash';
import { BaseHttpService } from '../../utils/services/base-http.service';

@Injectable({
  providedIn: 'root',
})
export class RuleService extends BaseHttpService {
  ruleId: number;
  constructor(private http: HttpClient) {
    super('');
  }
  setRuleId(id: number) {
    this.ruleId = id;
  }
  public getRuleEntityList(): Observable<any> {
    let uri = `${this.baseResourceURI}/compliance-rules/entities`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getNonDeletableRuleIds(): Observable<any> {
    let uri = `${this.baseResourceURI}/compliance-rules/non-deletable-rules`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getRuleEntityFields(entityId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/compliance-rules/rule-scope-fields/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + entityId, options);
  }

  public saveRule(rule: Rule): Observable<any> {
    let uri = `${this.baseResourceURI}/compliance-rules`;
    console.log(rule);

    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, rule, options);
  }

  public loadRules = (pageRequested: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/page`;
    let options = { ...this.options };
    let params: any = {};

    params.itemPerPage = pageRequested.pageSize;
    params.page = pageRequested.pageNumber;
    !isNil(pageRequested.searchTerm) ? (params.searchTerm = pageRequested.searchTerm) : noop();

    options.params = params;
    options.withCredentials = true;
    return this.http.get<ResultWrapper<any>>(uri, options);
  };

  public removeRule = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  };

  public getNonAfricinvestEntities = (
    partialName: string,
    classPaths: string[],
    namedWithString: boolean,
    entityName: String,
    filters: ComplianceEntityFieldFilter[],
  ): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/non-africinvest-entities`;
    let options = { ...this.options };
    options.withCredentials = true;
    let filter = {
      partialName,
      classPaths,
      namedWithString,
      entityName,
      filters,
    };
    return this.http.post(uri, filter, options);
  };
  public getAfricinvestEntities = (
    partialName: string,
    classPaths: string[],
    namedWithString: boolean,
    entityName: String,
    filters: ComplianceEntityFieldFilter[],
  ): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/africinvest-entities`;
    let options = { ...this.options };
    options.withCredentials = true;
    let filter = {
      partialName,
      classPaths,
      namedWithString,
      entityName,
      filters,
    };
    return this.http.post(uri, filter, options);
  };

  public getNonAfricinvestEntitiesByIds = (
    classPath: string,
    valueIds: number[],
  ): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/non-africinvest-entities`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.valueIds=valueIds;
    params.classPath =classPath;
    options.params = params;
    return this.http.get(uri, options);
  };
  public getAfricinvestEntitiesByIds = (
    valueIds: number[],
  ): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/africinvest-entities`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.valueIds=valueIds;
    options.params = params;
    return this.http.get(uri, options);
  };



  public getEntities = (searchTerm: string, classPath: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/entities/search`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.classPath = classPath;
    params.searchTerm = searchTerm;
    options.params = params;
    return this.http.get(uri, options);
  };

  public getComplianceEntityUsingTypeIsName = (entityFieldId: number, typeIsName: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/type-is-name`;
    let options = { ...this.options };
    let params: any = {};
    params.entityFieldId = entityFieldId;
    params.typeIsName = typeIsName;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<ComplianceEntity>(uri, options);
  };
  public getComplianceEntityUsingClassPath = (entityClassPath: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/class-path`;
    let options = { ...this.options };
    let params: any = {};
    params.entityClassPath = entityClassPath;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<ComplianceEntity>(uri, options);
  };
  public getComplianceEntityUsingEnum = (enumValue: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/enum`;
    let options = { ...this.options };
    let params: any = {};
    params.enum = enumValue;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<ComplianceEntity>(uri, options);
  };

  public getParameters = (partialName: String, parameterTypes: String[]): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/parameters`;
    let options = { ...this.options };
    let params: any = {};
    params.partialName = partialName;
    params.parameterTypes = parameterTypes;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<ComplianceEntity>(uri, options);
  };

  public loadRulesByNameAndScope = (
    pageNumber: number,
    pageSize: number,
    scope: string,
    partialName: string,
  ): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/page/filter`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = pageSize;
    params.page = pageNumber;
    params.partialName = partialName;
    params.scope = scope;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<ResultWrapper<any>>(uri, options);
  };
  public loadRulesByNameAndScopeId = (
    pageNumber: number,
    pageSize: number,
    scopeId: number,
    partialName: string,
  ): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/page/name_and-scope`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = pageSize;
    params.page = pageNumber;
    params.partialName = partialName;
    params.scopeId = scopeId;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<ResultWrapper<any>>(uri, options);
  };

  public loadRulesByScopeNameAndLabel = (scopeName: string, partialName: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/scope-name-and-label`;
    let options = { ...this.options };
    let params: any = {};
    params.partialName = partialName;
    params.scope = scopeName;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<ResultWrapper<any>>(uri, options);
  };

  public getAlertRoleFieldWithScopeId = (scopeId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/alert-role-field/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<ResultWrapper<any>>(uri + scopeId, options);
  };

  public checkJointsOnDelete = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/compliance-rules/check-entity-joints/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri + id, options);
  };
}
