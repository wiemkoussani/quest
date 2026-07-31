import { ModuleWithProviders, NgModule } from '@angular/core';
import { AddCompanySummaryComponent } from './company/components/add-company-summary/add-company-summary.component';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { TranslatePipeModule } from './pipes/translate.pipe';
import {
  ContactOtherCompanyWindowDisplayDirectiveModule,
  CountriesTreeDirectiveModule,
  CustomSpinnerModule,
  CustomStepsModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  ImageCropResizeModule,
  InputValidationDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  SectorsTreeDirectiveModule,
  TableFilterDirectiveModule,
  UploadFileModule,
} from 'utils-lib';
import { CommonModule, NgIf } from '@angular/common';
import { AddNewDealComponent } from './deal/components/add-new-deal/add-new-deal.component';
import { FieldsetModule } from 'primeng/fieldset';
import { TooltipModule } from 'primeng/tooltip';
import { RadioButtonModule } from 'primeng/radiobutton';
import { InputTextModule } from 'primeng/inputtext';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ButtonModule } from 'primeng/button';
import { CalendarModule } from 'primeng/calendar';
import { CheckboxModule } from 'primeng/checkbox';
import { InputSwitchModule } from 'primeng/inputswitch';
import { AccordionModule } from 'primeng/accordion';
import { CustomFormModule } from 'form-builder-lib';
import { TableModule } from 'primeng/table';
import { ToastModule } from 'primeng/toast';
import { MessageService } from 'primeng/api';
import { PaginatorModule } from 'primeng/paginator';
import { DealSourcesTableComponent } from './deal/components/deal-sources-table/deal-sources-table.component';
import { DealSourcesComponent } from './deal/components/deal-sources/deal-sources.component';
import { DisbursementSheetComponent } from './deal/components/disbursement-sheet/disbursement-sheet.component';
import { AboutCompanyComponent } from './company/components/about-company/about-company.component';
import { AboutDealAndCompanyFieldsComponent } from './pipeline/components/profile/about-deal-and-company-fields/about-deal-and-company-fields.component';
import { AboutDealComponent } from './deal/components/about-deal/about-deal.component';
import { PredominantSectorSelectionComponent } from './pipeline/components/profile/predominant-sector-selection/predominant-sector-selection.component';
import { SelectButtonModule } from 'primeng/selectbutton';

@NgModule({
  providers: [MessageService],
  imports: [
    FormsModule,
    TranslatePipeModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    CommonModule,
    InputTextModule,
    GlobalSearchModule,
    InputValidationDirectiveModule,
    NumberFormatDirectiveModule,
    FeatureToggleDirectiveModule,
    FroalaDirectiveModule,
    FieldsetModule,
    TooltipModule,
    RadioButtonModule,
    ButtonModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    PaginatorModule,
    AccordionModule,
    TableModule,
    CalendarModule,
    SectorsTreeDirectiveModule,
    CheckboxModule,
    InputSwitchModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    CountriesTreeDirectiveModule,
    UploadFileModule,
    ImageCropResizeModule,
    CustomFormModule,
    NumberFormatPipeModule,
    CustomStepsModule,
    TableFilterDirectiveModule,
    ToastModule,
    SelectButtonModule,
    ReactiveFormsModule,
    CustomSpinnerModule,
    NgIf,
  ],
  declarations: [
    AddCompanySummaryComponent,
    AddNewDealComponent,
    AboutDealAndCompanyFieldsComponent,
    AboutCompanyComponent,
    AboutDealComponent,
    DisbursementSheetComponent,
    DealSourcesTableComponent,
    DealSourcesComponent,
    PredominantSectorSelectionComponent,
  ],
  exports: [
    AddCompanySummaryComponent,
    AddNewDealComponent,
    AboutDealAndCompanyFieldsComponent,
    AboutCompanyComponent,
    AboutDealComponent,
    DisbursementSheetComponent,
    DealSourcesTableComponent,
    DealSourcesComponent,
    PredominantSectorSelectionComponent,
  ],
})
export class CompanyAndDealModule {
  public static forRoot(
    CONFIG_OVERVIEW,
    DealCompanyOverviewService,
    FeatureToggleService,
    TeamService,
    WorkflowService,
    DealService,
    AddNewDealService,
    CompanyService,
    SearchService,
    TranslateService,
    InvestorsService,
    TranslatePipe,
    NotificationService,
    ParameterStorageService,
    MessageService,
    CONFIG,
    AboutDealAndCompanyFieldsService,
    AboutTheCompanyService,
    PipelineService,
    UploadService,
    ParametersService,
    FundProfileService,
    QuestConfigService,
    GlobalMessageService,
  ): ModuleWithProviders<any> {
    return {
      ngModule: CompanyAndDealModule,
      providers: [
        { provide: 'CONFIG_OVERVIEW', useValue: CONFIG_OVERVIEW },
        { provide: 'AddNewDealService', useClass: AddNewDealService },
        { provide: 'DealService', useClass: DealService },
        { provide: 'WorkflowService', useClass: WorkflowService },
        { provide: 'TeamService', useClass: TeamService },
        { provide: 'FeatureToggleService', useClass: FeatureToggleService },
        { provide: 'DealCompanyOverviewService', useClass: DealCompanyOverviewService },
        { provide: 'CONFIG', useValue: CONFIG },
        { provide: 'CONFIG_OVERVIEW', useValue: CONFIG },

        { provide: 'CompanyService', useClass: CompanyService },
        { provide: 'SearchService', useClass: SearchService },
        { provide: 'TranslateService', useClass: TranslateService },
        { provide: 'InvestorsService', useClass: InvestorsService },
        { provide: 'TranslatePipe', useClass: TranslatePipe },
        { provide: 'NotificationService', useClass: NotificationService },
        { provide: 'ParameterStorageService', useClass: ParameterStorageService },

        { provide: 'AboutDealAndCompanyFieldsService', useClass: AboutDealAndCompanyFieldsService },
        { provide: 'AboutTheCompanyService', useClass: AboutTheCompanyService },
        { provide: 'PipelineService', useClass: PipelineService },
        { provide: 'UploadService', useClass: UploadService },
        { provide: 'ParametersService', useClass: ParametersService },
        { provide: 'FundProfileService', useClass: FundProfileService },
        { provide: 'QuestConfigService', useClass: QuestConfigService },
        { provide: 'GlobalMessageService', useExisting: GlobalMessageService },
      ],
    };
  }
}
