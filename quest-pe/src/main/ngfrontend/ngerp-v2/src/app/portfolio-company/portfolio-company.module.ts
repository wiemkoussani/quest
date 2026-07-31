import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { PortfolioListComponent } from './components/portfolio-list/portfolio-list.component';
import { TableModule } from 'primeng/table';
import {
  CountriesTreeDirectiveModule,
  FeatureToggleDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  SectorsTreeDirectiveModule,
  TextLimitPipeModule,
  MultipleFormatPipeModule,
  RateFormatPipeModule,
  QuestTableModule,
} from 'utils-lib';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { SelectButtonModule } from 'primeng/selectbutton';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { TooltipModule } from 'primeng/tooltip';
import { ToolbarModule } from 'primeng/toolbar';
import { ProgressBarModule } from 'primeng/progressbar';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { CountryTreeModule } from '../utils/components/country-tree/country-tree.component';
import { SectorTreeModule } from '../utils/components/sectors-tree/sectors-tree.component';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { TranslateModule } from '@ngx-translate/core';
import { CheckboxModule } from 'primeng/checkbox';
import { SafeStylePipeModule } from '../utils/pipes/safe-style.pipe';
import { AddPerformanceSimulationHistoryComponent } from './components/add-performance-simulation-history/add-performance-simulation-history.component';
import { PortfolioHistoryComponent } from './components/portfolio-history/portfolio-history.component';
import { InputSwitchModule } from 'primeng/inputswitch';
import { FieldsetModule } from 'primeng/fieldset';
import { CrmContactModule } from '../crm-contact/crm-contact.module';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { SidebarModule } from 'primeng/sidebar';
import { SpeedDialModule } from 'primeng/speeddial';
import { UtilsModule } from '../utils/utils.module';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    TableModule,
    NumberFormatPipeModule,
    RateFormatPipeModule,
    MultipleFormatPipeModule,
    calendarModule,
    SelectButtonModule,
    AutoCompleteModule,
    TooltipModule,
    ToolbarModule,
    TextLimitPipeModule,
    SearchDirectiveModule,
    CountriesTreeDirectiveModule,
    SectorsTreeDirectiveModule,
    ProgressBarModule,
    OverlayPanelModule,
    FroalaViewModule.forRoot(),
    ReactiveFormsModule,
    CountryTreeModule,
    SectorTreeModule,
    QuestTableModule,
    ImportFileDirectiveModule,
    TranslateModule,
    CheckboxModule,
    FeatureToggleDirectiveModule,
    SafeStylePipeModule,
    NumberFormatDirectiveModule,
    InputSwitchModule,
    FieldsetModule,
    CrmContactModule,
    SavedSearchModule,
    SidebarModule,
    SpeedDialModule,
    UtilsModule,
  ],
  declarations: [PortfolioListComponent, AddPerformanceSimulationHistoryComponent, PortfolioHistoryComponent],
  // entryComponents: [PortfolioListComponent, AddPerformanceSimulationHistoryComponent, PortfolioHistoryComponent],
})
export class PortfolioCompanyModule {}
