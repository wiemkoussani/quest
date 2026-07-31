import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ProgressBarModule } from 'primeng/progressbar';
import { EsgService } from 'src/app/esg/services/esg.service';
import { PanelModule } from 'primeng/panel';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { TabViewModule } from 'primeng/tabview';
import { ImpactDataComponent } from './components/esg/impact-data/impact-data.component';
import { ActionPlanComponent } from './components/esg/action-plan/action-plan.component';
import { AddActionPlanComponent } from './components/esg/add-action-plan/add-action-plan.component';
import { CertificationsOptionsComponent } from './components/esg/certifications-options/certifications-options.component';
import { EnhancementsOptionsComponent } from './components/esg/enhancements-options/enhancements-options.component';
import { EsgWindowComponent } from './components/esg/esg-window/esg-window.component';
import { IncidentsOptionsComponent } from './components/esg/incidents-options/incidents-options.component';
import { MonitoringActionPlanComponent } from './components/esg/monitoring-action-plan/monitoring-action-plan.component';
import { RiskRatingsOptionsComponent } from './components/esg/risk-ratings-options/risk-ratings-options.component';
import { VisitHistoryOptionsComponent } from './components/esg/visit-history-options/visit-history-options.component';
import { BankingImpactComponent } from './components/esg/impact-data/banking-impact/banking-impact.component';
import { ClassicImpactComponent } from './components/esg/impact-data/classic-impact/classic-impact.component';
import { InsuranceImpactComponent } from './components/esg/impact-data/insurance-impact/insurance-impact.component';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { TableModule } from 'primeng/table';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { ToastModule } from 'primeng/toast';
import { CalendarModule } from 'primeng/calendar';
import {
  ContactOtherCompanyWindowDisplayDirectiveModule,
  CountriesTreeDirectiveModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  InputValidationDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  StripHtmlPipeModule,
  TextLimitPipeModule,
  UploadFileModule,
  QuestTableModule,
  TranslatePipeModule,
} from 'utils-lib';
import { AddActionPlanHitoryComponent } from './components/esg/add-action-plan-hitory/add-action-plan-hitory.component';
import { ChipsModule } from 'primeng/chips';
import { AddImpactIndicatorComponent } from './components/esg/impact-data/add-impact-indicator/add-impact-indicator.component';
import { AddImpactAccidentComponent } from './components/esg/impact-data/add-impact-accident/add-impact-accident.component';
import { CountryTreeModule } from '../utils/components/country-tree/country-tree.component';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { TranslateModule } from '@ngx-translate/core';
import { AddSiteComponent } from './components/add-site/add-site.component';
import { ContactService } from '../crm-contact/services/contact.service';
import { SliderModule } from 'primeng/slider';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ToolbarModule } from 'primeng/toolbar';
import { DialogModule } from 'primeng/dialog';
import { RadioButtonModule } from 'primeng/radiobutton';
import { CheckboxModule } from 'primeng/checkbox';
import { AccordionModule } from 'primeng/accordion';
import { FieldsetModule } from 'primeng/fieldset';
import { TooltipModule } from 'primeng/tooltip';
import { CustomFormModule } from 'form-builder-lib';
import { ApsRisksAndOpportunitiesComponent } from './components/esg/asprisks-and-opportunities/aps-risks-and-opportunities.component';
import { CrmContactModule } from '../crm-contact/crm-contact.module';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { SidebarModule } from 'primeng/sidebar';
import { SpeedDialModule } from 'primeng/speeddial';
import { RippleModule } from 'primeng/ripple';
import { ApsPredictionValidationComponent } from './components/esg/aps-prediction-validation/aps-prediction-validation.component';
import { UtilsModule } from '../utils/utils.module';

@NgModule({
  imports: [
    ChipsModule,
    CountriesTreeDirectiveModule,
    SearchDirectiveModule,
    CommonModule,
    FormsModule,
    PanelModule,
    OverlayPanelModule,
    TabViewModule,
    AutoCompleteModule,
    TableModule,
    ToolbarModule,
    FroalaEditorModule,
    FroalaViewModule,
    ConfirmDialogModule,
    TextLimitPipeModule,
    ToastModule,
    DialogModule,
    CalendarModule,
    RadioButtonModule,
    SliderModule,
    CheckboxModule,
    AccordionModule,
    FieldsetModule,
    NumberFormatDirectiveModule,
    NumberFormatPipeModule,
    FroalaDirectiveModule,
    UploadFileModule,
    InputValidationDirectiveModule,
    QuestTableModule,
    ReactiveFormsModule,
    CountryTreeModule,
    ProgressBarModule,
    ImportFileDirectiveModule,
    FeatureToggleDirectiveModule,
    TranslateModule,
    TooltipModule,
    StripHtmlPipeModule,
    CustomFormModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    CrmContactModule,
    SavedSearchModule,
    GlobalSearchModule,
    SidebarModule,
    SpeedDialModule,
    RippleModule,
    UtilsModule,
    TranslatePipeModule,
  ],
  declarations: [
    ActionPlanComponent,
    ImpactDataComponent,
    AddActionPlanComponent,
    CertificationsOptionsComponent,
    EnhancementsOptionsComponent,
    EsgWindowComponent,
    IncidentsOptionsComponent,
    MonitoringActionPlanComponent,
    RiskRatingsOptionsComponent,
    VisitHistoryOptionsComponent,
    BankingImpactComponent,
    ClassicImpactComponent,
    InsuranceImpactComponent,
    AddActionPlanHitoryComponent,
    AddImpactIndicatorComponent,
    AddImpactAccidentComponent,
    AddSiteComponent,
    ApsRisksAndOpportunitiesComponent,
    ApsPredictionValidationComponent,
  ],
  providers: [EsgService, ContactService],
  exports: [ClassicImpactComponent],
  // entryComponents: [
  //   ImpactDataComponent,
  //   ActionPlanComponent,
  //   AddActionPlanComponent,
  //   CertificationsOptionsComponent,
  //   EnhancementsOptionsComponent,
  //   EsgWindowComponent,
  //   IncidentsOptionsComponent,
  //   MonitoringActionPlanComponent,
  //   RiskRatingsOptionsComponent,
  //   VisitHistoryOptionsComponent,
  //   BankingImpactComponent,
  //   ClassicImpactComponent,
  //   InsuranceImpactComponent,
  //   AddActionPlanHitoryComponent,
  //   AddImpactAccidentComponent,
  //   AddImpactIndicatorComponent,
  //   AddSiteComponent,
  // ],
})
export class EsgModule {}
