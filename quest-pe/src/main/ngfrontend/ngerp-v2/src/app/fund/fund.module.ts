import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActiveFundComponent } from './components/active-fund/active-fund.component';
import { TableModule } from 'primeng/table';
import {
  ContactOtherCompanyWindowDisplayDirectiveModule,
  CountriesTreeDirectiveModule,
  CustomFieldValuePipeModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  ImageCropResizeModule,
  InputValidationDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  TableFilterDirectiveModule,
  TextLimitPipeModule,
  TranslatePipeModule,
  RateFormatPipeModule,
  MultipleFormatPipeModule,
  QuestTableModule,
  CustomSpinnerModule,
} from 'utils-lib';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { CardModule } from 'primeng/card';
import { ChipsModule } from 'primeng/chips';
import { SelectButtonModule } from 'primeng/selectbutton';
import { TooltipModule } from 'primeng/tooltip';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { ProgressBarModule } from 'primeng/progressbar';
import { FileUploadModule } from 'ng2-file-upload';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService, SharedModule } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { CheckboxModule } from 'primeng/checkbox';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { PanelModule } from 'primeng/panel';

import { AccordionModule } from 'primeng/accordion';
import { ToolbarModule } from 'primeng/toolbar';
import { FieldsetModule } from 'primeng/fieldset';
import { FlatpickrModule } from 'angularx-flatpickr';
import { FundProfileComponent } from './components/fund-profile/fund-profile.component';
import { ActiveFundsService } from './services/active-funds.service';
import { ContactService } from '../crm-contact/services/contact.service';
import { InvestorContactDislayWindowComponent } from './components/fund-profile/investor-contact-dislay-window/investor-contact-dislay-window.component';
import { TreeTableModule } from 'primeng/treetable';
import { TranslateModule } from '@ngx-translate/core';
import { FundDetailsComponent } from './components/fund-details/fund-details.component';
import { MenubarModule } from 'primeng/menubar';
import { FinancialStatementSectionListComponent } from './components/financial-statement-section-list/financial-statement-section-list.component';
import { FinancialPostionStatementComponent } from './components/financial-postion-statement/financial-postion-statement.component';
import { ComprehensiveIncomeStatementComponent } from './components/comprehensive-income-statement/comprehensive-income-statement.component';
import { ChangesInNetAssetsStatementComponent } from './components/changes-in-net-assets-statement/changes-in-net-assets-statement.component';
import { CashflowsStatementComponent } from './components/cashflows-statement/cashflows-statement.component';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { ManagementFeesComponent } from './components/management-fees/management-fees.component';
import { ManagementFeesConfigurationPerYearComponent } from './components/management-fees-configuration-per-year/management-fees-configuration-per-year.component';
import { PickListModule } from 'primeng/picklist';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { TabViewModule } from 'primeng/tabview';
import { CustomFormModule } from 'form-builder-lib';
import { SpeedDialModule } from 'primeng/speeddial';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { RippleModule } from 'primeng/ripple';
import { UtilsModule } from '../utils/utils.module';
import { FundDashboardContainerComponent } from './components/fund-dashboard-container/fund-dashboard-container.component';
import { ProfileFundComponent } from './components/profile-fund/profile-fund.component';
import { FundMainTermsComponent } from './components/fund-main-terms/fund-main-terms.component';
import { FundDatesComponent } from './components/fund-dates/fund-dates.component';
import { FundFeesComponent } from './components/fund-fees/fund-fees.component';
import { OverlapOtherFundsComponent } from './components/overlap-other-funds/overlap-other-funds.component';
import { FundOverviewComponent } from './components/fund-overview/fund-overview.component';
import { CarouselModule } from 'primeng/carousel';
import { DeliverablesModule } from '../deliverables/deliverables.module';
import { RadioButtonModule } from 'primeng/radiobutton';
import { TreeSelectModule } from 'primeng/treeselect';
import { FundShareholderModule } from '../fund-shareholder/fund-shareholder.module';
import { HighchartsChartModule } from 'highcharts-angular';
import { ChartModule } from 'primeng/chart';
import { FundFiscalDataComponent } from './components/fund-fiscal-data/fund-fiscal-data.component';
import { FundLiberationComponent } from '../fund-liberation/components/fund-liberation/fund-liberation.component';

@NgModule({
  imports: [
    QuestTableModule,
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    TableModule,
    NumberFormatPipeModule,
    RateFormatPipeModule,
    MultipleFormatPipeModule,
    calendarModule,
    CardModule,
    ChipsModule,
    SelectButtonModule,
    TooltipModule,
    ProgressBarModule,
    ProgressSpinnerModule,
    FileUploadModule,
    TextLimitPipeModule,
    FlatpickrModule,
    ButtonModule,
    DialogModule,
    AutoCompleteModule,
    DropdownModule,
    InputTextModule,
    ConfirmDialogModule,
    ToastModule,
    CheckboxModule,
    FroalaEditorModule,
    FroalaViewModule,
    TabViewModule,
    SharedModule,
    PanelModule,
    AccordionModule,
    ToolbarModule,
    FieldsetModule,
    NumberFormatDirectiveModule,
    FroalaDirectiveModule,
    SearchDirectiveModule,
    CountriesTreeDirectiveModule,
    InputValidationDirectiveModule,
    TableFilterDirectiveModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    TreeTableModule,
    FeatureToggleDirectiveModule,
    TranslateModule,
    MenubarModule,
    ImportFileDirectiveModule,
    PickListModule,
    GlobalDeleteDirectiveModule,
    CustomFormModule,
    GlobalSearchModule,
    SpeedDialModule,
    OverlayPanelModule,
    UtilsModule,
    RippleModule,
    TranslatePipeModule,
    CarouselModule,
    CustomFieldValuePipeModule,
    DeliverablesModule,
    RadioButtonModule,
    TreeSelectModule,
    FundShareholderModule,
    HighchartsChartModule,
    ChartModule,
    CommonModule,
    HighchartsChartModule,
    TabViewModule,
    CommonModule,
    ImageCropResizeModule,
    CustomSpinnerModule,
  ],
  declarations: [
    ActiveFundComponent,
    FundProfileComponent,
    InvestorContactDislayWindowComponent,
    FundDetailsComponent,
    FinancialStatementSectionListComponent,
    FinancialPostionStatementComponent,
    ComprehensiveIncomeStatementComponent,
    ChangesInNetAssetsStatementComponent,
    CashflowsStatementComponent,
    ManagementFeesComponent,
    ManagementFeesConfigurationPerYearComponent,
    FundDashboardContainerComponent,
    ProfileFundComponent,
    FundMainTermsComponent,
    FundDatesComponent,
    FundFeesComponent,
    OverlapOtherFundsComponent,
    FundOverviewComponent,
    FundFiscalDataComponent,

  ],
  providers: [ConfirmationService, ActiveFundsService, ContactService],
  exports: [SearchDirectiveModule, TranslateModule],
  // entryComponents: [
  //   FundProfileComponent,
  //   ActiveFundComponent,
  //   InvestorContactDislayWindowComponent,
  //   FundDetailsComponent,
  //   FinancialStatementSectionListComponent,
  //   FinancialPostionStatementComponent,
  //   ComprehensiveIncomeStatementComponent,
  //   ChangesInNetAssetsStatementComponent,
  //   CashflowsStatementComponent,
  //   ManagementFeesComponent,
  //   ManagementFeesConfigurationPerYearComponent,
  // ],
})
export class FundModule {}
