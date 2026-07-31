import { CUSTOM_ELEMENTS_SCHEMA, NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { DealDetailsComponent } from './components/deal-details/deal-details.component';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { DropdownModule } from 'primeng/dropdown';
import { AccordionModule } from 'primeng/accordion';
import { ToastModule } from 'primeng/toast';
import { PanelModule } from 'primeng/panel';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ProfileComponent } from './components/deal-details/profile/profile.component';
import { ActivitiesMeetingsComponent } from './components/deal-details/profile/activities-meetings/activities-meetings.component';
import { GovernanceMeetingsComponent } from './components/deal-details/profile/activities-meetings/governance-meetings/governance-meetings.component';
import { CardModule } from 'primeng/card';
import { FieldsetModule } from 'primeng/fieldset';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { CalendarModule } from 'primeng/calendar';
import { DialogModule } from 'primeng/dialog';
import { FileUploadModule } from 'ng2-file-upload';
import { TooltipModule } from 'primeng/tooltip';
import {
  ContactOtherCompanyWindowDisplayDirectiveModule,
  CountriesTreeDirectiveModule,
  CustomFieldValuePipeModule,
  CustomStepsModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  ImageCropResizeModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  SectorsTreeDirectiveModule,
  StripHtmlPipeModule,
  TableFilterDirectiveModule,
  TextLimitPipeModule,
  TranslatePipeModule,
  UploadFileModule,
  QuestTableModule,
  CustomSpinnerModule,
} from 'utils-lib';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { SliderModule } from 'primeng/slider';
import { SelectButtonModule } from 'primeng/selectbutton';
import { CheckboxModule } from 'primeng/checkbox';
import { InputTextModule } from 'primeng/inputtext';
import { SearchService } from '../utils/services/search.service';
import { CompanyAndDealModule } from 'company-deal-lib';
import { ExitComponent } from './components/deal-details/exit/exit.component';
import { ProgressBarModule } from 'primeng/progressbar';
import { DealLifeCycleStepsComponent } from './components/deal-life-cycle-steps/deal-life-cycle-steps.component';
import { InputTextareaModule } from 'primeng/inputtextarea';
import { GovernanceMeetingsDialogComponent } from './components/deal-details/profile/activities-meetings/governance-meetings/governance-meetings-dialog/governance-meetings-dialog.component';
import { CompanyDealComponent } from './components/deal-details/profile/company-deal/company-deal.component';
import { PhaseHistoryComponent } from './components/deal-details/profile/phase-history/phase-history.component';
import { WorkflowDetailsComponent } from './components/deal-details/profile/workflow-details/workflow-details.component';
import { DealCompanyDashboardComponent } from './components/deal-details/profile/deal-company-dashboard/deal-company-dashboard.component';
import { DealProfileActiveViewService } from './services/deal-profile-active-view.service';
import { DealOverviewIndicatorsDialogComponent } from './components/deal-details/profile/deal-overview-indicators-dialog/deal-overview-indicators-dialog.component';
import { FirstLetterUppercasePipeModule } from '../utils/pipes/first-letter-upper-case.pipe';
import { FillMandatoryFieldsComponent } from './components/fill-mandatory-fields/fill-mandatory-fields.component';
import { DealProcessComponent } from './components/deal-details/deal-process/deal-process.component';
import { PlannedProcessComponent } from './components/deal-details/deal-process/planned-process/planned-process.component';
import { ExtraProcessComponent } from './components/deal-details/deal-process/extra-process/extra-process.component';
import { ProcessCatalogComponent } from './components/deal-details/deal-process/process-catalog/process-catalog.component';
import { OrderedItemsComponent, ProcessItemsModule } from '../utils/components/process-items/ordered-items.component';
import { ArtifactListComponent } from './components/deal-details/deal-process/artifact-list/artifact-list/artifact-list.component';
import { LaunchedProcessComponent } from './components/deal-details/deal-process/launched-process/lanched-process/launched-process.component';
import { LimitToPipeModule } from 'window-lib';
import { ProcessDiscussionComponent } from './components/deal-details/deal-process/process-discussion/process-discussion.component';
import { ProcessDiscussionBoxComponent } from './components/deal-details/deal-process/process-discussion-box/process-discussion-box.component';
import { TranslateModule } from '@ngx-translate/core';
import { FinancialMetricSummaryComponent } from './components/deal-details/profile/financial-metric-summary/financial-metric-summary.component';
import { CREATE_DEAL_COMPANY_DASHBOARD_TOKEN } from './models/DealCompanyDashboardToken';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { DealStakeholderComponent } from './components/deal-details/profile/stakeholder/deal-stakeholder/deal-stakeholder.component';
import { AddOtherOperationTypeComponent } from './components/deal-details/profile/add-other-operation-type/add-other-operation-type.component';
import { ArrayToStringPipeModule } from '../utils/pipes/array-to-string.pipe';
import { RadioButtonModule } from 'primeng/radiobutton';
import { InputSwitchModule } from 'primeng/inputswitch';
import { ToolbarModule } from 'primeng/toolbar';
import { MegaMenuModule } from 'primeng/megamenu';
import { MenubarModule } from 'primeng/menubar';
import { SidebarModule } from 'primeng/sidebar';
import { TreeTableModule } from 'primeng/treetable';
import { SharedModule, MessageService } from 'primeng/api';
import { StakeholderComponent } from './components/deal-details/profile/stakeholder/stakeholder.component';
import { RelatedDealsComponent } from './components/deal-details/profile/related-deals/related-deals.component';
import { EditMultiplesComponent } from './components/deal-details/profile/overview-sections/edit-multiples/edit-multiples.component';
import { EditCashInCashOutComponent } from './components/deal-details/profile/overview-sections/edit-cash-in-cash-out/edit-cash-in-cash-out.component';
import { EditMainInformationsComponent } from './components/deal-details/profile/overview-sections/edit-main-informations/edit-main-informations.component';
import { EditCompanySizeComponent } from './components/deal-details/profile/overview-sections/edit-company-size/edit-company-size.component';
import { EditCompanyProfileComponent } from './components/deal-details/profile/overview-sections/edit-company-profile/edit-company-profile.component';
import { CustomFormModule } from 'form-builder-lib';
import { EditMainTermsComponent } from './components/deal-details/profile/overview-sections/edit-main-terms/edit-main-terms.component';
import { EditDealInformationsComponent } from './components/deal-details/profile/overview-sections/edit-deal-informations/edit-deal-informations.component';
import { EditIcApprovalComponent } from './components/deal-details/profile/overview-sections/edit-ic-approval/edit-ic-approval.component';
import { SplitPipeModule } from '../utils/pipes/split.pipe';
import { OverviewFieldsComponent } from './components/deal-details/profile/overview-fields/overview-fields/overview-fields.component';
import { OverviewFieldsUtilComponent } from './components/deal-details/profile/overview-fields/overview-fields-util/overview-fields-util.component';
import { DealCompanyDashboardFieldsComponent } from './components/deal-details/profile/deal-company-dashboard-fields/deal-company-dashboard-fields.component';
import { DealDetailsHeaderComponent } from './components/deal-details/deal-details-header/deal-details-header.component';
import { TagModule } from 'primeng/tag';
import { PanelMenuModule } from 'primeng/panelmenu';
import { EsgService } from '../esg/services/esg.service';
import { DealKeyContactsComponent } from './components/deal-details/profile/deal-key-contacts/deal-key-contacts.component';
import { AddKeyContactComponent } from './components/deal-details/profile/deal-key-contacts/add-key-contact/add-key-contact.component';
import { DealAuditorsComponent } from './components/deal-details/profile/stakeholder/deal-auditors/deal-auditors.component';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { AboutDealAndCompanyFieldsService } from './services/about-deal-and-company-fields.service';
import { CustomAboutCompanyComponent } from './components/custom-about-company/custom-about-company.component';
import { AssociatedDealsComponent } from './components/associated-deals/associated-deals.component';
import { CustomAboutDealComponent } from './components/deal-details/profile/custom-about-deal/custom-about-deal.component';
import { TaskOpportunityHistoryComponent } from './components/task-opportunity-history/task-opportunity-history.component';
import { FillMandatoryAboutCompanyFieldsComponent } from './components/fill-mandatory-about-company-fields/fill-mandatory-about-company-fields.component';
import { defineElement } from '@lordicon/element';
import lottie from 'lottie-web';
import { DealCompanyDashboardSnapComponent } from './components/deal-details/profile/deal-company-dashboard-snap/deal-company-dashboard-snap.component';
import { DealFinancialStructureComponent } from './components/deal-details/profile/deal-financial-structure/deal-financial-structure.component';
import { InvestmentParametersComponent } from './components/deal-details/profile/investment-parameters/investment-parameters.component';
import { InvestmentTimelineComponent } from './components/deal-details/profile/investment-timeline/investment-timeline.component';
import { EditDealProfileComponent } from './components/deal-details/profile/overview-sections/edit-deal-profile/edit-deal-profile.component';
import { TimelineModule } from 'primeng/timeline';
import { TabViewModule } from 'primeng/tabview';
import { StepsModule } from 'primeng/steps';
import { CarouselModule } from 'primeng/carousel';
import { DeliverablesModule } from '../deliverables/deliverables.module';
import { DealCompanyDashboardContainerComponent } from './components/deal-details/profile/deal-company-dashboard-container/deal-company-dashboard-container.component';
import { TreeSelectModule } from 'primeng/treeselect';
import { RippleModule } from 'primeng/ripple';
import { ChartModule } from 'primeng/chart';
import { SpeedDialModule } from 'primeng/speeddial';
import { HighchartsChartModule } from 'highcharts-angular';
import { DealFinancialsComponent } from './components/deal-details/deal-financials/deal-financials.component';
import { ProgressSpinnerModule } from 'primeng/progressspinner';

@NgModule({
  imports: [
    ContactOtherCompanyWindowDisplayDirectiveModule,
    RadioButtonModule,
    PanelModule,
    FroalaEditorModule,
    FroalaViewModule,
    ToastModule,
    OverlayPanelModule,
    AccordionModule,
    AutoCompleteModule,
    FormsModule,
    CommonModule,
    ButtonModule,
    FieldsetModule,
    TableModule,
    CalendarModule,
    DialogModule,
    FileUploadModule,
    TooltipModule,
    NumberFormatPipeModule,
    ConfirmDialogModule,
    SliderModule,
    ReactiveFormsModule,
    SelectButtonModule,
    CheckboxModule,
    FileUploadModule,
    RadioButtonModule,
    InputTextModule,
    DropdownModule,
    InputSwitchModule,
    ToolbarModule,
    ProgressBarModule,
    MegaMenuModule,
    MenubarModule,
    NumberFormatDirectiveModule,
    InputTextareaModule,
    FroalaDirectiveModule,
    SearchDirectiveModule,
    CountriesTreeDirectiveModule,
    UploadFileModule,
    SectorsTreeDirectiveModule,
    InputValidationDirectiveModule,
    TableFilterDirectiveModule,
    CustomStepsModule,
    SidebarModule,
    MultipleValuesGridColumnDirectiveModule,
    FirstLetterUppercasePipeModule,
    QuestTableModule,
    ProcessItemsModule,
    LimitToPipeModule,
    TranslateModule,
    FeatureToggleDirectiveModule,
    TreeTableModule,
    GlobalDeleteDirectiveModule,
    ArrayToStringPipeModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    CustomFormModule,
    CustomFieldValuePipeModule,
    StripHtmlPipeModule,
    SplitPipeModule,
    ImageCropResizeModule,
    TagModule,
    PanelMenuModule,
    GlobalSearchModule,
    PanelMenuModule,
    SavedSearchModule,
    CompanyAndDealModule,
    TextLimitPipeModule,
    TranslateModule,
    TranslatePipeModule,
    CommonModule,
    RadioButtonModule,
    SharedModule,
    CardModule,
    TimelineModule,
    TabViewModule,
    StepsModule,
    CarouselModule,
    DeliverablesModule,
    TreeSelectModule,
    RippleModule,
    CustomStepsModule,
    CommonModule,
    ChartModule,
    SpeedDialModule,
    HighchartsChartModule,
    CustomSpinnerModule,
    ProgressSpinnerModule,
  ],
  declarations: [
    DealDetailsComponent,
    ProfileComponent,
    ActivitiesMeetingsComponent,
    GovernanceMeetingsComponent,
    ExitComponent,
    DealLifeCycleStepsComponent,
    DealLifeCycleStepsComponent,
    DealLifeCycleStepsComponent,
    GovernanceMeetingsDialogComponent,
    CompanyDealComponent,
    PhaseHistoryComponent,
    WorkflowDetailsComponent,
    DealCompanyDashboardComponent,
    DealOverviewIndicatorsDialogComponent,
    FillMandatoryFieldsComponent,
    DealProcessComponent,
    PlannedProcessComponent,
    ExtraProcessComponent,
    ProcessCatalogComponent,
    ProcessCatalogComponent,
    LaunchedProcessComponent,
    ArtifactListComponent,
    ProcessDiscussionComponent,
    ProcessDiscussionBoxComponent,
    FinancialMetricSummaryComponent,
    DealStakeholderComponent,
    AddOtherOperationTypeComponent,
    StakeholderComponent,
    RelatedDealsComponent,
    EditMultiplesComponent,
    EditCashInCashOutComponent,
    EditCashInCashOutComponent,
    EditMainInformationsComponent,
    EditCompanySizeComponent,
    EditCompanyProfileComponent,
    EditMainTermsComponent,
    EditDealInformationsComponent,
    EditIcApprovalComponent,
    OverviewFieldsComponent,
    OverviewFieldsUtilComponent,
    DealCompanyDashboardFieldsComponent,
    DealDetailsHeaderComponent,
    DealKeyContactsComponent,
    AddKeyContactComponent,
    DealAuditorsComponent,
    CustomAboutCompanyComponent,
    AssociatedDealsComponent,
    CustomAboutDealComponent,
    TaskOpportunityHistoryComponent,
    FillMandatoryAboutCompanyFieldsComponent,
    DealCompanyDashboardSnapComponent,
    DealFinancialStructureComponent,
    InvestmentParametersComponent,
    InvestmentTimelineComponent,
    EditCashInCashOutComponent,
    EditDealProfileComponent,
    DealCompanyDashboardContainerComponent,
    DealFinancialsComponent,
  ],
  exports: [OverviewFieldsComponent, CustomAboutDealComponent, CustomAboutCompanyComponent, AssociatedDealsComponent],
  providers: [
    SearchService,
    MessageService,
    DealProfileActiveViewService,
    EsgService,
    { provide: 'AboutDealAndCompanyFieldsService', useClass: AboutDealAndCompanyFieldsService },
    {
      provide: CREATE_DEAL_COMPANY_DASHBOARD_TOKEN,
      useValue: DealCompanyDashboardComponent,
    },
  ],

  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class PipelineModule {
  constructor() {
    defineElement(lottie.loadAnimation);
  }
}
