import { ModuleWithProviders, NgModule } from '@angular/core';
import { SectorsTreeDirective } from './directives/sectors-tree.directive';

@NgModule({
  declarations: [SectorsTreeDirective],
  exports: [SectorsTreeDirective],
})
export class SectorsTreeDirectiveModule {
  public static forRoot(
    DealService,
    PortfolioService,
    ParameterStorageService,
    FeatureToggleService,
  ): ModuleWithProviders<any> {
    return {
      ngModule: SectorsTreeDirectiveModule,
      providers: [
        { provide: 'DealService', useClass: DealService },
        { provide: 'PortfolioService', useClass: PortfolioService },
        { provide: 'ParameterStorageService', useClass: ParameterStorageService },
        { provide: 'FeatureToggleService', useClass: FeatureToggleService },
      ],
    };
  }
}
