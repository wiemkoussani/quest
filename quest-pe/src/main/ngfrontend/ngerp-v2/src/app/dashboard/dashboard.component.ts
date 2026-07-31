declare var require: any;
import { AfterViewInit, Component, OnInit } from '@angular/core';
import * as Highcharts from 'highcharts';
import StockModule from 'highcharts/modules/stock';
import MapModule from 'highcharts/modules/map';
import ExportingModule from 'highcharts/modules/exporting';
import { DashboardService } from './services/dashboard.service';
const mapWorld = require('@highcharts/map-collection/custom/world.geo.json');
StockModule(Highcharts);
MapModule(Highcharts);
ExportingModule(Highcharts);

Highcharts.setOptions({
  title: {
    style: {
      color: 'tomato',
    },
  },
  legend: {
    enabled: true,
  },
});

@Component({
  selector: 'dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css'],
})
export class DashboardComponent implements OnInit {
  dashboardData: any = {};
  Highcharts = Highcharts;
  mapChart: Highcharts.Options = {
    chart: {
      map: mapWorld,
      renderTo: 'Div0',
      height: 230,
      events: {
        load() {
          this.mapZoom(0.4);
        },
      },
    },
    title: {
      text: '',
    },
    subtitle: {
      text: '',
    },
    mapNavigation: {
      enabled: true,
      buttonOptions: {
        verticalAlign: 'top',
      },
    },
    plotOptions: {
      series: {
        tooltip: {
          headerFormat: '',
          pointFormat: '<b>{point.name}</b>',
        },
      },
      mappoint: {
        tooltip: {
          headerFormat: '',
          pointFormat: '<b>{point.name}</b><br><b>Address</b>: {point.dataLabels.className}',
        },
      },
    },
    legend: {
      enabled: false,
    },
    colorAxis: {
      min: 0,
    },
    series: [
      {
        name: 'world',
        nullColor: '#eeeeee',
        color: '#E0E0E0',
        states: {
          hover: {
            color: '#3399cc',
          },
        },
        allAreas: true,
        data: [
          ['fo', 0],
          ['um'],
          ['us'],
          ['jp'],
          ['sc'],
          ['in'],
          ['fr'],
          ['fm'],
          ['cn'],
          ['pt'],
          ['sw'],
          ['sh'],
          ['br'],
          ['ki'],
          ['ph'],
          ['mx'],
          ['es'],
          ['bu'],
          ['mv'],
          ['sp'],
          ['gb'],
          ['gr'],
          ['as'],
          ['dk'],
          ['gl'],
          ['gu'],
          ['mp'],
          ['pr'],
          ['vi'],
          ['ca'],
          ['st'],
          ['cv'],
          ['dm'],
          ['nl'],
          ['jm'],
          ['ws'],
          ['om'],
          ['vc'],
          ['tr'],
          ['bd'],
          ['lc'],
          ['nr'],
          ['no'],
          ['kn'],
          ['bh'],
          ['to'],
          ['fi'],
          ['id'],
          ['mu'],
          ['se'],
          ['tt'],
          ['my'],
          ['pa'],
          ['pw'],
          ['tv'],
          ['mh'],
          ['cl'],
          ['th'],
          ['gd'],
          ['ee'],
          ['ag'],
          ['tw'],
          ['bb'],
          ['it'],
          ['mt'],
          ['vu'],
          ['sg'],
          ['cy'],
          ['lk'],
          ['km'],
          ['ru'],
          ['fj'],
          ['va'],
          ['sm'],
          ['kz'],
          ['az'],
          ['tj'],
          ['ls'],
          ['uz'],
          ['ma'],
          ['co'],
          ['tl'],
          ['tz'],
          ['ar'],
          ['sa'],
          ['pk'],
          ['ye'],
          ['ae'],
          ['ke'],
          ['pe'],
          ['do'],
          ['ht'],
          ['pg'],
          ['ao'],
          ['kh'],
          ['vn'],
          ['mz'],
          ['cr'],
          ['bj'],
          ['ng'],
          ['ir'],
          ['sv'],
          ['sl'],
          ['gw'],
          ['hr'],
          ['bz'],
          ['za'],
          ['cf'],
          ['sd'],
          ['cd'],
          ['kw'],
          ['de'],
          ['be'],
          ['ie'],
          ['kp'],
          ['kr'],
          ['gy'],
          ['hn'],
          ['mm'],
          ['ga'],
          ['gq'],
          ['ni'],
          ['lv'],
          ['ug'],
          ['mw'],
          ['am'],
          ['sx'],
          ['tm'],
          ['zm'],
          ['nc'],
          ['mr'],
          ['dz'],
          ['lt'],
          ['et'],
          ['er'],
          ['gh'],
          ['si'],
          ['gt'],
          ['ba'],
          ['jo'],
          ['sy'],
          ['mc'],
          ['al'],
          ['uy'],
          ['cnm'],
          ['mn'],
          ['rw'],
          ['so'],
          ['bo'],
          ['cm'],
          ['cg'],
          ['eh'],
          ['rs'],
          ['me'],
          ['tg'],
          ['la'],
          ['af'],
          ['ua'],
          ['sk'],
          ['jk'],
          ['bg'],
          ['qa'],
          ['li'],
          ['at'],
          ['sz'],
          ['hu'],
          ['ro'],
          ['ne'],
          ['lu'],
          ['ad'],
          ['ci'],
          ['lr'],
          ['bn'],
          ['iq'],
          ['ge'],
          ['gm'],
          ['ch'],
          ['td'],
          ['kv'],
          ['lb'],
          ['dj'],
          ['bi'],
          ['sr'],
          ['il'],
          ['ml'],
          ['sn'],
          ['gn'],
          ['zw'],
          ['pl'],
          ['mk'],
          ['py'],
          ['by'],
          ['cz'],
          ['bf'],
          ['na'],
          ['ly'],
          ['tn'],
          ['bt'],
          ['md'],
          ['ss'],
          ['bw'],
          ['bs'],
          ['nz'],
          ['cu'],
          ['ec'],
          ['au'],
          ['ve'],
          ['sb'],
          ['mg'],
          ['is'],
          ['eg'],
          ['kg'],
          ['np'],
        ],
      } as Highcharts.SeriesMapOptions,
      {
        type: 'mappoint',
        name: 'Countries',
        color: '#eb6e1f',
        dataLabels: {
          enabled: false,
          format: '{point.name}',
        },
        data: [
          {
            name: 'Tunisia',
            color: '#00FF00',
            lat: 36.8065,
            lon: 10.1815,
            dataLabels: { className: 'Immeuble Integra, Centre Urbain Nord, 1082 Tunis, Tunisia' },
          },
          {
            name: 'France',
            lat: 48.8566,
            lon: 2.3522,
            dataLabels: { className: 'Immeuble Integra, Centre Urbain Nord, 1082 Tunis, Tunisia' },
          },
          {
            name: 'Morocco',
            lat: 33.5731,
            lon: -7.5898,
            dataLabels: { className: 'Immeuble Integra, Centre Urbain Nord, 1082 Tunis, Tunisia' },
          },
          {
            name: 'Egypt',
            lat: 30.0444,
            lon: 31.2357,
            dataLabels: { className: 'Immeuble Integra, Centre Urbain Nord, 1082 Tunis, Tunisia' },
          },
          {
            name: 'Algeria',
            lat: 36.7538,
            lon: 3.0588,
            dataLabels: { className: 'Immeuble Integra, Centre Urbain Nord, 1082 Tunis, Tunisia' },
          },
          {
            name: 'UK',
            lat: 51.5074,
            lon: 0.1278,
            dataLabels: { className: 'Immeuble Integra, Centre Urbain Nord, 1082 Tunis, Tunisia' },
          },
          {
            name: 'Nigeria',
            lat: 6.5244,
            lon: 3.3792,
            dataLabels: { className: 'Immeuble Integra, Centre Urbain Nord, 1082 Tunis, Tunisia' },
          },
          {
            name: 'Ivory Coast',
            lat: 5.36,
            lon: -4.0083,
            dataLabels: { className: 'Immeuble Integra, Centre Urbain Nord, 1082 Tunis, Tunisia' },
          },
          {
            name: 'Kenya',
            lat: 1.2921,
            lon: 36.8219,
            dataLabels: { className: 'Immeuble Integra, Centre Urbain Nord, 1082 Tunis, Tunisia' },
          },
        ],
      },
    ],
  };
  irrChart = {
    chart: {
      renderTo: 'Div1',
      height: 200,
      borderWidth: 0,
      marginBottom: 0,
      groupPadding: 0,
      pointPadding: 0.1,
    },
    title: {
      text: '',
    },
    xAxis: {
      type: 'datetime',
      dateTimeLabelFormats: {
        month: "%b '%y",
      },
    },
    yAxis: {
      type: 'value',
      min: 0,
      tickInterval: 1000,
      lineWidth: 1,
    },
    legend: {
      layout: 'vertical',
      backgroundColor: '#FFFFFF',
      floating: true,
      align: 'left',
      x: 100,
      verticalAlign: 'top',
      y: 70,
    },
    series: [
      {
        name: 'Net IRR',
        data: [],
      },
      {
        name: 'Gross IRR',
        data: [],
      },
    ],
  };
  multipleChart = {
    chart: {
      type: 'column',
      renderTo: 'Div2',
      height: 200,
    },
    title: {
      text: '',
    },
    xAxis: {
      type: 'datetime',
      dateTimeLabelFormats: {
        month: "%b '%y",
      },
    },
    yAxis: {
      type: 'value',
      min: 0,
      tickInterval: 2000000000,
      lineWidth: 1,
    },
    // legend: {
    //     layout: 'vertical',
    //     backgroundColor: '#FFFFFF',
    //     floating: true,
    //     align: 'left',
    //     x: 100,
    //     verticalAlign: 'top',
    //     y: 100
    // },
    credits: {
      enabled: false,
    },
    series: [
      {
        type: 'column',
        name: 'Gross Multiple',
        data: [],
      },
      {
        type: 'column',
        name: 'Total Invested Capital',
        data: [],
      },
      {
        type: 'spline',
        name: 'Total Value',
        data: [],
      },
    ],
  };
  netMultipleChart = {
    chart: {
      type: 'column',
      renderTo: 'Div2',
      height: 230,
    },
    title: {
      text: '',
    },
    xAxis: {
      categories: [],
      min: 0,
    },
    yAxis: {
      allowDecimals: false,
      min: 0,
      title: {
        text: '',
      },
      type: 'value',
      tickInterval: 30000000,
      lineWidth: 1,
    },
    legend: {
      layout: 'vertical',
      backgroundColor: '#FFFFFF',
      floating: true,
      align: 'right',
      x: 0,
      verticalAlign: 'top',
      y: 0,
    },
    plotOptions: {
      column: {
        stacking: 'normal',
      },
    },
    series: [
      {
        name: 'Paid-In',
        data: [],
        stack: 'one',
        color: '#33414E',
      },
      {
        name: 'Residual Value',
        data: [],
        stack: 'two',
      },
      {
        name: 'Distributed',
        data: [],
        stack: 'two',
        color: '#66CCCC',
      },
      {
        type: 'spline',
        name: 'TVPI',
        data: [],
        color: Highcharts.getOptions().colors[3],
        marker: {
          lineWidth: 2,
          lineColor: Highcharts.getOptions().colors[3],
        },
      },
    ],
  };
  firstCarousel: any[] = [];
  secondCarousel: any[] = [];
  thirdCarousel: any[] = [];
  fourthCarousel: any[] = [];

  constructor(private dashboardService?: DashboardService) {}

  ngOnInit(): void {
    this.getDashboardData();
  }

  getDashboardData() {
    this.dashboardService.getDashboardData().subscribe((res) => {
      this.dashboardData = res;

      let irrData: any[] = this.getHighchartsDates(this.dashboardData.dashboardChartDto.grossIrrHistory, 'gross irr');
      let grossIrrData: any[] = this.getHighchartsDates(this.dashboardData.dashboardChartDto.netIrrHistory, 'net irr');
      this.updateIRRChart(irrData, grossIrrData);

      let grossMultipleData: any[] = this.getHighchartsDates(
        this.dashboardData.dashboardChartDto.grossMultipleHistory,
        '',
      );
      let totalInvestedData: any[] = this.getHighchartsDates(
        this.dashboardData.dashboardChartDto.totalInvestedCapitalHistory,
        '',
      );
      let totalValue: any[] = this.getHighchartsDates(this.dashboardData.dashboardChartDto.totalValueHistory, '');
      this.updateMultipleChart(grossMultipleData, totalInvestedData, totalValue);

      let paidIn: any[] = this.getHighchartFund(this.dashboardData.dashboardChartDto.paidInHistory, '')[1];
      let residualValue: any[] = this.getHighchartFund(
        this.dashboardData.dashboardChartDto.residualValueHistory,
        '',
      )[1];
      let distributed: any[] = this.getHighchartFund(this.dashboardData.dashboardChartDto.distributedHistory, '')[1];
      let tvpi: any[] = this.getHighchartFund(this.dashboardData.dashboardChartDto.tvpiHistory, 'tvpi')[1];
      let funds: any[] = this.getHighchartFund(this.dashboardData.dashboardChartDto.paidInHistory, '')[0];
      this.updateNetMultipleChart(paidIn, residualValue, distributed, tvpi, funds);

      //first Carousel
      this.firstCarousel.push({ label: 'Paid In', value: Math.round(this.dashboardData.paidIn) });
      this.firstCarousel.push({ label: 'Distributed', value: Math.round(this.dashboardData.distributed) });
      this.firstCarousel.push({ label: 'Residual Value', value: Math.round(this.dashboardData.residualValue) });
      this.firstCarousel.push({ label: 'Dry Powder', value: Math.round(this.dashboardData.dryPowder) });
      this.firstCarousel.push({ label: 'Total Aum', value: Math.round(this.dashboardData.totalAum) });

      //second Carousel
      this.secondCarousel.push({
        label: 'Total Invested Capital',
        value: Math.round(this.dashboardData.totalInvestedCapital),
      });
      this.secondCarousel.push({ label: 'Cost Of Exited', value: Math.round(this.dashboardData.costExited) });
      this.secondCarousel.push({ label: 'Exit Proceeds', value: Math.round(this.dashboardData.exitProceeds) });
      this.secondCarousel.push({ label: 'Cost Of Unrealized', value: Math.round(this.dashboardData.costUnrealized) });
      this.secondCarousel.push({ label: 'FMV Unrealized', value: Math.round(this.dashboardData.fmvUnrealized) });
      this.secondCarousel.push({ label: 'Total Value', value: Math.round(this.dashboardData.totalValue) });

      //third Carousel
      this.thirdCarousel.push({ label: 'Number Of Investments', value: this.dashboardData.numberOfInvestments });
      this.thirdCarousel.push({ label: 'Number Of Exits', value: Math.round(this.dashboardData.numberOfExits) });
      this.thirdCarousel.push({
        label: 'Remaining Investments',
        value: Math.round(this.dashboardData.remainingInvestments),
      });

      //fourth carousel
      this.fourthCarousel.push({ label: 'Gross Multiple', value: Math.round(this.dashboardData.grossMultiple) });
      this.fourthCarousel.push({
        label: 'Gross Multiple On Exits',
        value: Math.round(this.dashboardData.grossMultipleOnExits),
      });
      this.fourthCarousel.push({ label: 'Gross IRR', value: Math.round(this.dashboardData.grossIrr) });
      this.fourthCarousel.push({ label: 'Gross IRR On Exits', value: Math.round(this.dashboardData.grossIrrOnExits) });
      this.fourthCarousel.push({ label: 'Net IRR', value: Math.round(this.dashboardData.netIrr) });
      this.fourthCarousel.push({ label: 'DPI', value: Math.round(this.dashboardData.dpi) });
      this.fourthCarousel.push({ label: 'RVPI', value: Math.round(this.dashboardData.rvpi) });
      this.fourthCarousel.push({ label: 'TVPI', value: Math.round(this.dashboardData.tvpi) });
    });
  }

  getHighchartsDates(obj, type: string): any {
    let data: any[] = [];
    let keys = Object.keys(obj).sort();
    for (let i = 0; i < keys.length; i++) {
      switch (type) {
        case 'gross irr': {
          data.push([parseInt(keys[i]), obj[keys[i]] + Math.pow(i, 2)]);
          break;
        }
        case 'net irr': {
          data.push([parseInt(keys[i]), obj[keys[i]] + Math.pow(i, 2.1)]);
          break;
        }
        default: {
          data.push([parseInt(keys[i]), obj[keys[i]]]);
          break;
        }
      }
    }
    return data;
  }

  getHighchartFund(obj, type) {
    let result = [];
    let categories = [];
    let values = [];
    let keys = Object.keys(obj).sort();
    for (let i = 0; i < keys.length; i++) {
      categories.push(keys[i]);

      type == 'tvpi'
        ? values.push(obj[keys[i]] + Math.floor(Math.random() * 40000000) + 20000000)
        : values.push(obj[keys[i]]);
    }
    result.push(categories, values);
    return result;
  }

  updateIRRChart(netIrrData: any, grossIrrData) {
    this.irrChart = {
      chart: {
        renderTo: 'Div1',
        height: 200,
        borderWidth: 0,
        marginBottom: 0,
        groupPadding: 0,
        pointPadding: 0.1,
      },
      title: {
        text: '',
      },
      xAxis: {
        type: 'datetime',
        dateTimeLabelFormats: {
          month: "%b '%y",
        },
      },
      yAxis: {
        type: 'value',
        min: 0,
        tickInterval: 1000,
        lineWidth: 1,
      },
      legend: {
        layout: 'vertical',
        backgroundColor: '#FFFFFF',
        floating: true,
        align: 'left',
        x: 100,
        verticalAlign: 'top',
        y: 70,
      },
      series: [
        {
          name: 'Gross IRR',
          data: grossIrrData,
        },
        {
          name: 'Net IRR',
          data: netIrrData,
        },
      ],
    };
  }

  updateMultipleChart(grossMultipleData, totalInvestedData, totalValue) {
    this.multipleChart = {
      chart: {
        type: 'column',
        renderTo: 'Div2',
        height: 200,
      },
      title: {
        text: '',
      },
      xAxis: {
        type: 'datetime',
        dateTimeLabelFormats: {
          month: "%b '%y",
        },
      },
      yAxis: {
        type: 'value',
        min: 0,
        tickInterval: 2000000000,
        lineWidth: 1,
      },
      // legend: {
      //     layout: 'vertical',
      //     backgroundColor: '#FFFFFF',
      //     floating: true,
      //     align: 'left',
      //     x: 100,
      //     verticalAlign: 'top',
      //     y: 100
      // },
      credits: {
        enabled: false,
      },
      series: [
        {
          type: 'column',
          name: 'Gross Multiple',
          data: grossMultipleData,
        },
        {
          type: 'column',
          name: 'Total Invested Capital',
          data: totalInvestedData,
        },
        {
          type: 'spline',
          name: 'Total Value',
          data: totalValue,
        },
      ],
    };
  }

  updateNetMultipleChart(paidIn, residualValue, distributed, tvpi, funds) {
    this.netMultipleChart = {
      chart: {
        type: 'column',
        renderTo: 'Div2',
        height: 230,
      },
      title: {
        text: '',
      },
      xAxis: {
        categories: [],
        min: 0,
      },
      yAxis: {
        allowDecimals: false,
        min: 0,
        title: {
          text: '',
        },
        type: 'value',
        tickInterval: 30000000,
        lineWidth: 1,
      },
      legend: {
        layout: 'vertical',
        backgroundColor: '#FFFFFF',
        floating: true,
        align: 'right',
        x: 0,
        verticalAlign: 'top',
        y: 0,
      },
      plotOptions: {
        column: {
          stacking: 'normal',
        },
      },
      series: [
        {
          name: 'Paid-In',
          data: paidIn,
          stack: 'one',
          color: '#33414E',
        },
        {
          name: 'Residual Value',
          data: residualValue,
          stack: 'two',
        },
        {
          name: 'Distributed',
          data: distributed,
          stack: 'two',
          color: '#66CCCC',
        },
        {
          type: 'spline',
          name: 'TVPI',
          data: tvpi,
          color: Highcharts.getOptions().colors[3],
          marker: {
            lineWidth: 2,
            lineColor: Highcharts.getOptions().colors[3],
          },
        },
      ],
    };
  }
}
