import {AfterViewInit, Component, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {noop, Subject} from 'rxjs';
import * as Highcharts from 'highcharts';
import {Chart} from 'highcharts';
import Drilldown from 'highcharts/modules/drilldown';
import {ChartConfiguration} from '../../../models/chart-configuration';
import {ChartOptions} from '../../../models/chart-utils';
import {isNil} from 'lodash';

Drilldown(Highcharts);

@Component({
    selector: 'stacked-column-chart',
    templateUrl: './stacked-column-chart.component.html',
    styleUrls: ['./stacked-column-chart.component.css']
})

export class StackedColumnChartComponent implements OnInit, OnChanges {

    @Input() dataSource: any;
    @Input() isLoading: any;
    @Input() chartConfig: ChartConfiguration;
    @Input() xyFormat: boolean = false;

    Highcharts: typeof Highcharts = Highcharts;
    chartInstance: Highcharts.Chart;
    updateFromInput: boolean = false;
    chartOptions = (this.xyFormat) ? ChartOptions.STACKED_MULTI_BAR_CHART_OPTIONS(new ChartConfiguration()) : ChartOptions.STACKED_BAR_CHART_OPTIONS(new ChartConfiguration());
    emptyDataSet: boolean = false;
    @Input() reflowSubject: Subject<any>;

    constructor() {
    }

    ngOnInit(): void {
        if (this.reflowSubject != undefined) {
            this.reflowSubject.asObservable().subscribe(() => this.reflow());
        }
    }

    ngOnChanges(changes: SimpleChanges): void {
        if (!isNil(changes.dataSource.currentValue)) {
            this.drawChart(changes.dataSource.currentValue);
        }
    }

    drawChart(source: any[],) {
        this.emptyDataSet = source.length == 0;
        this.chartConfig.withDrilldown ? this.drillUp() : noop();
        const dataDrilldownSeries: any[] = [];
        let series: any[] = [];
        const level: number = 1;
        const categories = [];
        if (this.xyFormat) {
            const dict: Map<string, any> = new Map();
            const chartSource = source[0];
            const metrics = [];
            chartSource.xAxeList.map(groupedMetricsValue => {
                categories.push(groupedMetricsValue.name);
                groupedMetricsValue.yAxeList.map(yAxe => {
                    if (!series.some(serie => serie.name == yAxe.name && serie.stack == yAxe.group)) {
                        if (metrics.some(metric => metric == yAxe.name)) {
                            series.push({
                                name: yAxe.name,
                                data: [],
                                stack: yAxe.group,
                                linkedTo: ':previous',
                                color: Highcharts.getOptions().colors[metrics.indexOf(yAxe.name)]
                            });
                        } else {
                            metrics.push(yAxe.name);
                            series.push({
                                name: yAxe.name,
                                data: [],
                                stack: yAxe.group,
                                color: Highcharts.getOptions().colors[metrics.indexOf(yAxe.name)]
                            });
                        }

                    }
                });
            });
            chartSource.xAxeList.map(groupedMetricsValue => {
                let hasAtLeastOneValue = false;
                groupedMetricsValue.yAxeList.map(yAxe => {
                    const seriesElement = series.find(serie => serie.name == yAxe.name && serie.stack == yAxe.group);
                    if (seriesElement) {
                        seriesElement.data.push(yAxe.value);
                        hasAtLeastOneValue = true;
                    }
                });
                if (hasAtLeastOneValue) {
                    let maxLength = 0;
                    series.map(serie => {
                        if (serie.data.length > maxLength) {
                            maxLength = serie.data.length;
                        }
                    });
                    series.map(serie => {
                        if (serie.data.length < maxLength) {
                            serie.data.push(0);
                        }
                    });
                }
            });
        } else {
            source.map((entry: any) => {
                let data: any[] = [];
                entry.statsPerYear.map((statsPerYear: any) => {
                    let obj: any = {};
                    obj.name = statsPerYear.year;
                    obj.y = statsPerYear.amount;
                    obj.amountFormatted = statsPerYear.amountFormatted;
                    this.chartConfig.withDrilldown ? obj.drilldown = 'DrillDown Of ' + entry.name + ' Level ' + level + ' Year ' + statsPerYear.year : noop();
                    data.push(obj);
                    this.chartConfig.withDrilldown ? this.addDrillDown(dataDrilldownSeries, statsPerYear, level, statsPerYear.year, entry.name) : noop();
                });
                series.push(
                    {name: entry.name, data: data}
                );
            });
        }
        this.updateStackedBarChart(series, dataDrilldownSeries, categories);
    }

    addDrillDown(drilldownSeries: any[], node: any, level: number, year: number, entryName: string) {
        let data: any[] = [];
        let nextLevel: number = level + 1;
        if (!isNil(node.nodes) && node.nodes.length != 0) {
            if (node.nodes.length != 0) {
                for (let n of node.nodes) {
                    data.push(
                        {
                            name: n.name,
                            y: n.amount,
                            amountFormatted: n.amountFormatted,
                            drilldown: 'DrillDown Of ' + n.name + ' Level ' + nextLevel + ' Year ' + year,
                        }
                    );
                    this.addDrillDown(drilldownSeries, n, level + 1, year, n.name);
                }
            }
            drilldownSeries.push(
                {
                    name: entryName,
                    id: 'DrillDown Of ' + entryName + ' Level ' + level + ' Year ' + year,
                    showInLegend: true,
                    dataLabels: {
                        enabled: false
                    },
                    colorByPoint: true,
                    data: data,
                }
            );
        }
    }

    updateStackedBarChart(series: any[], dataDrilldownSeries: any[], categories?: any[]) {
        if(this.xyFormat && this.hasSingleColumnOnly(this.dataSource)){
            const formattedSource = [];
            this.chartOptions = ChartOptions.PIECHART_OPTIONS(this.chartConfig);
            const total = this.dataSource[0].xAxeList[0].yAxeList.reduce((a, b)=> a + b.value,0);
            for (let yAxeList of this.dataSource[0].xAxeList[0].yAxeList) {
                formattedSource.push({amount: yAxeList.value, name: yAxeList.name, amountFormatted: yAxeList.value, percentage: yAxeList.value/total, nodes: []});
            }
            const data = [];
            for (let n of formattedSource) {
                let entry: any = {};
                entry.name = n.name;
                entry.y = n.percentage;
                entry.amountFormatted = n.amountFormatted;
                data.push(entry)
            }
            this.chartOptions.title.text = this.dataSource[0].xAxeList[0].yAxeList[0].group +' / '+ this.dataSource[0].xAxeList[0].name;
            this.chartOptions.series[0].data = data;
        }else {
            if (this.xyFormat) {
                this.chartOptions = ChartOptions.STACKED_MULTI_BAR_CHART_OPTIONS(this.chartConfig);
                this.chartOptions.xAxis.categories = categories;
            } else {
                this.chartOptions = ChartOptions.STACKED_BAR_CHART_OPTIONS(this.chartConfig);
            }
            this.chartOptions.series = series;
            if (this.chartConfig.withDrilldown) {
                this.chartOptions.drilldown ? this.chartOptions.drilldown.series = dataDrilldownSeries : noop();
            }
        }
        this.updateFromInput = true;
    };

    setChartInstance(chart: Chart) {
        this.chartInstance = chart;
        setTimeout(() => {
            this.reflow();
        }, 100);
    }

    drillUp() {
        let i: number = 1;
        while (i < this.chartConfig.drillDownLevels) {
            i++;
            this.chartInstance ? this.chartInstance.drillUp() : noop();
        }
    }

    reflow() {
        this.chartInstance.reflow();
    }

    hasSingleColumnOnly(src: any): boolean {
        let result: boolean = false;
        src.map((src, index) => {
            if (src.xAxeList != undefined) {
                if (src.xAxeList.length == 1) {
                    result = true;
                    let group;
                    src.xAxeList[0].yAxeList.map(yaxe => {
                        if (group == undefined) {
                            group = yaxe.group;
                        }
                        if (group != yaxe.group) {
                            result = false;
                        }
                    });
                }
            }
        });
        return result;
    }
}
