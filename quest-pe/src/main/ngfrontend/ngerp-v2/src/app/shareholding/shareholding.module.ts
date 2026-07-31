import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ShareholdersListComponent } from './components/shareholders-list/shareholders-list.component';
import { ShareholderService } from './services/shareholder.service';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { ToastModule } from 'primeng/toast';
import { TableModule } from 'primeng/table';
import {
  ContactOtherCompanyWindowDisplayDirectiveModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  InputValidationDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  TableFilterDirectiveModule,
  TextLimitPipeModule,
  UploadFileModule,
} from 'utils-lib';
import { LimitToPipeModule } from 'window-lib';
import { AddShareholderComponent } from './components/add-shareholder/add-shareholder.component';
import { AddShareholdingStatsComponent } from './components/add-shareholding-stats/add-shareholding-stats.component';
import { TranslateModule } from '@ngx-translate/core';
import { NewShareholdersComponent } from './components/new-shareholders/new-shareholders.component';
import { ShareholdersTreeTableComponent } from './components/shareholders-tree-table/shareholders-tree-table.component';
import { AddShareholders2Component } from './components/new-shareholders/add-shareholders-v2/add-shareholders2.component';
import { AddOperationsComponent } from './components/new-shareholders/add-operations/add-operations.component';
import { ContactService } from '../crm-contact/services/contact.service';
import { ImportFileDirectiveModule } from '../utils/directives/import-file.directive';
import { FileUploadModule } from 'primeng/fileupload';
import { PaginatorModule } from 'primeng/paginator';
import { PanelModule } from 'primeng/panel';
import { ToolbarModule } from 'primeng/toolbar';
import { CalendarModule } from 'primeng/calendar';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { InputTextModule } from 'primeng/inputtext';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { TabViewModule } from 'primeng/tabview';
import { DialogModule } from 'primeng/dialog';
import { TreeModule } from 'primeng/tree';
import { SelectButtonModule } from 'primeng/selectbutton';
import { TreeTableModule } from 'primeng/treetable';
import { TooltipModule } from 'primeng/tooltip';
import { FieldsetModule } from 'primeng/fieldset';
import { InputSwitchModule } from 'primeng/inputswitch';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { AccordionModule } from 'primeng/accordion';
import { AddCaptablesInfoNameComponent } from './components/add-captables-info-name/add-captables-info-name.component';
import { HighchartsChartModule } from 'highcharts-angular';
import { CustomFormModule } from 'form-builder-lib';
import { RippleModule } from 'primeng/ripple';
import { RadioButtonModule } from 'primeng/radiobutton';

@NgModule({
  imports: [
    CommonModule,
    ReactiveFormsModule,
    FormsModule,
    FileUploadModule,
    PaginatorModule,
    PanelModule,
    ToastModule,
    ToolbarModule,
    CalendarModule,
    NumberFormatPipeModule,
    NumberFormatDirectiveModule,
    AutoCompleteModule,
    InputTextModule,
    TableModule,
    ConfirmDialogModule,
    TabViewModule,
    DialogModule,
    TreeModule,
    LimitToPipeModule,
    SelectButtonModule,
    TextLimitPipeModule,
    FroalaDirectiveModule,
    SearchDirectiveModule,
    UploadFileModule,
    TreeTableModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
    TableFilterDirectiveModule,
    TranslateModule,
    FeatureToggleDirectiveModule,
    TooltipModule,
    FieldsetModule,
    InputValidationDirectiveModule,
    InputSwitchModule,
    OverlayPanelModule,
    ImportFileDirectiveModule,
    AccordionModule,
    HighchartsChartModule,
    GlobalSearchModule,
    CustomFormModule,
    RippleModule,
    RadioButtonModule,
  ],
  declarations: [
    ShareholdersListComponent,
    AddShareholderComponent,
    AddShareholdingStatsComponent,
    NewShareholdersComponent,
    ShareholdersTreeTableComponent,
    AddShareholders2Component,
    AddOperationsComponent,
    AddCaptablesInfoNameComponent,
  ],
  providers: [ShareholderService, ContactService],
  // entryComponents: [
  //   ShareholdersListComponent,
  //   AddShareholderComponent,
  //   AddShareholdingStatsComponent,
  //   NewShareholdersComponent,
  //   AddShareholders2Component,
  //   AddOperationsComponent,
  // ],
})
export class ShareholdingModule {}
