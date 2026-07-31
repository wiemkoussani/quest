import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SpvComponent } from './components/spv/spv.component';
import { ButtonModule } from 'primeng/button';
import { SpvDetailsComponent } from './components/spv/spv-details/spv-details.component';
import { ProfileComponent } from './components/spv/spv-details/profile/profile.component';
import { TabViewModule } from 'primeng/tabview';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { PanelModule } from 'primeng/panel';
import { SelectButtonModule } from 'primeng/selectbutton';
import { FormsModule } from '@angular/forms';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ExitsStartedComponent } from './components/exits-started/exits-started/exits-started.component';
import { CardModule } from 'primeng/card';
import { ToastModule } from 'primeng/toast';
import { WatchListComponent } from './components/watch-list/watch-list.component';
import { ComparatorComponent } from './components/comparator/comparator.component';
import { HighchartsChartModule } from 'highcharts-angular';
import { MultiSelectModule } from 'primeng/multiselect';
import { DropdownModule } from 'primeng/dropdown';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { InputSwitchModule } from 'primeng/inputswitch';
import { DialogModule } from 'primeng/dialog';
import { FileUploadModule } from 'ng2-file-upload';
import { TooltipModule } from 'primeng/tooltip';
import { FinancialsComponent } from './components/spv/spv-details/financials/financials.component';
import {
  CountriesTreeDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  SectorsTreeDirectiveModule,
  TextLimitPipeModule,
  UploadFileModule,
  TableIconsModule,
  QuestTableModule,
} from 'utils-lib';
import { TableModule } from 'primeng/table';
import { DashboardCompanyComponent } from './components/dashboard-company/dashboard-company.component';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { ToolbarModule } from 'primeng/toolbar';
import { CalendarModule } from 'primeng/calendar';
import { FieldsetModule } from 'primeng/fieldset';
import { TranslateModule } from '@ngx-translate/core';
import { EditFinancialComponent } from './components/spv/spv-details/financials/edit-financial/edit-financial.component';
import { InputTextModule } from 'primeng/inputtext';
import { SpeedDialModule } from 'primeng/speeddial';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { RippleModule } from 'primeng/ripple';

@NgModule({
  imports: [
    QuestTableModule,
    TableIconsModule,
    CommonModule,
    ToolbarModule,
    ButtonModule,
    TableModule,
    TabViewModule,
    FroalaEditorModule,
    FroalaViewModule,
    PanelModule,
    SelectButtonModule,
    FormsModule,
    ConfirmDialogModule,
    CardModule,
    ToastModule,
    HighchartsChartModule,
    MultiSelectModule,
    TranslateModule,
    DropdownModule,
    NumberFormatPipeModule,
    AutoCompleteModule,
    InputSwitchModule,
    FieldsetModule,
    DialogModule,
    FileUploadModule,
    TooltipModule,
    TextLimitPipeModule,
    CalendarModule,
    FroalaDirectiveModule,
    SearchDirectiveModule,
    SectorsTreeDirectiveModule,
    CountriesTreeDirectiveModule,
    UploadFileModule,
    NumberFormatDirectiveModule,
    MultipleValuesGridColumnDirectiveModule,
    InputValidationDirectiveModule,
    TableModule,
    GlobalDeleteDirectiveModule,
    TranslateModule,
    InputTextModule,
    GlobalSearchModule,
    SpeedDialModule,
    OverlayPanelModule,
    RippleModule,
  ],
  declarations: [
    SpvComponent,
    SpvDetailsComponent,
    ProfileComponent,
    ExitsStartedComponent,
    WatchListComponent,
    ComparatorComponent,
    FinancialsComponent,
    DashboardCompanyComponent,
    EditFinancialComponent,
  ],
})
export class PortfolioModule {}
