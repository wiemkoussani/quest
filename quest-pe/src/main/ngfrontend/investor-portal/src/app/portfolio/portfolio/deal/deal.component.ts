import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { Deal } from '../../models/deal';
import * as Highcharts from 'highcharts';
import { Financial } from '../../models/financial';
import { MetricComponent } from '../metric/metric.component';

@Component({
  selector: 'app-deal',
  templateUrl: './deal.component.html',
  styleUrls: ['./deal.component.css'],
})
export class DealComponent implements OnInit {
  deal: Deal = new Deal();
  Highcharts = Highcharts;
  financialChartOptions = {
    chart: {
      type: 'column',
    },
    title: {
      text: 'Entry/Current(or Exit) figures',
    },
    xAxis: {
      categories: ['Sales', 'EBITDA', 'Net equity', 'Net debt', 'Total assets', 'Number of employees'],
      crosshair: true,
    },
    yAxis: {
      min: 0,
    },
    tooltip: {
      headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
      pointFormat:
        '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
        '<td style="padding:0"><b>{point.y:.1f} mm</b></td></tr>',
      footerFormat: '</table>',
      shared: true,
      useHTML: true,
    },
    plotOptions: {
      column: {
        pointPadding: 0.2,
        borderWidth: 0,
      },
    },
    series: [
      {
        color: '#ffcc66',
        name: 'At entry',
        data: [],
      },
      {
        color: '#1B8ECE',
        name: 'As of date/exit',
        data: [],
      },
    ],
  };
  financial: Financial = new Financial();
  moreShown: boolean = false;
  limit: number = 150;
  @ViewChild('financialViewContainerRef', { read: ViewContainerRef, static: true })
  financialViewContainerRef: ViewContainerRef;
  constructor(private cfr: ComponentFactoryResolver) {}

  ngOnInit() {}
  public insertFinancialAtEntryComponent(companyId) {
    this.financialViewContainerRef.clear();
    const factory = this.cfr.resolveComponentFactory(MetricComponent);
    const financialAtEntryComponent = factory.create(this.financialViewContainerRef.parentInjector);
    financialAtEntryComponent.instance.company = { id: companyId };
    financialAtEntryComponent.instance.showMoreDetails = false;
    financialAtEntryComponent.instance.showCategories = false;
    financialAtEntryComponent.instance.withinFieldset = false;
    financialAtEntryComponent.instance.layout = '12';
    this.financialViewContainerRef.insert(financialAtEntryComponent.hostView);
  }
  updateFinancialChart() {
    this.financialChartOptions = {
      chart: {
        type: 'column',
      },
      title: {
        text: 'Entry/Current (or Exit) figures',
      },
      xAxis: {
        categories: ['Sales', 'EBITDA', 'Net equity', 'Net debt', 'Total assets', 'Number of employees'],
        crosshair: true,
      },
      yAxis: {
        min: 0,
      },
      tooltip: {
        headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
        pointFormat:
          '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
          '<td style="padding:0"><b>{point.y:.1f} mm</b></td></tr>',
        footerFormat: '</table>',
        shared: true,
        useHTML: true,
      },
      plotOptions: {
        column: {
          pointPadding: 0.2,
          borderWidth: 0,
        },
      },
      series: [
        {
          color: '#1B8ECE',
          name: 'At entry',
          data: [
            this.financial.entrySales ? this.financial.entrySales : 0,
            this.financial.entryEbitda ? this.financial.entryEbitda : 0,
            this.financial.entryEquity ? this.financial.entryEquity : 0,
            this.financial.entryDebt ? this.financial.entryDebt : 0,
            this.financial.entryAssets ? this.financial.entryAssets : 0,
            this.financial.entryEmployees ? this.financial.entryEmployees : 0,
          ],
        },
        {
          color: '#ffcc66',
          name: 'As of date/exit',
          data: [
            this.financial.exitSales ? this.financial.exitSales : 0,
            this.financial.exitEbitda ? this.financial.exitEbitda : 0,
            this.financial.exitEquity ? this.financial.exitEquity : 0,
            this.financial.exitDebt ? this.financial.exitDebt : 0,
            this.financial.exitAssets ? this.financial.exitAssets : 0,
            this.financial.exitEmployees ? this.financial.exitEmployees : 0,
          ],
        },
      ],
    };
  }

  coInv(): boolean {
    return !this.deal.CoInvIcApproval;
  }

  showValue(val1, val2): boolean {
    return val1 != null && !Number.isNaN(val1) && val2 != null && !Number.isNaN(val2);
  }
}
