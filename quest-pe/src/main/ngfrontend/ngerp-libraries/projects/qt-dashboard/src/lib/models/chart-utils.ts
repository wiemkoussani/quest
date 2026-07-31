
import { noop } from 'rxjs';
import * as Highcharts from 'highcharts';
import { ChartConfiguration } from './chart-configuration';
import { isNil } from 'lodash';


export class ChartOptions {

    static MAP_CHART_OPTIONS(mapWorld): any {
        return {
            chart: {
                map: mapWorld,
            },
            title: {
                text: ''
            },
            subtitle: {
                text: ''
            },
            mapNavigation: {
                enabled: true,
                buttonOptions: {
                    verticalAlign: 'top'
                }
            },
            plotOptions: {
                series: {
                    tooltip: {
                        headerFormat: '',
                        pointFormat: '<b>{point.name}</b>',
                    }
                },
                mappoint: {
                    tooltip: {
                        headerFormat: '',
                        pointFormat: '<b>{point.countryName}</b><br>' +
                            '<b>Irr</b>: {point.irr}<br>' +
                            '<b>N° Exited Companies</b>: {point.numberOfExitedCompanies}<br>' +
                            '<b>N° In Portfolio Companies</b>: {point.numberOfInPortfolioCompanies}',
                    }
                }
            },
            legend: {
                enabled: false
            },
            colorAxis: {
                min: 0
            },
            series: [
                {
                    name: 'world',
                    nullColor: '#eeeeee',
                    color: '#E0E0E0',
                    states: {
                        hover: {
                            color: '#3399cc'
                        }
                    },
                    allAreas: true,
                    data: []
                } as Highcharts.SeriesMapOptions,
                {
                    type: 'mappoint',
                    name: 'Countries',
                    color: '#eb6e1f',
                    dataLabels: {
                        enabled: false,
                        format: '{point.name}'
                    },
                    data: []
                }]
        };
    }

    static BARCHART_OPTIONS(chartOptions: ChartConfiguration): any {

        return {
            lang: {
                drillUpText: 'Go Back'
            },
            chart: {
                type: 'column'
            },
            title: {
                text: !isNil(chartOptions) ? chartOptions.title : ''
            },
            xAxis: {
                type: 'category'
            },
            tooltip: {
                pointFormat: '{series.name}: <b>{point.amountFormatted}</b>'
            },
            legend: {
                enabled: false
            },
            plotOptions: {
                series: {
                    borderWidth: 0,
                    dataLabels: {
                        enabled: true
                    }
                }
            },
            series: [{
                name: !isNil(chartOptions) ? chartOptions.seriesName : '',
                showInLegend: true,
                dataLabels: {
                    enabled: false
                },
                colorByPoint: true,
                data: [],
            }],
            drilldown: {
                drillUpButton: {
                    position: {
                        align: 'top',
                        verticalAlign: 'left',
                    },
                },
                series: []
            }
        };
    }

    static PIECHART_OPTIONS(chartOptions: ChartConfiguration): any {
        return {
            lang: {
                drillUpText: 'Go Back',
            },
            chart: {
                plotBackgroundColor: null,
                plotBorderWidth: null,
                plotShadow: false,
                type: 'pie'
            },
            title: {
                text: !isNil(chartOptions) ? chartOptions.title : ''
            },
            tooltip: {
                pointFormat: '{series.name}: <b>{point.percentage:.1f}%</b>'
            }, legend: {
                itemWidth: 100,
                layout: 'horizontal',
                maxHeight: 56,
                align: 'center',
                verticalAlign: 'bottom',
                y: 20,
                navigation: {
                    activeColor: '#3E576F',
                    animation: true,
                    arrowSize: 12,
                    inactiveColor: '#CCC',
                    style: {
                        fontWeight: 'bold',
                        color: '#333',
                        fontSize: '12px'
                    }
                },
                itemStyle: {
                    color: '#000000',
                    fontWeight: 'bold',
                    textOverflow: 'ellipsis',
                    maxWidth: '100px'
                }
            },
            plotOptions: {
                pie: {
                    allowPointSelect: true,
                    cursor: 'pointer',
                    dataLabels: {
                        enabled: false
                    },
                    showInLegend: true
                }
            },
            series: [{
                name: !isNil(chartOptions) ? chartOptions.seriesName : 'participation',
                size: '100%',
                innerSize: '50%',
                showInLegend: true,
                dataLabels: {
                    enabled: false
                },
                colorByPoint: true,
                data: [],


            }],
            drilldown: {
                drillUpButton: {
                    position: {
                        align: 'top',
                        verticalAlign: 'left',
                        x: 30,
                    },
                },
                series: [],
            }
        };
    }

    static STACKED_BAR_CHART_OPTIONS(chartConfig: ChartConfiguration): any {
        let stackedBarChartWithDrillDown = {
            lang: {
                drillUpText: 'Go Back',
            },
            chart: {
                type: 'column'
            },
            title: {
                text: !isNil(chartConfig) ? chartConfig.title : ''
            },
            xAxis: {
                type: 'category'
            },
            tooltip: {
                pointFormat: '{series.name}: <b>{point.amountFormatted}</b>'
            },
            legend: {
                enabled: false
            },
            plotOptions: {
                series: {
                    stacking: 'normal',
                    borderWidth: 0,
                    dataLabels: {
                        enabled: false
                    }
                }
            },
            series: [],
            drilldown: {
                drillUpButton: {
                    position: {
                        align: 'top',

                        verticalAlign: 'left'
                    }
                },
                series: []
            }
        };
        let simpleStackedBarChart = {
            lang: {
                drillUpText: 'Go Back',
            },
            chart: {
                type: 'column'
            },
            title: {
                text: !isNil(chartConfig) ? chartConfig.title : ''
            },
            xAxis: {
                type: 'category'
            },
            tooltip: {
                pointFormat: '{series.name}: <b>{point.amountFormatted}</b>'
            },
            legend: {
                enabled: false
            },
            plotOptions: {
                series: {
                    stacking: 'normal',
                    borderWidth: 0,
                    dataLabels: {
                        enabled: false
                    }
                }
            },
            series: [],
        };
        if (chartConfig.withDrilldown) {
            return stackedBarChartWithDrillDown;
        } else {
            return simpleStackedBarChart;
        }
    }


    static STACKED_MULTI_BAR_CHART_OPTIONS(chartConfig: ChartConfiguration): any {
        return {
            chart: {
                type: 'column'
            },
            title: {
                text: !isNil(chartConfig) ? chartConfig.title : ''
            },
            xAxis: {
                categories: [],
                crosshair: true
            },
            tooltip: {
                pointFormat: '<b> Company: </b> {series.userOptions.stack} <br> <b style="color:{series.color}">{series.name}: </b> {point.y}'
            },
            legend: {
                enabled: true
            },
            plotOptions: {
                series: {
                    stacking: 'normal',
                    borderWidth: 0,
                    dataLabels: {
                        enabled: false
                    }
                }
            },
            series: [],
            dataLabels: {
                enabled: true,
                rotation: -90,
                color: '#FFFFFF',
                align: 'right',
                format: '{series.userOptions.stack}', // one decimal
                y: 10, // 10 pixels down from the top
                style: {
                    fontSize: '13px',
                    fontFamily: 'Verdana, sans-serif'
                }
            }
        };
    }



    static GROUPED_COLUMN_CHART_OPTIONS(chartConfig: ChartConfiguration): any {
        return {
            chart: {
                type: 'column'
            },
            title: {
                text: chartConfig.title
            },
            xAxis: {
                categories: [],
                crosshair: true
            },
            yAxis: {
                min: 0
            },
            tooltip: {
                headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
                pointFormat: '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
                    '<td style="padding:0"><b>{point.formattedValue}</b></td></tr>',
                footerFormat: '</table>',
                shared: true,
                useHTML: true
            },
            plotOptions: {
                column: {
                    pointPadding: 0.2,
                    borderWidth: 0
                }
            },
            series: []
        };
    }

    static FUNNEL_CHART_OPTIONS(chartConfig: ChartConfiguration): any {
        return {
            chart: {
                type: 'funnel'
            },
            title: {
                text: !isNil(chartConfig) ? chartConfig.title : ''
            },
            plotOptions: {
                series: {
                    dataLabels: {
                        enabled: true,
                        format: '<b>{point.name}</b> ({point.y:,.0f})',
                        softConnector: true
                    },
                    center: ['40%', '50%'],
                    neckWidth: '30%',
                    neckHeight: '25%',
                    width: '80%'
                }
            },
            legend: {
                enabled: false
            },
            responsive: {
                rules: [{
                    condition: {
                        maxWidth: 500
                    },
                    chartOptions: {
                        plotOptions: {
                            series: {
                                dataLabels: {
                                    inside: true
                                },
                                center: ['50%', '50%'],
                                width: '100%'
                            }
                        }
                    }
                }]
            },
            series: [{
                name: '',
                data: []
            }],
        };
    }

    static BAR_SPLINE_CHART_OPTIONS(chartOptions: ChartConfiguration): any {
        return {
            lang: {
                drillUpText: 'Go Back'
            },
            chart: {
                zoomType: 'xy'
            },
            title: {
                text: !isNil(chartOptions) ? chartOptions.title : ''
            },
            subtitle: {
                text: ''
            },
            xAxis: [{
                type: 'category',
                crosshair: true
            }],
            yAxis: [{ // Primary yAxis
                labels: {
                    format: '{value}',
                    style: {
                        color: Highcharts.getOptions().colors[1]
                    }
                },
                title: {
                    text: !isNil(chartOptions) ? chartOptions.firstAxeTitle : '',
                    style: {
                        color: Highcharts.getOptions().colors[1]
                    }
                }
            }, { // Secondary yAxis
                title: {
                    text: !isNil(chartOptions) ? chartOptions.secondAxeTitle : '',
                    style: {
                        color: Highcharts.getOptions().colors[0]
                    }
                },
                labels: {
                    format: '{value}',
                    style: {
                        color: Highcharts.getOptions().colors[0]
                    }
                },
                opposite: true
            }],
            tooltip: {
                shared: true
            },
            legend: {
                layout: 'horizontal',
                align: 'center',
                verticalAlign: 'top',
                floating: false,
                backgroundColor:
                    Highcharts.defaultOptions.legend.backgroundColor || // theme
                    'rgba(255,255,255,0.25)'
            },
            series: [
                {
                    name: !isNil(chartOptions) ? chartOptions.secondAxeTitle : '',
                    type: 'column',
                    yAxis: 1,
                    data: []
                },
                {
                    name: !isNil(chartOptions) ? chartOptions.firstAxeTitle : '',
                    type: 'spline',
                    data: [],
                }
            ],
            drilldown: {
                drillUpButton: {
                    position: {
                        align: 'top',
                        verticalAlign: 'left',
                    },
                },
                allowPointDrilldown: false,
                series: []
            }
        };
    }

    static GROUPED_BAR_CHART_OPTIONS(chartOptions: any): any {
        let chart = {
            lang: {
                drillUpText: 'Go Back',
            },
            type: 'bar',
            title: {
                text: !isNil(chartOptions) ? chartOptions.title : ''
            },
            xAxis: {
                type: 'category',
                crosshair: true
            },
            legend: {
                enabled: false
            },
            tooltip: {
                pointFormat: '<b>n° of {series.name}:  {point.y}</b><br>',
                shared: true
            },
            plotOptions: {
                series: {
                    borderWidth: 0,
                    dataLabels: {
                        enabled: false
                    }
                }
            },
            series: [],
            drilldown: {
                drillUpButton: {
                    position: {
                        align: 'right',
                        verticalAlign: 'top'
                    },
                },
                allowPointDrilldown: false,
                series: []
            }
        };
        !isNil(chartOptions) ? chartOptions.seriesNames.map((sn: string) => chart.series.push(
            {
                type: 'bar',
                name: sn,
                data: []
            })
        ) : noop();

        return chart;
    }
    static BASIC_LINE_OPTIONS(chartConfig: ChartConfiguration): any {
        return {

            title: {
                text: 'Metrics'
            },

            subtitle: {
                text: 'Chart Line'
            },

            yAxis: {
                title: {
                    text: 'Values'
                }
            },

            xAxis: {
                categories: []
            },

            legend: {
                layout: 'vertical',
                align: 'right',
                verticalAlign: 'middle'
            },

            plotOptions: {
                series: {
                    label: {
                        connectorAllowed: false
                    }
                }
            },

            series: [],

            responsive: {
                rules: [{
                    condition: {
                        maxWidth: 500
                    },
                    chartOptions: {
                        legend: {
                            layout: 'horizontal',
                            align: 'center',
                            verticalAlign: 'bottom'
                        }
                    }
                }]
            }

        };
    }

    static GROUPED_BAR_LINE_CHART_OPTIONS(chartConfig: ChartConfiguration): any {
        return {
            chart: {
                type: 'column',
            },

            title: {
                text: 'Action Plan Compliance'
            },

            xAxis: {
                categories: []
            },

            yAxis: [
                { // Secondary yAxis
                    title: {
                        text: 'Percent',
                    },
                    labels: {
                        format: '{value} %',
                    },
                    opposite: true
                },
                { // Primary yAxis
                    labels: {
                        format: '{value}',
                    },
                    title: {
                        text: 'Action',
                    }
                }
            ],

            tooltip: {
                pointFormat: '<b>{x}</b>{series.name} : {point.y} '

            },

            plotOptions: {
                column: {
                    grouping: true
                }
            },

            series: [{
                name: 'Planified Actions',
                yAxis: 1,
                type: 'column',
                data: [],
            }, {
                name: 'Closed Actions',
                yAxis: 1,
                type: 'column',
                data: []
            }, {
                name: 'Remaining Actions',
                yAxis: 1,
                type: 'column',
                data: []
            }, {
                name: 'Theoric Completion Rate',
                type: 'spline',
                data: [],
                tooltip: {
                    valueSuffix: '%'
                }
            }, {
                name: 'Completion Rate',
                type: 'spline',
                data: [],
                tooltip: {
                    valueSuffix: '%'
                }
            }

            ]
        };
    }

    static TREE_MAP_CHART_OPTIONS(chartConfig: ChartConfiguration): any {
        return {

            series: [{
                type: "treemap",
                layoutAlgorithm: 'stripes',
                alternateStartingDirection: true,
                levels: [{
                    level: 1,
                    layoutAlgorithm: 'sliceAndDice',
                    dataLabels: {
                        enabled: true,
                        align: 'left',
                        verticalAlign: 'top',
                        style: {
                            fontSize: '15px',
                            fontWeight: 'bold'
                        }
                    }
                }],
                data: []
            }],
            title: {
                text: ''
            }

        }
    }
}
