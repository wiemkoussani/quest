import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { DashboardLayoutComponent } from './layout/containers/dashboard-layout/dashboard-layout.component';

import { CommonModule } from '@angular/common';
import { GridsterModule } from 'angular-gridster2';
import { DashboardsListComponent } from './layout/containers/dashboards-list/dashboards-list.component';
import { DashboardLayoutTemplateViewComponent } from './layout/containers/dashboard-layout-template-view/dashboard-layout-template-view.component';
import { DashboardViewComponent } from './layout/containers/dashboard-view/dashboard-view.component';
import { InputTextModule } from 'primeng/inputtext';
import { TableModule } from 'primeng/table';
import { MatGridListModule } from '@angular/material/grid-list';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { HighchartsChartModule } from 'highcharts-angular';
import {
  SearchDirectiveModule,
  CountriesTreeDirectiveModule,
  SectorsTreeDirectiveModule,
  NumberFormatPipeModule,
  FeatureToggleDirectiveModule,
} from 'utils-lib';
import { SelectButtonModule } from 'primeng/selectbutton';
import { DashboardStore } from './store/dashboard.store';
import { DealService } from '../deal/services/deal.service';
import { SectorTreeModule } from '../utils/components/sectors-tree/sectors-tree.component';
import { CarouselModule } from 'primeng/carousel';
import { CalendarModule } from 'primeng/calendar';
import { MetricsCarouselComponent } from 'src/app/reporting-dashboard/widgets/containers/metrics-carousel/metrics-carousel.component';
import { FilterComponent } from './layout/components/filter/filter.component';
import { DealFilterComponent } from './layout/components/deal-filter/deal-filter.component';
import { FundRaisingFilterComponent } from './layout/components/fund-raising-filter/fund-raising-filter.component';
import { CashflowFilterComponent } from './layout/components/cashflow-filter/cashflow-filter.component';
import { CompanyDistributionComponent } from './widgets/containers/company-distribution/company-distribution.component';
import { GridsterConfigService } from './services/gridster-config.service';
import { GlobalContainerComponent } from './widgets/containers/global-container/global-container.component';
import { WidgetsConfigService } from './services/widgets-config.service';
import { DropdownModule } from 'primeng/dropdown';
import { QtDashboardModule } from 'qt-dashboard';
import { CountryTreeModule } from '../utils/components/country-tree/country-tree.component';
import { MapChartComponent } from './widgets/containers/map-chart/map-chart.component';
import { WidgetBuilderComponent } from './layout/components/widget-builder/widget-builder.component';
import { DragDropModule as DragDropModuleCDK } from '@angular/cdk/drag-drop';
import { CustomWidgetComponent } from './widgets/containers/custom-widget/custom-widget.component';
import { EsgActionPlansFilterComponent } from './layout/components/esg-action-plans-filter/esg-action-plans-filter.component';
import { ToolbarModule } from 'primeng/toolbar';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ProgressBarModule } from 'primeng/progressbar';
import { AccordionModule } from 'primeng/accordion';
import { MenuModule } from 'primeng/menu';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { DragDropModule } from 'primeng/dragdrop';
import { InputSwitchModule } from 'primeng/inputswitch';
import { ButtonModule } from 'primeng/button';
import { FieldsetModule } from 'primeng/fieldset';
import { TreeModule } from 'primeng/tree';
import { TooltipModule } from 'primeng/tooltip';
import { TabViewModule } from 'primeng/tabview';
import { SidebarModule } from 'primeng/sidebar';
import { SideBarComponent } from './layout/components/sideBar/sideBar.component';
import { GridsComponent } from './layout/components/grids/grids.component';
import { DashboardLayoutDirective } from './directives/dashboard-layout-directive';
import { TranslateModule } from '@ngx-translate/core';
import { CrmContactModule } from '../crm-contact/crm-contact.module';

@NgModule({
  declarations: [
    DashboardLayoutComponent,
    DashboardsListComponent,
    DashboardLayoutTemplateViewComponent,
    DashboardViewComponent,
    MetricsCarouselComponent,
    FilterComponent,
    DealFilterComponent,
    FundRaisingFilterComponent,
    CashflowFilterComponent,
    CompanyDistributionComponent,
    GlobalContainerComponent,
    EsgActionPlansFilterComponent,
    MapChartComponent,
    WidgetBuilderComponent,
    CustomWidgetComponent,
    SideBarComponent,
    GridsComponent,
    DashboardLayoutDirective,
    DashboardLayoutComponent,
    DashboardsListComponent,
    DashboardLayoutTemplateViewComponent,
    DashboardViewComponent,
    MetricsCarouselComponent,
    CompanyDistributionComponent,
    GlobalContainerComponent,
    MapChartComponent,
    WidgetBuilderComponent,
    CustomWidgetComponent,
  ],
  imports: [
    SectorTreeModule,
    CountryTreeModule,
    QtDashboardModule,
    CarouselModule,
    ReactiveFormsModule,
    FormsModule,
    NumberFormatPipeModule,
    SelectButtonModule,
    ToolbarModule,
    AutoCompleteModule,
    SectorsTreeDirectiveModule,
    SearchDirectiveModule,
    CountriesTreeDirectiveModule,
    HighchartsChartModule,
    ProgressBarModule,
    MatProgressSpinnerModule,
    MatGridListModule,
    TableModule,
    CommonModule,
    AccordionModule,
    GridsterModule,
    InputTextModule,
    MenuModule,
    ProgressSpinnerModule,
    DragDropModule,
    InputSwitchModule,
    ButtonModule,
    CalendarModule,
    DropdownModule,
    FieldsetModule,
    TreeModule,
    TooltipModule,
    DragDropModuleCDK,
    TabViewModule,
    FeatureToggleDirectiveModule,
    SidebarModule,
    TranslateModule,
    CrmContactModule,
  ],
  providers: [DashboardStore, DealService, GridsterConfigService, WidgetsConfigService],
  exports: [],
})
export class ReportingModule {}
