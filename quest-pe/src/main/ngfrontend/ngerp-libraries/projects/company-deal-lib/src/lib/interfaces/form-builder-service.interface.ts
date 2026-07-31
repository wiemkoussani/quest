import { FieldConfigurationShortcut, SubModuleScopeEnum } from 'models-lib';
import { Observable } from 'rxjs';

export interface FormBuilderServiceInterface {
  getCustomForm(
    scope: SubModuleScopeEnum,
    entityId: number,
    overviewsConfigs?: FieldConfigurationShortcut[],
  ): Observable<any>;

  getCustomFieldsByRelatedOverviewIds(overviewIds: number[]): Observable<any>;
  getFormByScope(scope: SubModuleScopeEnum, entityId?: number): Observable<any>;
  getFormByDealScopes(): Observable<any>;
  getAboutDealCustomFields(): Observable<any>;
}
