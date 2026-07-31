import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DashboardComponent } from './dashboard.component';
import { HighchartsChartModule } from 'highcharts-angular';
import { DashboardService } from './services/dashboard.service';
import { TableModule } from 'primeng/table';
import { FieldsetModule } from 'primeng/fieldset';
import { CarouselModule } from 'primeng/carousel';
import { CardModule } from 'primeng/card';

@NgModule({
  declarations: [DashboardComponent],
  imports: [CardModule, CommonModule, HighchartsChartModule, TableModule, FieldsetModule, CarouselModule],
  exports: [DashboardComponent],
  providers: [DashboardService],
  // entryComponents: [DashboardComponent],
})
export class DashboardModule {}
