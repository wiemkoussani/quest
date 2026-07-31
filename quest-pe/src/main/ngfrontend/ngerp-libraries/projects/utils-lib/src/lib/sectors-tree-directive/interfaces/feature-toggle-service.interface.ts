export interface FeatureToggleServiceInterface {
  isCompanyPortal(): boolean;
  isVisible(key: string): boolean;
}
