import { ModuleWithProviders, NgModule } from '@angular/core';
import { CountriesTreeDirective } from './directives/countries-tree.directive';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { FormsModule } from '@angular/forms';
import { SearchDirectiveModule } from '../search-directive/search-directive.module';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { TreeModule } from 'primeng/tree';
import { CheckboxModule } from 'primeng/checkbox';
import { ButtonModule } from 'primeng/button';
import { CommonModule } from '@angular/common';
import { InputTextModule } from 'primeng/inputtext';
import { SectorTreePercentageDistributionComponent } from './Components/sector-tree-percentage-distribution/sector-tree-percentage-distribution.component';
import { TableModule } from 'primeng/table';
import { TreePercentageDistributionComponent } from './Components/tree-percentage-distribution/tree-percentage-distribution.component';
import { CustomTreeComponent } from './Components/custom-tree/custom-tree.component';

@NgModule({
  declarations: [
    CountriesTreeDirective,
    CustomTreeComponent,
    SectorTreePercentageDistributionComponent,
    TreePercentageDistributionComponent,
  ],
  exports: [
    CountriesTreeDirective,
    CustomTreeComponent,
    SectorTreePercentageDistributionComponent,
    TreePercentageDistributionComponent,
  ],
  imports: [
    AutoCompleteModule,
    FormsModule,
    SearchDirectiveModule,
    OverlayPanelModule,
    TreeModule,
    CheckboxModule,
    ButtonModule,
    CommonModule,
    InputTextModule,
    TableModule,
  ],
  providers: [],
})
export class CountriesTreeDirectiveModule {
  public static forRoot(DealService, PortfolioService, ParameterStorageService): ModuleWithProviders<any> {
    return {
      ngModule: CountriesTreeDirectiveModule,
      providers: [
        { provide: 'DealService', useClass: DealService },
        { provide: 'PortfolioService', useClass: PortfolioService },
        { provide: 'ParameterStorageService', useClass: ParameterStorageService },
      ],
    };
  }
}
