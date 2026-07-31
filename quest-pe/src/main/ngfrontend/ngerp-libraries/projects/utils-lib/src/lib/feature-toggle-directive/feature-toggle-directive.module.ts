import { ModuleWithProviders, NgModule } from '@angular/core';
import { FeatureToggleDirective } from './directives/feature-toggle.directive';

@NgModule({
  declarations: [FeatureToggleDirective],
  exports: [FeatureToggleDirective],
})
export class FeatureToggleDirectiveModule {
  public static forRoot(CONFIG, QuestConfigService): ModuleWithProviders<any> {
    return {
      ngModule: FeatureToggleDirectiveModule,
      providers: [
        { provide: 'CONFIG', useValue: CONFIG },
        { provide: 'QuestConfigService', useExisting: QuestConfigService },
      ],
    };
  }
}
