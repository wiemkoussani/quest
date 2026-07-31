import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { TableModule } from 'primeng/table';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ToastModule } from 'primeng/toast';
import { HighchartsChartModule } from 'highcharts-angular';
import {
  ContactOtherCompanyWindowDisplayDirectiveModule,
  CountriesTreeDirectiveModule,
  CustomStepsModule,
  FeatureToggleDirectiveModule,
  GlobalSearchModule,
  KeyDateModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  SectorsTreeDirectiveModule,
  TextLimitPipeModule,
  QuestTableModule,
  CustomSpinnerModule,
} from 'utils-lib';
import { TranslateModule } from '@ngx-translate/core';
import { FileUploadModule } from 'ng2-file-upload';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { FirstLetterUppercasePipeModule } from '../utils/pipes/first-letter-upper-case.pipe';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ToolbarModule } from 'primeng/toolbar';
import { TooltipModule } from 'primeng/tooltip';
import { RadioButtonModule } from 'primeng/radiobutton';
import { FieldsetModule } from 'primeng/fieldset';
import { CalendarModule } from 'primeng/calendar';
import { TabViewModule } from 'primeng/tabview';
import { PanelModule } from 'primeng/panel';
import { MegaMenuModule } from 'primeng/megamenu';
import { MenubarModule } from 'primeng/menubar';
import { AccordionModule } from 'primeng/accordion';
import { SpeedDialModule } from 'primeng/speeddial';
import { SidebarModule } from 'primeng/sidebar';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { RippleModule } from 'primeng/ripple';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { CountryTreeModule } from '../utils/components/country-tree/country-tree.component';
import { ContactTypeTreeDirectiveModule } from '../utils/directives/contact-type-tree.directive';
import { ContactTypeTreeModule } from '../utils/components/contact-type/contact-type.component';
import { UtilsModule } from '../utils/utils.module';
import { CustomFormModule } from 'form-builder-lib';
import { CompanyAndDealModule } from 'company-deal-lib';
import { CompanyDetailsComponent } from './components/company-details/company-details/company-details.component';
import { NewCompaniesListComponent } from './components/new-companies-list/new-companies-list.component';
import { CompanyDashboardComponent } from './components/company-dashboard/company-dashboard.component';
import { CompanyOverviewComponent } from './components/company-overview/company-overview.component';
import { CompanyNewsComponent } from './components/company-news/company-news.component';
import { CompanyMonitoringComponent } from './components/company-monitoring/company-monitoring.component';
import {LimitToPipeModule} from "window-lib";
import {TimelineModule} from "primeng/timeline";
import { CardModule } from 'primeng/card';
import { PipelineModule } from '../pipeline/pipeline.module';
import { InputTextModule } from 'primeng/inputtext';
import { ButtonModule } from 'primeng/button';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    TableModule,
    ToolbarModule,
    TooltipModule,
    RadioButtonModule,
    FieldsetModule,
    CalendarModule,
    ConfirmDialogModule,
    ToastModule,
    TabViewModule,
    PanelModule,
    MegaMenuModule,
    MenubarModule,
    AccordionModule,
    SpeedDialModule,
    SidebarModule,
    OverlayPanelModule,
    RippleModule,
    AutoCompleteModule,
    FileUploadModule,
    TranslateModule,
    HighchartsChartModule,
    NumberFormatDirectiveModule,
    NumberFormatPipeModule,
    TextLimitPipeModule,
    SearchDirectiveModule,
    CountriesTreeDirectiveModule,
    SectorsTreeDirectiveModule,
    MultipleValuesGridColumnDirectiveModule,
    FeatureToggleDirectiveModule,
    QuestTableModule,
    FirstLetterUppercasePipeModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    CustomStepsModule,
    KeyDateModule,
    CustomFormModule,
    GlobalSearchModule,
    CompanyAndDealModule,
    SavedSearchModule,
    CountryTreeModule,
    ContactTypeTreeDirectiveModule,
    ContactTypeTreeModule,
    UtilsModule,
    CustomSpinnerModule,
    ImportFileDirectiveModule,
    GlobalDeleteDirectiveModule,
    LimitToPipeModule,
    TimelineModule,
    CardModule,
    PipelineModule,
    InputTextModule,
    ButtonModule,
  ],
  declarations: [
    CompanyDetailsComponent,
    NewCompaniesListComponent,
    CompanyDashboardComponent,
    CompanyOverviewComponent,
    CompanyNewsComponent,
    CompanyMonitoringComponent,
  ],
})
export class CompanyModule {}
