import { ImportFileComponent } from './utils/components/import-file/import-file.component';
import { CapitalCallsDistributionsModule } from './capital-calls-distributions/capital-calls-distributions.module';
import { CsvInjectionDirective } from './utils/validators/csv-injection.directive';
import { SplitPipeModule } from './utils/pipes/split.pipe';
import { FirstLetterUppercasePipeModule } from './utils/pipes/first-letter-upper-case.pipe';
import { ConfirmationService, MessageService, SharedModule } from 'primeng/api';
import { TreeTableModule } from 'primeng/treetable';
import { SplitButtonModule } from 'primeng/splitbutton';
import { BrowserModule, Title } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { APP_INITIALIZER, NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import {
  HTTP_INTERCEPTORS,
  HttpClient,
  HttpClientModule,
  provideHttpClient,
  withInterceptorsFromDi,
} from '@angular/common/http';
import { LoadingBarHttpClientModule } from '@ngx-loading-bar/http-client';
import { AppComponent } from './app.component';
import { MenuModule } from 'primeng/menu';
import { ToolbarModule } from 'primeng/toolbar';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { CarouselModule } from 'primeng/carousel';
import { ProgressBarModule } from 'primeng/progressbar';
import { TooltipModule } from 'primeng/tooltip';
import { MenubarModule } from 'primeng/menubar';
import { InputSwitchModule } from 'primeng/inputswitch';
import { DynamicModalComponent, DynamicWindowComponent, WindowModule } from 'window-lib';
import { AlertsService } from './alerts/services/alerts.service';
import { ActivityService } from './crm-activity/services/activity.service';
import { FieldsetModule } from 'primeng/fieldset';
import { CheckboxModule } from 'primeng/checkbox';
import { RadioButtonModule } from 'primeng/radiobutton';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { InputTextModule } from 'primeng/inputtext';
import { MailModule } from './utils/components/mail/mail.component';
import { ChipsModule } from 'primeng/chips';
import { TreeModule } from 'primeng/tree';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import {
  ContactOtherCompanyWindowDisplayDirectiveModule,
  CountriesTreeDirectiveModule,
  CustomFieldValuePipe,
  CustomFieldValuePipeModule,
  FeatureToggleDirectiveModule,
  GlobalSearchModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  NotificationModule,
  NumberFormatDirectiveModule,
  NumberFormatPipe,
  NumberFormatPipeModule,
  QuestTableModule,
  SearchDirectiveModule,
  SectorsTreeDirectiveModule,
  StripHtmlPipe,
  StripHtmlPipeModule,
  TextEditorComponent,
  TextEditorModule,
  TextLimitPipeModule,
  TranslatePipeModule,
  UploadFileModule,
  EmailEditorModule,
} from 'utils-lib';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { TableModule } from 'primeng/table';
import { TabViewModule } from 'primeng/tabview';
import { CardModule } from 'primeng/card';
import { SelectButtonModule } from 'primeng/selectbutton';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { CustomAutoCompleteModule } from './core/CustomAutocomplete/autocomplete';
import { DropdownModule } from 'primeng/dropdown';
import { ParametersService } from './parameters/services/parameters.service';
import { CalendarService } from './calendar/services/calendar.service';
import { UsersService } from './user-management/services/users.services';
import { InvestorporatlmanagmentService } from './user-management/services/investorportalmanagment.services';
import { RolesService } from './user-management/services/roles.services';
import { CompanyportalmanagmentService } from './user-management/services/company-portal-management.services';
import { ProfileService } from './user-management/services/profile.service';
import { CommonModule, DatePipe } from '@angular/common';
import { FlatpickrModule } from 'angularx-flatpickr';
import { CalendarModule, DateAdapter } from 'angular-calendar';
import { adapterFactory } from 'angular-calendar/date-adapters/date-fns';
import { ToastModule } from 'primeng/toast';
import { BlockUIModule } from 'primeng/blockui';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { FileUploadModule } from 'ng2-file-upload';
import { PaginatorModule } from 'primeng/paginator';
import { PanelModule } from 'primeng/panel';
import { UploadService } from './utils/services/upload.service';
import { DateTransformerInterceptor } from './utils/interceptors/date-transformer.interceptor';
import { AppRoutingModule } from './app-routing.module';
import { WorkflowDealComponent } from './utils/components/workflow-deal/workflow-deal.component';
import { AuthActivate } from './auth-activate';
import { PipelineService } from './pipeline/services/pipeline.service';
import { InvestorsService } from './investors/services/investors.service';
import { initializeApp, initializeConfiguration, initializeCssConfig } from './utils/config/app-initializer';
import { ParametersService as GlobalParametersService } from './utils/services/parameters.service';
import { CoreModule } from './core/core.module';
import { OrderListModule } from 'primeng/orderlist';
import { ReportingAmountFormatInterceptor } from 'src/app/utils/interceptors/reporting-amount-format.interceptor';
import { DealService } from 'src/app/deal/services/deal.service';
import { GalleriaModule } from 'primeng/galleria';
import { TranslateLoader, TranslateModule, TranslatePipe, TranslateService } from '@ngx-translate/core';
import { TranslateHttpLoader } from '@ngx-translate/http-loader';
import { ScrollPanelModule } from 'primeng/scrollpanel';
import { ArrayToStringPipeModule } from './utils/pipes/array-to-string.pipe';
import { PortfolioService } from './portfolio-company/services/portfolio.service';
import { ContactService } from './crm-contact/services/contact.service';
import { PhoneModule } from './utils/components/phone/phone.component';
import { GlobalDeleteDirectiveModule } from './utils/directives/global-delete.directive';
import { DeletionDetailsComponent } from './utils/components/deletion-details/deletion-details.component';
import { ContactTypeTreeDirectiveModule } from './utils/directives/contact-type-tree.directive';
import { DisplayConfigService } from './parameters/services/DisplayConfig.service';
import { IgxExcelModule } from 'igniteui-angular-excel';
import { IgxSpreadsheetModule } from 'igniteui-angular-spreadsheet';
import { ImportFileDirectiveModule } from './utils/directives/import-file.directive';
import { ReleaseNotesModule } from './release-notes/release-notes.module';
import { RealTimeChatModule } from 'chat-lib';
import { DialogService } from 'primeng/dynamicdialog';
import { GoogleCalendarService } from './external-event/services/google-calendar.service';
import { TeamsCalendarService } from './external-event/services/teams-calendar.service';
import { QuestConfigService } from './utils/services/quest-config.service';
import { CssService } from './utils/services/css.service';
import { NotificationService } from './utils/services/notification.service';
import { CompanyService } from './company/services/company.service';
import { SearchAutoCompleteService } from './utils/services/global-search/search-auto-complete.service';
import { SearchService } from './utils/services/search.service';
import { ContactOtherCompanyWindowDisplayService } from './utils/services/contact-otherCompany-window-display.service';
import { TagModule } from 'primeng/tag';
import { ModuleLoadService } from './utils/services/module-load.service';
import { UtilsModule } from './utils/utils.module';
import { DynamicFileImportModule } from './utils/modules/dynamic-file-import/dynamic-file-import.module';
import { ParameterStorageService } from './utils/services/parameter-storage.service';
import { FeatureToggleService } from './utils/services/feature-toggle.service';
import { TeamService } from './team/services/team.service';
import { WorkflowService } from './workflow/services/workflow.service';
import { AddNewDealService } from './deal/services/add-new-deal.service';
import { DealCompanyOverviewService } from './pipeline/services/deal-company-overview.service';
import { CONFIG } from 'src/environments/config';
import { CustomFormModule } from 'form-builder-lib';
import { GrantManagementModule } from './grant-management/grant-management.module';
import { GrantOrderDocumentDirectiveModule } from './utils/directives/grant-order-document.directive';
import { TableColumnInitializerService } from './table/services/table-column-initializer.service';
import { QuestCalendarModule } from './calendar/quest-calendar.module';
import { ExpiredSessionInterceptor } from './utils/interceptors/expired-session.interceptor';
import { InputNumberModule } from 'primeng/inputnumber';
import { PipelineModule } from './pipeline/pipeline.module';
import { AccessRightsModule } from './access-rights/access-rights.module';
import { AccessRightsService } from './access-rights/services/access-rights.service';
import { ListboxModule } from 'primeng/listbox';
import { EditCompanyDetailsComponent } from './company/components/edit-company-details/edit-company-details.component';
import { CONFIG as CONFIG_OVERVIEW } from 'src/environments/overviewFieldsConfig';
import { SharedAuditService } from './utils/services/shared-audit.service';
import { AboutTheCompanyService } from './pipeline/services/about-the-company.service';
import { AboutDealAndCompanyFieldsService } from './pipeline/services/about-deal-and-company-fields.service';
import { FormBuilderService } from './custom-form/services/form-builder.service';
import { GlobalMessageService } from './utils/services/global-message.service';
import { CrmMailingModule } from './crm-mailing/crm-mailing.module';
import { CrmContactModule } from './crm-contact/crm-contact.module';
import { TasksModule } from './tasks/tasks.module';
import { DocumentsService } from './documents/services/documents.service';
import { TasksService } from './tasks/services/tasks.service';
import { FundProfileService } from './fund/services/fund-profile.service';
import { ConversationService } from './real-time-chat/services/conversation.service';
import { CONFIG_WEBSOCKET } from './utils/config/websocket.config';
import { RuleService } from './custom-rule/services/rule.service';
import { RippleModule } from 'primeng/ripple';
import { ButtonModule } from 'primeng/button';
import { VersionService } from './core/home/services/VersionService';
import { StepsModule } from 'primeng/steps';
import { CHAT_VIEW_CONFIG } from './utils/config/chat-view.config';
import { TableColumnEditorBackendService } from './table/services/table-column-editor-backend.service';
import { ProfileService as DashboardFundProfileService } from './fund/services/profile.service';
import { DashboardService } from './investors/services/dashboard.service';
import { FundService } from './fund/services/fund.service';
import { ALLOCATION_PIE_CHART_TOKEN } from './fund/models/injection-token';
import { AllocationPieChartComponent } from 'reporting-lib';
import { PermissionService } from './utils/services/permission.service';
import { ApiConfigurationStepsService } from './api-configuration-steps/services/api-configuration-steps.service';
import { ExternalCalendanrsService } from './external-calendars/services/external-calendanrs.service';
import { ScreenLockLibModule } from 'screen-lock-lib';
import { ScreenLockService } from './utils/services/screen-lock.service';
import { ActivatedRoute } from '@angular/router';
import { IaChatModule} from "./ia-chat/ia-chat.module";
import { MarkdownModule, MarkedOptions, MarkedRenderer } from 'ngx-markdown';


export function HttpLoaderFactory(httpClient: HttpClient) {
  return new TranslateHttpLoader(httpClient, '../../v2/erp-v2/assets/i18n/', '.json');
}

@NgModule({
  bootstrap: [AppComponent],
  declarations: [
    AppComponent,
    WorkflowDealComponent,
    ImportFileComponent,
    CsvInjectionDirective,
    DeletionDetailsComponent,
    EditCompanyDetailsComponent,
  ],
  imports: [
    RealTimeChatModule,
    TextEditorModule,
    ScrollPanelModule,
    ToastModule,
    CommonModule,
    BrowserModule,
    FormsModule,
    ReactiveFormsModule,
    BrowserAnimationsModule,
    MenuModule,
    TagModule,
    ToolbarModule,
    MenubarModule,
    InputSwitchModule,
    WindowModule,
    FieldsetModule,
    CheckboxModule,
    TabViewModule,
    SharedModule,
    CalendarModule,
    RadioButtonModule,
    AutoCompleteModule,
    InputTextModule,
    ChipsModule,
    TreeModule,
    OverlayPanelModule,
    DialogModule,
    ConfirmDialogModule,
    TableModule,
    CardModule,
    SelectButtonModule,
    CarouselModule,
    calendarModule,
    QuestTableModule,
    FlatpickrModule.forRoot(),
    CalendarModule.forRoot({
      provide: DateAdapter,
      useFactory: adapterFactory,
    }),
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    HttpClientModule,
    DropdownModule,
    LoadingBarHttpClientModule,
    ProgressSpinnerModule,
    NumberFormatPipeModule,
    CustomFieldValuePipeModule,
    FileUploadModule,
    PaginatorModule,
    PanelModule,
    BlockUIModule,
    calendarModule,
    TreeTableModule,
    SplitButtonModule,
    CustomAutoCompleteModule,
    NumberFormatDirectiveModule,
    SearchDirectiveModule,
    TooltipModule,
    AppRoutingModule,
    CountriesTreeDirectiveModule,
    SectorsTreeDirectiveModule,
    TextLimitPipeModule,
    CoreModule,
    OrderListModule,
    InputValidationDirectiveModule,
    ProgressBarModule,
    CapitalCallsDistributionsModule,
    TextEditorModule,
    SplitPipeModule,
    FirstLetterUppercasePipeModule,
    ArrayToStringPipeModule,
    GalleriaModule,
    InputNumberModule,
    MailModule,
    PhoneModule,
    FeatureToggleDirectiveModule,
    GlobalDeleteDirectiveModule,
    ContactTypeTreeDirectiveModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    TranslateModule.forRoot({
      loader: {
        provide: TranslateLoader,
        useFactory: HttpLoaderFactory,
        deps: [HttpClient],
      },
    }),
    MultipleValuesGridColumnDirectiveModule,
    IgxExcelModule,
    IgxSpreadsheetModule,
    ImportFileDirectiveModule,
    StripHtmlPipeModule,
    ReleaseNotesModule,
    EmailEditorModule,
    PipelineModule,
    GlobalSearchModule,
    AccessRightsModule,
    ListboxModule,
    UtilsModule,
    QuestCalendarModule,
    DynamicFileImportModule,
    CustomFormModule,
    GrantManagementModule,
    GrantOrderDocumentDirectiveModule,
    CrmMailingModule,
    CrmContactModule,
    TasksModule,
    TranslatePipeModule,
    UploadFileModule,
    SelectButtonModule,
    ButtonModule,
    RippleModule,
    QuestCalendarModule,
    StepsModule,
    ScreenLockLibModule,
    IaChatModule,
    MarkdownModule.forRoot({ loader: HttpClient }),
  ],
  providers: [
    [provideHttpClient(withInterceptorsFromDi())],
    ConfirmationService,
    ActivityService,
    ParametersService,
    CalendarService,
    GoogleCalendarService,
    TeamsCalendarService,
    UsersService,
    InvestorporatlmanagmentService,
    RolesService,
    CompanyportalmanagmentService,
    NumberFormatPipe,
    CustomFieldValuePipe,
    ContactService,
    DisplayConfigService,
    ProfileService,
    UploadService,
    AlertsService,
    PipelineService,
    MessageService,
    InvestorsService,
    DatePipe,
    DealService,
    PortfolioService,
    StripHtmlPipe,
    MultipleValuesGridColumnDirectiveModule,
    DialogService,
    NotificationModule,
    PipelineService,
    AboutTheCompanyService,
    DocumentsService,
    VersionService,
    AccessRightsService,
    {
      provide: HTTP_INTERCEPTORS,
      useClass: DateTransformerInterceptor,
      multi: true,
    },
    {
      provide: APP_INITIALIZER,
      useFactory: initializeApp,
      deps: [QuestConfigService, TranslateService, TableColumnInitializerService],
      multi: true,
    },
    {
      provide: APP_INITIALIZER,
      useFactory: initializeConfiguration,
      multi: true,
      deps: [GlobalParametersService, FeatureToggleService],
    },
    {
      provide: APP_INITIALIZER,
      useFactory: initializeCssConfig,
      deps: [CssService, ActivatedRoute],
      multi: true,
    },

    AuthActivate,
    {
      provide: HTTP_INTERCEPTORS,
      useClass: ReportingAmountFormatInterceptor,
      multi: true,
    },
    {
      provide: HTTP_INTERCEPTORS,
      useClass: ExpiredSessionInterceptor,
      multi: true,
    },
    GrantOrderDocumentDirectiveModule,
    {
      provide: 'ModuleLoadServiceInterface',
      useClass: ModuleLoadService,
    },
    {
      provide: 'TranslateService',
      useClass: TranslateService,
    },
    {
      provide: 'TranslatePipe',
      useClass: TranslatePipe,
    },
    {
      provide: 'ContactOtherCompanyWindowDisplayService',
      useClass: ContactOtherCompanyWindowDisplayService,
    },
    {
      provide: 'SearchService',
      useClass: SearchService,
    },
    {
      provide: 'UploadService',
      useClass: UploadService,
    },
    {
      provide: 'ApiConfigurationStepsService',
      useClass: ApiConfigurationStepsService,
    },
    {
      provide: 'ExternalCalendanrsService',
      useClass: ExternalCalendanrsService,
    },
    {
      provide: 'SearchAutoCompleteService',
      useClass: SearchAutoCompleteService,
    },
    { provide: 'CompanyService', useClass: CompanyService },
    { provide: 'InvestorsService', useClass: InvestorsService },
    { provide: 'NotificationService', useExisting: NotificationService },
    { provide: 'MessageService', useExisting: MessageService },
    { provide: 'ParameterStorageService', useExisting: ParameterStorageService },
    { provide: 'DealCompanyOverviewService', useExisting: DealCompanyOverviewService },
    { provide: 'CONFIG', useValue: CONFIG },
    { provide: 'CONFIG_OVERVIEW', useValue: CONFIG_OVERVIEW },

    { provide: 'AddNewDealService', useClass: AddNewDealService },
    { provide: 'DealService', useExisting: DealService },
    { provide: 'WorkflowService', useClass: WorkflowService },
    { provide: 'TeamService', useClass: TeamService },
    { provide: 'FeatureToggleService', useClass: FeatureToggleService },
    { provide: 'SharedAuditService', useExisting: SharedAuditService },
    { provide: 'QuestConfigService', useExisting: QuestConfigService },

    { provide: 'AddNewDealService', useClass: AddNewDealService },
    { provide: 'DealService', useClass: DealService },
    { provide: 'WorkflowService', useClass: WorkflowService },
    { provide: 'TeamService', useClass: TeamService },
    { provide: 'FeatureToggleService', useClass: FeatureToggleService },
    { provide: 'QuestConfigService', useExisting: QuestConfigService },

    { provide: 'PortfolioService', useExisting: PortfolioService },
    { provide: 'AboutTheCompanyService', useClass: AboutTheCompanyService },
    { provide: 'PipelineService', useClass: PipelineService },
    { provide: 'AboutDeaAndCompanyFieldsService', useClass: AboutDealAndCompanyFieldsService },
    { provide: 'FormBuilderService', useClass: FormBuilderService },
    { provide: 'GlobalMessageService', useExisting: GlobalMessageService },
    { provide: 'ParametersService', useClass: ParametersService },
    { provide: 'DocumentsService', useClass: DocumentsService },
    { provide: 'TasksService', useClass: TasksService },
    { provide: 'FundProfileService', useClass: FundProfileService },
    { provide: 'UsersService', useClass: UsersService },
    { provide: 'ConversationService', useExisting: ConversationService },
    { provide: 'CONFIG_WEBSOCKET', useValue: CONFIG_WEBSOCKET },
    { provide: 'CHAT_VIEW_CONFIG', useValue: CHAT_VIEW_CONFIG },
    { provide: 'RuleService', useClass: RuleService },
    { provide: 'TableColumnEditorBackendService', useClass: TableColumnEditorBackendService },
    { provide: 'ProfileService', useClass: DashboardFundProfileService },
    { provide: 'DashboardService', useClass: DashboardService },
    { provide: 'FundService', useClass: FundService },
    { provide: 'QuestConfigService', useExisting: QuestConfigService },
    { provide: ALLOCATION_PIE_CHART_TOKEN, useValue: AllocationPieChartComponent },
    { provide: 'PermissionService', useExisting: PermissionService },
    { provide: 'ScreenLockService', useExisting: ScreenLockService },
    Title,
  ],
})
export class AppModule {}
