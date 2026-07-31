import { CUSTOM_ELEMENTS_SCHEMA, NgModule } from '@angular/core';
import {
  ContactOtherCompanyWindowDisplayDirectiveModule,
  CountriesTreeDirectiveModule,
  FeatureToggleDirectiveModule,
  GlobalSearchModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatPipeModule,
  QuestTableModule,
  SearchDirectiveModule,
  TextLimitPipeModule,
} from 'utils-lib';
import { ToastModule } from 'primeng/toast';
import { SharedModule } from 'primeng/api';
import { FileUploadModule } from 'ng2-file-upload';
import { FormsModule } from '@angular/forms';
import { CheckboxModule } from 'primeng/checkbox';
import { TableModule } from 'primeng/table';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { SnapshotsComponent } from './components/snapshots/snapshots.component';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { DialogModule } from 'primeng/dialog';
import { CommonModule } from '@angular/common';
import { SearchResultComponent } from './components/search-result/search-result.component';
import { RevisionsListComponent } from './components/revisions-list/revisions-list.component';
import { IgxExcelModule } from 'igniteui-angular-excel';
import { IgxSpreadsheetModule } from 'igniteui-angular-spreadsheet';
import { PowerBiDashboardComponent } from './components/power-bi-dashboard/power-bi-dashboard.component';
import { TooltipModule } from 'primeng/tooltip';
import { OtherAddressesComponent } from './components/other-addresses/other-addresses.component';
import { SelectButtonModule } from 'primeng/selectbutton';
import { ToolbarModule } from 'primeng/toolbar';
import { MultipleAddressComponent } from './components/multiple-address/multiple-address.component';
import { TranslateModule } from '@ngx-translate/core';
import { ButtonModule } from 'primeng/button';
import { TreeModule } from 'primeng/tree';
import { MetricsTreeComponent } from './components/metrics-tree/metrics-tree.component';
import { ImportFileWindowComponent } from './components/import-file-window/import-file-window.component';
import { FormInputComponent } from './components/form-input/form-input.component';
import { DeletedUserManagementComponent } from './components/deleted-user-management/deleted-user-management.component';
import { TabViewModule } from 'primeng/tabview';
import { DeletedInvestorsComponent } from './components/deleted-investors/deleted-investors.component';
import { DeletedFundRaisingComponent } from './components/deleted-fund-raising/deleted-fund-raising.component';
import { DeletedEntityComponent } from './components/deleted-entity/deleted-entity.component';
import { MenubarModule } from 'primeng/menubar';
import { DeletedDocumentsComponent } from './components/deleted-documents/deleted-documents.component';
import { DeletedCompaniesComponent } from './components/deleted-companies/deleted-companies.component';
import { CrmDeletedEntitiesComponent } from './components/crm-deleted-entities/crm-deleted-entities.component';
import { AddSummarizedContactComponent } from './components/add-summarized-contact/add-summarized-contact.component';
import { AddCompanyComponent } from './components/add-company/add-company.component';
import { PhoneModule } from './components/phone/phone.component';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { InputTextModule } from 'primeng/inputtext';
import { ChipsModule } from 'primeng/chips';
import { RadioButtonModule } from 'primeng/radiobutton';
// import { LightboxModule } from 'primeng/lightbox';
import { GalleriaModule } from 'primeng/galleria';
import { ProgressBarModule } from 'primeng/progressbar';
import { GlobalDeleteDirectiveModule } from './directives/global-delete.directive';
import { SplitPipeModule } from './pipes/split.pipe';
import { AccordionModule } from 'primeng/accordion';
import { MultiSelectModule } from 'primeng/multiselect';
import { defineElement } from '@lordicon/element';
import lottie from 'lottie-web';
import { DeletedCommitteesComponent } from './components/deleted-committees/deleted-committees/deleted-committees.component';
import { GoogleContactImportComponent } from './components/import-contact-from-google-and-outlook/google-contact-import/google-contact-import.component';
import { PaginatorModule } from 'primeng/paginator';
import { OutlookContactImportComponent } from './components/import-contact-from-google-and-outlook/outlook-contact-import/outlook-contact-import.component';
import { GoogleConfiguraitonSetupComponent } from './components/import-contact-from-google-and-outlook/google-configuraiton-setup/google-configuraiton-setup.component';
import { StepsModule } from 'primeng/steps';
import { OutlookConfigurationSetupComponent } from './components/import-contact-from-google-and-outlook/outlook-configuration-setup/outlook-configuration-setup.component';
import { WaitingStateComponent } from './components/downloading-file/waiting-state.component';
import { SidebarModule } from 'primeng/sidebar';
import { MultiTextComponent } from './components/multi-text/multi-text.component';
import { FilterableColumnComponent } from './components/filterable-column/filterable-column.component';
import { TranslateUtilService } from './services/translate/translate-util.service';
import { TableMenuComponent } from './components/filter-state-handler/table-menu.component';
import { SpeedDialModule } from 'primeng/speeddial';
import { SavedSearchModule } from './modules/saved-search/saved-search.module';
import { FieldsetModule } from 'primeng/fieldset';
import { ApiConfigurationStepsModule } from '../api-configuration-steps/api-configuration-steps.module';
import { PowerBiConfigComponent } from './components/power-bi-dashboard/power-bi-config/power-bi-config.component';
import { SavedSearchInfoComponent } from './components/saved-search-state/saved-search-info.component';

@NgModule({
  imports: [
    FeatureToggleDirectiveModule,
    CountriesTreeDirectiveModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    PhoneModule,
    GlobalSearchModule,
    MenubarModule,
    TabViewModule,
    TreeModule,
    ButtonModule,
    TranslateModule,
    ToolbarModule,
    SelectButtonModule,
    TooltipModule,
    IgxExcelModule,
    IgxSpreadsheetModule,
    CommonModule,
    SearchDirectiveModule,
    OverlayPanelModule,
    DialogModule,
    AutoCompleteModule,
    SharedModule,
    ToastModule,
    FileUploadModule,
    FormsModule,
    CheckboxModule,
    TableModule,
    OverlayPanelModule,
    NumberFormatPipeModule,
    QuestTableModule,
    FroalaViewModule,
    InputValidationDirectiveModule,
    InputTextModule,
    ChipsModule,
    RadioButtonModule,
    GalleriaModule,
    ProgressBarModule,
    GlobalDeleteDirectiveModule,
    SplitPipeModule,
    CountriesTreeDirectiveModule,
    NumberFormatPipeModule,
    MultipleValuesGridColumnDirectiveModule,
    TextLimitPipeModule,
    MultipleValuesGridColumnDirectiveModule,
    AccordionModule,
    MultiSelectModule,
    QuestTableModule,
    MultipleValuesGridColumnDirectiveModule,
    AccordionModule,
    PaginatorModule,
    StepsModule,
    ApiConfigurationStepsModule,
    SidebarModule,
    SpeedDialModule,
    SavedSearchModule,
    FieldsetModule,
  ],
  declarations: [
    AddCompanyComponent,
    TableMenuComponent,
    AddSummarizedContactComponent,
    CrmDeletedEntitiesComponent,
    DeletedCompaniesComponent,
    DeletedDocumentsComponent,
    DeletedEntityComponent,
    DeletedFundRaisingComponent,
    DeletedInvestorsComponent,
    DeletedUserManagementComponent,
    FormInputComponent,
    ImportFileWindowComponent,
    MetricsTreeComponent,
    MultipleAddressComponent,
    OtherAddressesComponent,
    PowerBiDashboardComponent,
    RevisionsListComponent,
    SearchResultComponent,
    SnapshotsComponent,
    DeletedCommitteesComponent,
    GoogleContactImportComponent,
    OutlookContactImportComponent,
    GoogleConfiguraitonSetupComponent,
    OutlookConfigurationSetupComponent,
    DeletedCommitteesComponent,
    WaitingStateComponent,
    FilterableColumnComponent,
    MultiTextComponent,
    PowerBiConfigComponent,
    SavedSearchInfoComponent,
  ],
  exports: [
    AddCompanyComponent,
    AddSummarizedContactComponent,
    CrmDeletedEntitiesComponent,
    DeletedCompaniesComponent,
    DeletedDocumentsComponent,
    DeletedEntityComponent,
    DeletedFundRaisingComponent,
    DeletedInvestorsComponent,
    DeletedUserManagementComponent,
    FormInputComponent,
    ImportFileWindowComponent,
    MetricsTreeComponent,
    MultipleAddressComponent,
    OtherAddressesComponent,
    PowerBiDashboardComponent,
    RevisionsListComponent,
    SearchResultComponent,
    SnapshotsComponent,
    WaitingStateComponent,
    FilterableColumnComponent,
    MultiTextComponent,
    TableMenuComponent,
    SavedSearchInfoComponent,
  ],
  providers: [TranslateUtilService],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class UtilsModule {
  constructor() {
    defineElement(lottie.loadAnimation);
  }
}
