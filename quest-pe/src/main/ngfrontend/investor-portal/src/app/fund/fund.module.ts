import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TabViewModule } from 'primeng/tabview';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { FieldsetModule } from 'primeng/fieldset';
import { FundWindowComponent } from './components/fund-window/fund-window.component';
import { ShareholdingComponent } from './components/shareholding/shareholding.component';
import { FundProfileComponent } from './components/profile/profile.component';
import { FundPortfolioComponent } from './components/portfolio/portfolio.component';
import { FundOverviewComponent } from './components/overview/overview.component';
import { CashflowsComponent } from './components/cashflows/cashflows.component';
import { CapitalcallsComponent } from './components/capitalcalls_and_destribution/capitalcalls.component';

import { ProfileService } from './services/profile.service';
import { FundPortfolioService } from './services/portfolio.service';
import { ShareholdingService } from './services/shareholding.service';
import { CashflowService } from './services/cashflows.service';
import { HighchartsChartModule } from 'highcharts-angular';
import { CapcallanddestributionsService } from './services/capcallanddestributions.service';
import { FundListComponent } from './components/fund-list/fund-list.component';
import { CustomStepsModule } from '../shared/components/CustomSteps/steps';
import { DialogModule } from 'primeng/dialog';
import { MultiSelectModule } from 'primeng/multiselect';
import { DropdownModule } from 'primeng/dropdown';
import { AccordionModule } from 'primeng/accordion';
import { CalendarModule } from 'primeng/calendar';
import { SelectButtonModule } from 'primeng/selectbutton';
import { ObjectUtils } from 'primeng/utils';
import { LoadingBarHttpClientModule } from '@ngx-loading-bar/http-client';
import { NumberFormatPipeModule } from '../shared/pipes/number-format.pipe';

import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MultipleFormatPipeModule, RateFormatPipeModule, FeatureToggleDirectiveModule } from 'utils-lib';
import { CheckboxModule } from 'primeng/checkbox';
import { SpinnerModule } from 'primeng/spinner';
import { MultipleValuesGridColumnDirectiveModule } from '../shared/directives/multiple-values-grid-column.directive';
import { TranslateModule } from '@ngx-translate/core';
import { TableModule } from 'primeng/table';
@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    AutoCompleteModule,
    FieldsetModule,
    TabViewModule,
    HighchartsChartModule,
    TableModule,
    DialogModule,
    CustomStepsModule,
    MultiSelectModule,
    DropdownModule,
    LoadingBarHttpClientModule,
    AccordionModule,
    CalendarModule,
    SelectButtonModule,
    NumberFormatPipeModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    ButtonModule,
    InputTextModule,
    RateFormatPipeModule,
    MultipleFormatPipeModule,
    CheckboxModule,
    SpinnerModule,
    MultipleValuesGridColumnDirectiveModule,
    TranslateModule,
    FeatureToggleDirectiveModule,
  ],
  declarations: [
    FundWindowComponent,
    CapitalcallsComponent,
    CashflowsComponent,
    FundOverviewComponent,
    FundPortfolioComponent,
    FundProfileComponent,
    ShareholdingComponent,
    FundListComponent,
  ],
  providers: [
    ProfileService,
    FundPortfolioService,
    ShareholdingService,
    CashflowService,
    CapcallanddestributionsService,
    ObjectUtils,
  ],
  // entryComponents: [
  //   FundWindowComponent,
  //   CapitalcallsComponent,
  //   CashflowsComponent,
  //   FundOverviewComponent,
  //   FundPortfolioComponent,
  //   FundProfileComponent,
  //   ShareholdingComponent,
  //   FundListComponent,
  // ],
})
export class FundModule {}
