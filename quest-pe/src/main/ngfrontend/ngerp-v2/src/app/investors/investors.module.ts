import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { InvestorsComponent } from './components/investors/investors.component';
import { InvestorDetailsComponent } from './components/investor-details/investor-details.component';
import { InvestorFundsComponent } from './components/investor-details/funds/investor-funds.component';
import { InvestorContactsComponent } from './components/investor-details/contacts/investor-contacts.component';
import { ProfileMainComponent } from './components/investor-details/profile/main/main.component';
import { ProfileKycComponent } from './components/investor-details/profile/kyc/kyc.component';
import { BankAccountsComponent } from './components/investor-details/funds/bank-accounts/bank-accounts.component';
import { FundsSummaryComponent } from './components/investor-details/funds/summary/funds-summary.component';
import { FundsVehiclesComponent } from './components/investor-details/funds/vehicules/funds-vehicles.component';
import { KycDocumentsComponent } from './components/investor-details/profile/kyc-documents/kyc-documents.component';
import { InvestorsService } from './services/investors.service';
import { TableModule as PrimeTableModule } from 'primeng/table';
import { CommonModule } from '@angular/common';
import { TabViewModule } from 'primeng/tabview';
import { PanelModule } from 'primeng/panel';
import { ToolbarModule } from 'primeng/toolbar';
import { MultiSelectModule } from 'primeng/multiselect';

import { FieldsetModule } from 'primeng/fieldset';
import { RadioButtonModule } from 'primeng/radiobutton';
import { ToastModule } from 'primeng/toast';
import { InputTextModule } from 'primeng/inputtext';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { ChipsModule } from 'primeng/chips';
import { TooltipModule } from 'primeng/tooltip';
import { SelectButtonModule } from 'primeng/selectbutton';
import { FileUploadModule } from 'ng2-file-upload';
import {
  ContactOtherCompanyWindowDisplayDirectiveModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  TextLimitPipeModule,
  UploadFileModule,
  TableIconsModule,
  QuestTableModule,
} from 'utils-lib';
import { AccordionModule } from 'primeng/accordion';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { AddInvestorComponent } from './components/add-investor/add-investor.component';
import { AddRelationComponent } from './components/add-relation/add-relation.component';
import { AddBankAccountComponent } from './components/investor-details/funds/add-bank-account/add-bank-account.component';
import { AddVehicleComponent } from './components/investor-details/funds/add-vehicule/add-vehicle.component';
import { FroalaModule } from '../utils/components/froala/froala.component';
import { CountryTreeModule } from '../utils/components/country-tree/country-tree.component';
import { ProgressBarModule } from 'primeng/progressbar';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { ContactService } from '../crm-contact/services/contact.service';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CalendarModule } from 'primeng/calendar';
import { DialogModule } from 'primeng/dialog';
import { DropdownModule } from 'primeng/dropdown';
import { CheckboxModule } from 'primeng/checkbox';
import { MegaMenuModule } from 'primeng/megamenu';
import { MenubarModule } from 'primeng/menubar';
import { TranslateModule } from '@ngx-translate/core';
import { CustomFormModule } from 'form-builder-lib';
import { InvestorVehiclesComponent } from './components/investor-vehicles/investor-vehicles.component';
import { CrmContactModule } from '../crm-contact/crm-contact.module';
import { HTTP_INTERCEPTORS } from '@angular/common/http';
import { DateTransformerInterceptor } from '../utils/interceptors/date-transformer.interceptor';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { SpeedDialModule } from 'primeng/speeddial';
import { SidebarModule } from 'primeng/sidebar';
import { RippleModule } from 'primeng/ripple';
import { UtilsModule } from '../utils/utils.module';
import { AddKycOwnerComponent } from './components/investor-details/profile/add-kyc-owner/add-kyc-owner.component';
import { ButtonDirective } from 'primeng/button';

@NgModule({
  declarations: [
    InvestorsComponent,
    AddInvestorComponent,
    AddRelationComponent,
    InvestorDetailsComponent,
    InvestorFundsComponent,
    InvestorContactsComponent,
    ProfileMainComponent,
    ProfileKycComponent,
    BankAccountsComponent,
    FundsSummaryComponent,
    FundsVehiclesComponent,
    KycDocumentsComponent,
    AddBankAccountComponent,
    AddVehicleComponent,
    InvestorVehiclesComponent,
    AddKycOwnerComponent,
  ],
  imports: [
    QuestTableModule,
    TableIconsModule,
    CountryTreeModule,
    FroalaModule,
    NumberFormatDirectiveModule,
    UploadFileModule,
    SearchDirectiveModule,
    ConfirmDialogModule,
    PrimeTableModule,
    CommonModule,
    TabViewModule,
    PanelModule,
    FieldsetModule,
    ToolbarModule,
    MultiSelectModule,
    ReactiveFormsModule,
    FormsModule,
    AutoCompleteModule,
    CalendarModule,
    RadioButtonModule,
    ToastModule,
    InputTextModule,
    DialogModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    OverlayPanelModule,
    ChipsModule,
    TooltipModule,
    SelectButtonModule,
    DropdownModule,
    CheckboxModule,
    FileUploadModule,
    TextLimitPipeModule,
    NumberFormatPipeModule,
    MegaMenuModule,
    MenubarModule,
    AccordionModule,
    FroalaDirectiveModule,
    InputValidationDirectiveModule,
    ReactiveFormsModule,
    ProgressBarModule,
    ImportFileDirectiveModule,
    GlobalDeleteDirectiveModule,
    TranslateModule,
    CustomFormModule,
    MultipleValuesGridColumnDirectiveModule,
    FeatureToggleDirectiveModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    SavedSearchModule,
    CrmContactModule,
    GlobalSearchModule,
    SpeedDialModule,
    SidebarModule,
    RippleModule,
    UtilsModule,
    ButtonDirective,
    TooltipModule,
  ],
  providers: [
    InvestorsService,
    ContactService,
    {
      provide: HTTP_INTERCEPTORS,
      useClass: DateTransformerInterceptor,
      multi: true,
    },
  ],
  // entryComponents: [
  //   InvestorDetailsComponent,
  //   InvestorFundsComponent,
  //   InvestorContactsComponent,
  //   ProfileMainComponent,
  //   ProfileKycComponent,
  //   BankAccountsComponent,
  //   FundsSummaryComponent,
  //   FundsVehiclesComponent,
  //   KycDocumentsComponent,
  //   AddInvestorComponent,
  //   AddRelationComponent,
  //   AddBankAccountComponent,
  //   AddVehicleComponent,
  //   InvestorsComponent,
  // ],
})
export class InvestorsModule {}
