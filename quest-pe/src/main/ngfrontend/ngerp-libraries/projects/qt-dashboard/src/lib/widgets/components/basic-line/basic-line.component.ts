import {AfterViewInit, Component, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {ChartConfiguration} from '../../../models/chart-configuration';
import * as Highcharts from 'highcharts';
import {Subject} from 'rxjs';
import {isNil} from "lodash";
import {ChartOptions} from '../../../models/chart-utils';
import {Chart} from 'highcharts';

@Component({
  selector: 'basic-line',
  templateUrl: './basic-line.component.html',
  styleUrls: ['./basic-line.component.css']
})
export class BasicLineComponent implements OnInit, OnChanges {
  @Input() dataSource: any[];
  @Input() isLoading: boolean;
  @Input() chartConfig: ChartConfiguration;

  Highcharts: typeof Highcharts = Highcharts;
  updateFromInput: boolean = false;
  emptyDataSet: boolean = false;
  chartInstance: Highcharts.Chart;
  chartOptions: any = ChartOptions.BASIC_LINE_OPTIONS(null);

  @Input() reflowSubject: Subject<any>;

  constructor() { }

  ngOnInit(): void {
    if(this.reflowSubject != undefined) {
      this.reflowSubject.asObservable().subscribe(() => this.reflow());
    }
  }
  ngOnChanges(changes: SimpleChanges): void {
    if (!isNil(changes.dataSource.currentValue)) {
      this.drawChart(changes.dataSource.currentValue);
    }
  }
  drawChart(source: any[]){
    this.emptyDataSet = source.length == 0;
    const series: any[] = [];
    const categories: any[] = [];

      const dict: Map<string, any[]> = new Map();
      const chartSource = source[0];

      chartSource.xAxeList.map(groupedMetricsValue => {
        groupedMetricsValue.yAxeList.map(yAxe => {
          const nameByGroup = yAxe.group+'_'+yAxe.name;
          if(!dict.has(nameByGroup)){
            dict.set(nameByGroup, []);
          }
        });
      });
      chartSource.xAxeList.map(groupedMetricsValue => {
        categories.push(groupedMetricsValue.name);
        const companyMetricsHavingValue = [];
        groupedMetricsValue.yAxeList.map(yAxe => {
          const nameByGroup = yAxe.group+'_'+yAxe.name;
          dict.get(nameByGroup).push({y: yAxe.value, formattedValue: yAxe.value});
          companyMetricsHavingValue.push(nameByGroup);
        });
        for(let[dictKey, dictValues] of dict.entries()){
          if(!companyMetricsHavingValue.some(cm => cm == dictKey)){
            dict.get(dictKey).push({y: null, formattedValue: null});
          }
        }
      });
      console.log({dict: dict});
      for(let[dictKey, dictValues] of dict.entries()){
        series.push({name: dictKey, data: dictValues});
      }

    console.log({series: series});
    this.updateBarChart(series, categories);
  }
  updateBarChart(series: any[], categories: any[]){
    this.chartOptions = ChartOptions.BASIC_LINE_OPTIONS(this.chartConfig);
    this.chartOptions.xAxis.categories = categories;
    this.chartOptions.series = series;
    this.updateFromInput = true;
  }

  setChartInstance(chartInstatnce: Chart){
    this.chartInstance = chartInstatnce;
    setTimeout(() => {
      this.reflow();
    }, 100);
  }

  reflow() {
    this.chartInstance.reflow();
  }
}
