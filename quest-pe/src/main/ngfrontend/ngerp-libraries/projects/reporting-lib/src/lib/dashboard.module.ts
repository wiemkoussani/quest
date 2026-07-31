import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DashboardWindowComponent } from './components/dashboard-window/dashboard-window.component';
import { CardModule } from 'primeng/card';
import { TableModule } from 'primeng/table';
import { TabViewModule } from 'primeng/tabview';
import { ButtonModule } from 'primeng/button';
import { TooltipModule } from 'primeng/tooltip';
import { HighchartsChartModule } from 'highcharts-angular';
import { FieldsetModule } from 'primeng/fieldset';
import { CarouselModule } from 'primeng/carousel';

import { OverlayPanelModule } from 'primeng/overlaypanel';
import {
  FeatureToggleDirectiveModule,
  NumberFormatPipeModule,
  TextLimitPipeModule,
  RateFormatPipeModule,
  MultipleFormatPipeModule,
  AbsoluteValuePipeModule,
  CustomSpinnerModule,
} from 'utils-lib';
import { TranslatePipeModule } from './pipes/translate.pipe';
import { AllocationPieChartComponent } from './components/allocation-pie-chart/allocation-pie-chart.component';

@NgModule({
    imports: [
        CardModule,
        FormsModule,
        CommonModule,
        TableModule,
        TabViewModule,
        TranslatePipeModule,
        NumberFormatPipeModule,
        HighchartsChartModule,
        FieldsetModule,
        OverlayPanelModule,
        TextLimitPipeModule,
        ButtonModule,
        FeatureToggleDirectiveModule,
        TooltipModule,
        RateFormatPipeModule,
        MultipleFormatPipeModule,
        AbsoluteValuePipeModule,
        CustomSpinnerModule,
        CarouselModule,
    ],
    declarations: [DashboardWindowComponent, AllocationPieChartComponent],
    exports: [DashboardWindowComponent, AllocationPieChartComponent]
})
export class DashboardModule {}
