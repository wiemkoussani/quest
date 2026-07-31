import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TimeSheetComponent } from './components/time-sheet/time-sheet.component';
import { TableModule } from 'primeng/table';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { InputTextModule } from 'primeng/inputtext';
import { TotalDirective } from './directives/total.directive';
import { TimeSheetService } from './services/time-sheet.service';
import { ButtonModule } from 'primeng/button';
import { TooltipModule } from 'primeng/tooltip';
import { TimeSheetReportingComponent } from './components/reporting/time-sheet-reporting.component';
import { StackedColumnChartComponent } from './components/reporting/charts/stacked-column-chart/stacked-column-chart.component';
import { HighchartsChartModule } from 'highcharts-angular';
import { ChartsComponent } from './components/reporting/charts/charts.component';
import { PieChartComponent } from './components/reporting/charts/pie-chart/pie-chart.component';
import { FilterComponent } from './components/reporting/charts/filter/filter.component';
import { SearchDirectiveModule } from 'utils-lib';
import { ToastModule } from 'primeng/toast';
import { BlockUIModule } from 'primeng/blockui';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { TabViewModule } from 'primeng/tabview';
import { FieldsetModule } from 'primeng/fieldset';
import { MenubarModule } from 'primeng/menubar';
import { CalendarModule } from 'primeng/calendar';
import { ToolbarModule } from 'primeng/toolbar';
@NgModule({
  imports: [
    CommonModule,
    TableModule,
    FormsModule,
    InputTextModule,
    ButtonModule,
    TooltipModule,
    ToolbarModule,
    CalendarModule,
    MenubarModule,
    TabViewModule,
    HighchartsChartModule,
    FieldsetModule,
    ReactiveFormsModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    BlockUIModule,
    ToastModule,
  ],
  declarations: [
    TimeSheetComponent,
    TotalDirective,
    TimeSheetReportingComponent,
    StackedColumnChartComponent,
    ChartsComponent,
    PieChartComponent,
    FilterComponent,
  ],
  providers: [TimeSheetService],
  // entryComponents: [FilterComponent, TimeSheetComponent, TimeSheetReportingComponent, ChartsComponent],
})
export class TimeSheetModule {}
