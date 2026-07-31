export interface FeatureToggleServiceInterface {
  isEnabled(feature: string): boolean;
  isEnabledTab(tab: string): boolean;
  isEnabledFields(field: string): boolean;
  isEnabledCssClass(cssClass: string): boolean;
  isEnabledParameter(param: string): boolean;
  isErp(): boolean;
  isCompanyPortal(): boolean;
  isVisible(key: string): boolean;
  isApplicable(key: string): boolean;
}
