import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { TranslateService } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import {
  CustomForm,
  CustomSection,
  CustomTabView,
  CustomTabViewValues,
  FieldConfigurationShortcut,
  SubModuleScopeEnum,
} from 'models-lib';

@Injectable({
  providedIn: 'root',
})
export class FormBuilderService extends BaseHttpService {
  constructor(private httpClient: HttpClient, private translateService: TranslateService) {
    super('');
  }

  saveForm(customForm: CustomForm): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, customForm, options);
  }

  saveCustomTabView(customTabView: CustomTabView, customSectionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/custom-tab-views/${customSectionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, customTabView, options);
  }
  updateCustomTabView(customTabView: CustomTabView): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/custom-tab-views`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, customTabView, options);
  }

  saveCustomSection(customSection: CustomSection, customFormModuleId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/custom-sections/${customFormModuleId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, customSection, options);
  }

  saveSubmittedFormFormByTabView(customTabViewValues: CustomTabViewValues): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/custom-tab-views/submitted-form`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, customTabViewValues, options);
  }

  deleteCustomTabView(tabViewId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/custom-tab-views/${tabViewId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete(uri, options);
  }

  deleteCustomSection(customSectionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/custom-sections/${customSectionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete(uri, options);
  }

  getFormById(formId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/forms/${formId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  getCustomFieldsByModule(module: string): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/forms/module/${module}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  getFormByScope(scope: SubModuleScopeEnum, entityId?: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/forms/scope/${scope}`;
    let options = { ...this.options };
    let params: any = {};
    params.entityId = entityId != null ? entityId : -1;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  getCustomFormModuleDetailsByModuleName(moduleName: string): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/custom-modules-list/${moduleName}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  getCustomFormModuleDetailsByModuleNameList(moduleNameList: string[]): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/custom-modules-list`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, moduleNameList, options);
  }
  getFormByCustomTabViewId(tabViewId: number, entityId?: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/forms/tab-view/${tabViewId}`;
    let options = { ...this.options };
    let params: any = {};
    params.entityId = entityId != null ? entityId : -1;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  getMandatoryFieldByMandatoryFieldsEnum(dealId: number, mandatoryFieldsEnum): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/custom-field/${dealId}`;
    let options = { ...this.options };
    let params: any = {};
    params.mandatoryFieldsEnum = mandatoryFieldsEnum;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  getCustomFieldsByOverviewFields(overviewFieldsId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/custom-field/overview-fields/${overviewFieldsId}`;
    let options = { ...this.options };
    options.params = {};
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  getFormDetailsByCustomTabViewId(tabViewId: number, entityId?: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/forms/tab-view/details/${tabViewId}`;
    let options = { ...this.options };
    let params: any = {};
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
  getDealOverviewCustomForms(entityId?: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/forms/deal-overviews`;
    let options = { ...this.options };
    let params: any = {};
    params.entityId = entityId != null ? entityId : -1;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  getModulesList(): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/modules-list`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  getCustomFormModuleList(): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/custom-modules-list`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  getCustomSectionsListByModuleId(customFormModuleId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/custom-sections-list/${customFormModuleId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  getCustomTabviewsListBySectionId(customSectionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/custom-tab-views-list/${customSectionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  public deleteFieldsetById(fieldsetId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/fieldsets/${fieldsetId}/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  }

  public deleteFieldById(fieldId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/fields/${fieldId}/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  }

  public deleteOptionsByIds(ids: number[]): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/options`;
    let options = { ...this.options };

    let params: any = {};
    if (ids != null) {
      params.ids = ids;
    }

    options.params = params;
    return this.httpClient.delete<Observable<any>>(uri, options);
  }

  public getSubmittedForm(submittedFormId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/submittedForm/${submittedFormId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getCustomFieldsByRelatedOverviewIds(overviewIds: number[]): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/fields/overviews`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, overviewIds, options);
  }

  getAboutDealCustomFields(overviewIds: number[]): Observable<any> {
    const uri = `${this.baseResourceURI}/form-builder/fields/deal/all`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, overviewIds, options);
  }

  filterCustomFormByCheckedMandatoryOverviewIds(overviewIds: number[], scope: SubModuleScopeEnum): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/forms/overviews/scope/${scope}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, overviewIds, options);
  }

  filterCustomFormByVisibleOverviews(
    overviewsConfigs: FieldConfigurationShortcut[],
    scope: SubModuleScopeEnum,
    entityId: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/form-builder/forms/overviews/visible/scope/${scope}`;
    let params: any = {};
    params.entityId = entityId != null ? entityId : -1;
    let options = { ...this.options };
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
}
