export interface FeatureToggleServiceInterface {
  isVisible(key: string): boolean;
}
