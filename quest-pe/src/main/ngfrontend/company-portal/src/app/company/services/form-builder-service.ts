import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { FieldConfigurationShortcut, SubModuleScopeEnum } from 'models-lib';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class FormBuilderService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  getCustomFieldsByRelatedOverviewIds(overviewIds: number[]): Observable<any> {
    const uri = `${this.baseResourceURI}/form-builder/fields/overviews`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, overviewIds, options);
  }

  getAboutDealCustomFields(overviewIds: number[]): Observable<any> {
    const uri = `${this.baseResourceURI}/form-builder/fields/deal/all`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, overviewIds, options);
  }

  getCustomForm(
    scope: SubModuleScopeEnum,
    entityId: number = -1,
    overviewsConfigs?: FieldConfigurationShortcut[],
  ): Observable<any> {
    if (
      scope === SubModuleScopeEnum.DEAL_OVERVIEW ||
      scope === SubModuleScopeEnum.OTHER_DEAL_INFO ||
      scope === SubModuleScopeEnum.VALUATION_AT_ENTRY ||
      scope === SubModuleScopeEnum.KEY_FIGURES
    ) {
      return this.filterCustomFormByVisibleOverviews(Array.from(overviewsConfigs), scope, entityId);
    }
    return this.getFormByScope(scope, entityId);
  }

  filterCustomFormByVisibleOverviews(
    overviewsConfigs: FieldConfigurationShortcut[],
    scope: SubModuleScopeEnum,
    entityId: number,
  ): Observable<any> {
    const uri = `${this.baseResourceURI}/form-builder/forms/overviews/visible/scope/${scope}`;
    const params: any = {};
    params.entityId = entityId != null ? entityId : -1;
    const options = { ...this.options };
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, overviewsConfigs, options);
  }

  filterCustomFormByVisibleOverviewsAndCustomTabViewId(
    overviewsConfigs: FieldConfigurationShortcut[],
    customTabViewId: number,
    entityId: number,
  ): Observable<any> {
    const uri = `${this.baseResourceURI}/form-builder/forms/overviews/visible/custom-tab-vew/${customTabViewId}`;
    const params: any = {};
    params.entityId = entityId != null ? entityId : -1;
    const options = { ...this.options };
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, overviewsConfigs, options);
  }
  getFormByScope(scope: SubModuleScopeEnum, entityId?: number): Observable<any> {
    const uri = `${this.baseResourceURI}/form-builder/forms/scope/${scope}`;
    const options = { ...this.options };
    const params: any = {};
    params.entityId = entityId != null ? entityId : -1;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  getFormByDealScopes(entityId?: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/forms/deal/scopes`;
    let options = { ...this.options };
    let params: any = {};
    params.entityId = entityId != null ? entityId : -1;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  filterCustomFormByVisibleAboutCompany(
    overviewsConfigs: FieldConfigurationShortcut[],
    scope: SubModuleScopeEnum,
    entityId: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/forms/about-company/visible/scope/${scope}`;
    let params: any = {};
    params.entityId = entityId != null ? entityId : -1;
    let options = { ...this.options };
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, overviewsConfigs, options);
  }
}
