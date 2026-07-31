import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {TopNTableComponent} from './widgets/components/top-n-table/top-n-table.component';
import {ColumnChartDrilldownComponent} from './widgets/components/column-chart-drilldown/column-chart-drilldown.component';
import {PieChartDrillDownComponent} from './widgets/components/pie-chart-drilldown/pie-chart-drill-down.component';
import {CombinedColumnPieChartComponent} from './widgets/components/combined-column-pie-chart/combined-column-pie-chart.component';
import {MapChartComponent} from './widgets/components/map-chart/map-chart.component';
import {GroupedBarChartDrilldownComponent} from './widgets/components/grouped-bar-chart-drilldown/grouped-bar-chart-drilldown.component';
import {EmptyDataSetComponent} from './widgets/components/empty-data-set/empty-data-set.component';
import {LoadingSpinnerComponent} from './widgets/components/loading-spinner/loading-spinner.component';
import {CombinedColumnSplineChartComponent} from './widgets/components/combined-column-spline-chart/combined-column-spline-chart.component';
import {StackedColumnChartComponent} from './widgets/components/stacked-column-chart/stacked-column-chart.component';
import {GroupedColumnChartComponent} from './widgets/components/grouped-column-chart/grouped-column-chart.component';
import {SidePanelComponent} from './layout/components/side-panel/side-panel.component';
import {MainGridComponent} from './layout/components/main-grid/main-grid.component';
import {ToolBarComponent} from './layout/components/tool-bar/tool-bar.component';
import {GridsterModule} from 'angular-gridster2';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {DashboardLayoutTemplateViewComponent} from './layout/components/dashboard-layout-template-view/dashboard-layout-template-view.component';
import {AccordionModule} from 'primeng/accordion'
import{ButtonModule} from 'primeng/button'
import{  AutoCompleteModule} from 'primeng/autocomplete'
import{DragDropModule} from 'primeng/dragdrop'
import {InputSwitchModule} from 'primeng/inputswitch'
import{MenuModule} from 'primeng/menu'
import {ProgressBarModule} from 'primeng/progressbar'
import {ProgressSpinnerModule} from 'primeng/progressspinner'
import{ToolbarModule} from 'primeng/toolbar'
import {InputTextModule} from 'primeng/inputtext';
import {TableModule} from 'primeng/table';
import {HighchartsChartModule} from 'highcharts-angular';
import {SelectButtonModule} from 'primeng/selectbutton';
import {DashboardLayoutItemDirective} from './directives/dashboard-layout-item.directive';
import { MatGridListModule } from '@angular/material/grid-list';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import {GridsterConfigService} from './services/gridster-config.service';
import {QtDashboardService} from './qt-dashboard.service';
import { FunnelChartComponent } from './widgets/components/funnel-chart/funnel-chart.component';
import { GroupedBarLineChartComponent } from './widgets/components/grouped-bar-line-chart/grouped-bar-line-chart.component';
import { TreeMapChartComponent } from './widgets/components/tree-map-chart/tree-map-chart.component';
import { BasicLineComponent } from './widgets/components/basic-line/basic-line.component';


@NgModule({
  declarations: [
    TopNTableComponent,
    ColumnChartDrilldownComponent,
    PieChartDrillDownComponent,
    CombinedColumnPieChartComponent,
    MapChartComponent,
    GroupedBarChartDrilldownComponent,
    EmptyDataSetComponent,
    LoadingSpinnerComponent,
    CombinedColumnSplineChartComponent,
    StackedColumnChartComponent,
    GroupedColumnChartComponent,
    SidePanelComponent,
    MainGridComponent,
    ToolBarComponent,
    DashboardLayoutTemplateViewComponent,
    DashboardLayoutItemDirective,
    FunnelChartComponent,
    GroupedBarLineChartComponent,
    TreeMapChartComponent,
    BasicLineComponent
  ],
  providers: [
    GridsterConfigService,
    QtDashboardService
  ],
  imports: [
    FormsModule,
    ReactiveFormsModule,
    CommonModule,
    GridsterModule,
    AccordionModule,
    AutoCompleteModule,
    ButtonModule,
    DragDropModule,
    InputSwitchModule,
    MenuModule,
    ProgressBarModule,
    ProgressSpinnerModule,
    ToolbarModule,
    InputTextModule,
    TableModule,
    HighchartsChartModule,
    SelectButtonModule,
    MatGridListModule,
    MatProgressSpinnerModule
  ],
  exports: [
    TopNTableComponent,
    ColumnChartDrilldownComponent,
    PieChartDrillDownComponent,
    CombinedColumnPieChartComponent,
    MapChartComponent,
    GroupedBarChartDrilldownComponent,
    EmptyDataSetComponent,
    LoadingSpinnerComponent,
    CombinedColumnSplineChartComponent,
    StackedColumnChartComponent,
    GroupedColumnChartComponent,
    SidePanelComponent,
    MainGridComponent,
    ToolBarComponent,
    FunnelChartComponent,
    DashboardLayoutItemDirective,
    GroupedBarLineChartComponent,
    TreeMapChartComponent,
    BasicLineComponent
  ]
})
export class QtDashboardModule {
}
