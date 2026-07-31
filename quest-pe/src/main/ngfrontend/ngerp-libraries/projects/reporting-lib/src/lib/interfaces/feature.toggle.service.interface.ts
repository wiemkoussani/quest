export interface FeatureToggleServiceInterface {
  isApplicable(key: string): boolean;
}
