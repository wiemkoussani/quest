import {
  SubModuleScopeEnum,
  FieldConfigurationShortcut,
  CustomForm,
  CustomTabView,
  CustomTabViewValues,
  CustomSection,
} from 'models-lib';
import { Observable } from 'rxjs';

export interface FormBuilderServiceInterface {
  filterCustomFormByVisibleOverviews(
    overviewsConfigs: FieldConfigurationShortcut[],
    scope: SubModuleScopeEnum,
    entityId: number,
  ): Observable<any>;

  filterCustomFormByVisibleOverviewsAndCustomTabViewId(
    overviewsConfigs: FieldConfigurationShortcut[],
    customTabViewId: number,
    entityId: number,
  ): Observable<any>;
  filterCustomFormByVisibleAboutCompany(
    overviewsConfigs: FieldConfigurationShortcut[],
    scope: SubModuleScopeEnum,
    entityId: number,
  ): Observable<any>;

  getFormByScope(scope: SubModuleScopeEnum, entityId?: number): Observable<any>;

  saveForm(customForm: CustomForm): Observable<any>;

  getModulesList(): Observable<any>;

  getCustomFormModuleList(): Observable<any>;

  getCustomSectionsListByModuleId(moduleId: number): Observable<any>;

  getCustomTabviewsListBySectionId(sectionId: number): Observable<any>;

  getFormByCustomTabViewId(tabViewId: number, entityId?: number): Observable<any>;

  saveCustomTabView(customTabView: CustomTabView, customSectionId: number): Observable<any>;
  updateCustomTabView(customTabView: CustomTabView): Observable<any>;
  saveCustomSection(customSection: CustomSection, customFormModuleId: number): Observable<any>;

  deleteCustomTabView(tabViewId: number): Observable<any>;

  deleteCustomSection(customSectionId: number): Observable<any>;

  saveSubmittedFormFormByTabView(customTabViewValues: CustomTabViewValues): Observable<any>;
  getMandatoryFieldByMandatoryFieldsEnum(dealId: number, mandatoryFieldsEnum): Observable<any>;
  getCustomFieldsByOverviewFields(overviewFieldsId: number): Observable<any>;
}
