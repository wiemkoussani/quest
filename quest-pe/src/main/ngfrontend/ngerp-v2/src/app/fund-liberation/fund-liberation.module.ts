import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { TooltipModule } from 'primeng/tooltip';
import { PaginatorModule } from 'primeng/paginator';
import { PanelModule } from 'primeng/panel';
import { ToastModule } from 'primeng/toast';
import { ToolbarModule } from 'primeng/toolbar';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { InputTextModule } from 'primeng/inputtext';
import { TableModule } from 'primeng/table';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { CalendarModule } from 'primeng/calendar';
import { TabViewModule } from 'primeng/tabview';
import { DialogModule } from 'primeng/dialog';
import { LimitToPipeModule } from 'window-lib';
import {
  GlobalSearchModule,
  NumberFormatDirectiveModule,
  NumberFormatPipeModule,
  QuestTableModule,
  SearchDirectiveModule,
  TableFilterDirectiveModule,
  TextLimitPipeModule,
  TranslatePipeModule,
} from 'utils-lib';
import { TranslateModule } from '@ngx-translate/core';
import { FieldsetModule } from 'primeng/fieldset';
import { HighchartsChartModule } from 'highcharts-angular';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { RippleModule } from 'primeng/ripple';
import { FundLiberationComponent } from './components/fund-liberation/fund-liberation.component';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { SpeedDialModule } from 'primeng/speeddial';
import {UtilsModule} from "../utils/utils.module";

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
    CalendarModule,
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
    OverlayPanelModule,
    QuestTableModule,
    TranslatePipeModule,
    SpeedDialModule,
    UtilsModule,
  ],
  declarations: [FundLiberationComponent],
  providers: [],
  exports: [FundLiberationComponent],
})
export class FundLiberationModule {}
