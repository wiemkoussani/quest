import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PortfolioCompanyWindowComponent } from './portfolio-company-window/portfolio-company-window.component';
import { DealComponent } from './deal/deal.component';
import { CompanyComponent } from './company/company.component';
import { EsgComponent } from './esg/esg.component';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ToolbarModule } from 'primeng/toolbar';
import { TooltipModule } from 'primeng/tooltip';
import { TreeTableModule } from 'primeng/treetable';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { DealService } from '../services/deal.service';
import { CompanyService } from '../services/company.service';
import { EsgService } from '../services/esg.service';
import { InvestmentCashflowsComponent } from './investment-cashflows/investment-cashflows.component';
import { HighchartsChartModule } from 'highcharts-angular';
import { OverviewComponent } from './overview/overview.component';
import { CompanyListComponent } from './company-list/company-list.component';
import { CustomStepsModule } from '../../shared/components/CustomSteps/steps';
import { TableModule } from 'primeng/table';
import { NumberFormatPipeModule } from '../../shared/pipes/number-format.pipe';
import { TabViewModule } from 'primeng/tabview';
import { TextLimitPipeModule } from '../../shared/pipes/text-limit.pipe';
import { FroalaViewModule, FroalaEditorModule } from 'angular-froala-wysiwyg';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { FieldsetModule } from 'primeng/fieldset';
import { CheckboxModule } from 'primeng/checkbox';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { CalendarModule } from 'primeng/calendar';
import { SelectButtonModule } from 'primeng/selectbutton';
import { AccordionModule } from 'primeng/accordion';
import { MultipleFormatPipeModule, RateFormatPipeModule, FeatureToggleDirectiveModule } from 'utils-lib';
import { MetricComponent } from './metric/metric.component';
import { ExcelLikeMetricsEditOnlyComponent } from './metric/excel-like-metrics-edit-only/excel-like-metrics-edit-only.component';
import { ToastModule } from 'primeng/toast';
import { TranslateModule } from '@ngx-translate/core';
import { CategoriesTreeDirectiveModule } from 'src/app/shared/directives/categories-tree.directive';

@NgModule({
  imports: [
    CommonModule,
    CustomStepsModule,
    HighchartsChartModule,
    TableModule,
    NumberFormatPipeModule,
    AutoCompleteModule,
    FormsModule,
    TabViewModule,
    TextLimitPipeModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    OverlayPanelModule,
    FieldsetModule,
    CheckboxModule,
    ButtonModule,
    DialogModule,
    CalendarModule,
    SelectButtonModule,
    AccordionModule,
    RateFormatPipeModule,
    MultipleFormatPipeModule,
    TreeTableModule,
    FeatureToggleDirectiveModule,
    TooltipModule,
    ToolbarModule,
    ReactiveFormsModule,
    ToastModule,
    TranslateModule,
    CategoriesTreeDirectiveModule,
  ],

  declarations: [
    PortfolioCompanyWindowComponent,
    DealComponent,
    CompanyComponent,
    EsgComponent,
    InvestmentCashflowsComponent,
    OverviewComponent,
    CompanyListComponent,
    MetricComponent,
    ExcelLikeMetricsEditOnlyComponent,
  ],
  providers: [DealService, CompanyService, EsgService],
  // entryComponents: [
  //   PortfolioCompanyWindowComponent,
  //   DealComponent,
  //   CompanyComponent,
  //   EsgComponent,
  //   InvestmentCashflowsComponent,
  //   OverviewComponent,
  //   CompanyListComponent,
  //   MetricComponent,
  //   ExcelLikeMetricsEditOnlyComponent,
  // ],
  exports: [MetricComponent],
})
export class PortfolioModule {}
