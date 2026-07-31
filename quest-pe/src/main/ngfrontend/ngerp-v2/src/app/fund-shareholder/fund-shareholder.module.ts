import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FundShareholderListComponent } from './components/fund-shareholder-list/fund-shareholder-list.component';
import { AddFundShareholderComponent } from './components/add-fund-shareholder/add-fund-shareholder.component';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { ToastModule } from 'primeng/toast';
import { TableModule } from 'primeng/table';
import { LimitToPipeModule } from 'window-lib';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { FieldsetModule } from 'primeng/fieldset';
import { HighchartsChartModule } from 'highcharts-angular';
import { TooltipModule } from 'primeng/tooltip';
import { PaginatorModule } from 'primeng/paginator';
import { PanelModule } from 'primeng/panel';
import { ToolbarModule } from 'primeng/toolbar';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { InputTextModule } from 'primeng/inputtext';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { TabViewModule } from 'primeng/tabview';
import { DialogModule } from 'primeng/dialog';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import {
  GlobalSearchModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  SearchDirectiveModule,
  TableFilterDirectiveModule,
  TextLimitPipeModule,
} from 'utils-lib';
import { TranslateModule } from '@ngx-translate/core';
import { RippleModule } from 'primeng/ripple';
@NgModule({
  imports: [
    CommonModule,
    ReactiveFormsModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    FormsModule,
    TooltipModule,
    PaginatorModule,
    PanelModule,
    ToastModule,
    ToolbarModule,
    AutoCompleteModule,
    InputTextModule,
    TableModule,
    ConfirmDialogModule,
    calendarModule,
    TabViewModule,
    DialogModule,
    LimitToPipeModule,
    TextLimitPipeModule,
    NumberFormatPipeModule,
    NumberFormatDirectiveModule,
    SearchDirectiveModule,
    TableFilterDirectiveModule,
    TranslateModule,
    FieldsetModule,
    HighchartsChartModule,
    GlobalSearchModule,
    GlobalDeleteDirectiveModule,
    RippleModule,
  ],
  declarations: [FundShareholderListComponent, AddFundShareholderComponent],
  providers: [],
  exports: [FundShareholderListComponent],
  // entryComponents: [FundShareholderListComponent, AddFundShareholderComponent],
})
export class FundShareholderModule {}
