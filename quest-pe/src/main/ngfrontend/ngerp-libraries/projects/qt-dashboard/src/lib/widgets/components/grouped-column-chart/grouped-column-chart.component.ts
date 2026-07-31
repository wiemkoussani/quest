import {AfterViewInit, Component, Input, OnChanges, OnInit} from '@angular/core';
import * as Highcharts from 'highcharts';
import {Chart} from 'highcharts';
import {isNil} from 'lodash';
import {ChartConfiguration} from '../../../models/chart-configuration';
import {ChartOptions} from '../../../models/chart-utils';
import {SimpleChanges} from '@angular/core';
import {Subject, Subscription} from 'rxjs';

@Component({
    selector: 'grouped-column-chart',
    templateUrl: './grouped-column-chart.component.html',
    styleUrls: ['./grouped-column-chart.component.css']
})
export class GroupedColumnChartComponent implements OnInit, OnChanges {

    @Input() dataSource: any[];
    @Input() isLoading: boolean;
    @Input() chartConfig: ChartConfiguration;
    @Input() xyFormat: boolean = false;

    Highcharts: typeof Highcharts = Highcharts;
    updateFromInput: boolean = false;
    emptyDataSet: boolean = false;
    chartInstance: Highcharts.Chart;
    chartOptions: any;
    subs: Subscription = new Subscription();
    @Input() reflowSubject: Subject<any>;

    constructor() {
    }

    ngOnInit(): void {
        setTimeout(() => {
            this.subs.add(this.reflowSubject.asObservable().subscribe(() => this.reflow()));
        }, 1000);
    }
    ngOnChanges(changes: SimpleChanges): void {
        if (!isNil(changes.dataSource.currentValue)) {
            this.drawChart(changes.dataSource.currentValue);
        }
    }

    drawChart(source: any[]){
        this.emptyDataSet = source.length == 0;
        const series: any[] = [];
        const high: any[] = [];
        const low: any[] = [];
        const amount: any[] = [];
        const categories: any[] = [];

        if(this.xyFormat){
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
            for(let[dictKey, dictValues] of dict.entries()){
                series.push({name: dictKey, data: dictValues});
            }
        }else{
            source.map(entry => {
                categories.push(entry.name);
                high.push({y: entry.high, formattedValue: entry.highFormatted});
                low.push({y: entry.low, formattedValue: entry.lowFormatted});
                amount.push({y: entry.amount, formattedValue: entry.amountFormatted});
            });
            series.push({name: 'Low', data: low});
            series.push({name: 'Amount', data: amount});
            series.push({name: 'High', data: high});
        }
        this.updateBarChart(series, categories);
    }

    updateBarChart(series: any[], categories: any[]){
      this.chartOptions = ChartOptions.GROUPED_COLUMN_CHART_OPTIONS(this.chartConfig);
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

    ngOnDestroy(): void {
    }

}
