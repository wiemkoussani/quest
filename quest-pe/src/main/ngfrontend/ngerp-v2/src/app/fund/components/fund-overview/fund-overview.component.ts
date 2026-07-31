import { Component, EventEmitter, Inject, Input, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { DocumentInfo, Fund } from 'models-lib';
import { FundProfileService } from '../../services/fund-profile.service';
import { isNil, isUndefined } from 'lodash';
import { SearchService } from '../../../utils/services/search.service';
import { Observable } from 'rxjs';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { ValuationService } from '../../../valuation/services/valuation.service';
import { ValuationDTO } from '../../../valuation/models/valuation-dto';
import { Chart } from 'highcharts';
import { FundShareholderService } from '../../../fund-shareholder/services/fund-shareholder.service';
import { TreeNode } from 'primeng/api';
import { DashboardService } from '../../../investors/services/dashboard.service';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import * as Highcharts from 'highcharts';
import { UploadService } from '../../../utils/services/upload.service';
import { ALLOCATION_PIE_CHART_TOKEN } from '../../models/injection-token';
import { AllocationPieChart } from '../../models/allocation-pie-chart.interface';

@Component({
  selector: 'app-fund-overview',
  templateUrl: './fund-overview.component.html',
  styleUrls: ['./fund-overview.component.css'],
})
export class FundOverviewComponent extends AuditComponent implements OnInit {
  @ViewChild('allocationPieChart', { read: ViewContainerRef, static: true }) allocationPieChartRef: ViewContainerRef;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  fund: Fund = new Fund();
  valuations: ValuationDTO[] = [];
  currentValuation: ValuationDTO = new ValuationDTO();
  chartInstance: Highcharts.Chart;
  Highcharts: typeof Highcharts = Highcharts;
  chartConstructor: string = 'chart';
  chartShareHoldersOptions = {
    chart: {
      plotBackgroundColor: null,
      plotBorderWidth: null,
      plotShadow: false,
      type: 'pie',
      width: 320,
      height: 230,
    },
    title: {
      text: null,
    },
    legend: {
      itemWidth: 110,
      width: 350,
      layout: 'horizontal',
      maxHeight: 60,
      align: 'left',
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
          fontSize: '10px',
        },
      },
      itemStyle: {
        color: '#000000',
        fontWeight: 'bold',
        textOverflow: 'ellipsis',
        width: '90px',
        fontSize: '10px',
      },
    },
    tooltip: {
      pointFormat: '{series.name}: <b>{point.y:.1f}%</b>',
    },
    accessibility: {
      point: {
        valueSuffix: '%',
      },
    },
    plotOptions: {
      pie: {
        innerSize: '50%', // This creates the donut shape
        allowPointSelect: true,
        cursor: 'pointer',
        dataLabels: {
          enabled: false,
        },
        showInLegend: true,
      },
    },
    series: [
      {
        name: 'Commitment',
        dataLabels: {
          formatter() {
            return this.y > 10 ? this.point.name : null;
          },
          color: '#ffffff',
          distance: -77,
        },
        colorByPoint: true,
        data: [],
      },
    ],
  };
  investorName: string;
  filterDate: Date;
  updateFromInput: boolean = false;
  currentColorIndex: number = 0;

  ///indicators///
  lineChartOptions: any = {
    chart: {
      height: 250,
      width: 500,
    },
    title: {
      text: null,
    },
    yAxis: {
      title: {
        text: null,
      },
    },
    xAxis: {
      accessibility: {
        rangeDescription: 'Range: 2010 to 2022',
      },
      type: 'datetime',
      labels: {
        format: '{value:%d/%m/%Y}',
      },
    },
    tooltip: {
      pointFormat: '{series.name}: <b>{point.y}</b>',
    },
    legend: {
      itemWidth: 100,
      layout: 'horizontal',
      maxHeight: 40,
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
          fontSize: '12px',
        },
      },
      itemStyle: {
        color: '#000000',
        fontWeight: 'bold',
        textOverflow: 'ellipsis',
        maxWidth: '100px',
      },
    },
    plotOptions: {
      series: {
        label: {
          connectorAllowed: false,
        },
        // pointStart: 2010
      },
    },
    series: [
      {
        name: 'dpi',
        data: [],
      },
      {
        name: 'tvpi',
        data: [],
      },
      {
        name: 'rvpi',
        data: [],
      },
      {
        name: 'netIrr',
        data: [],
      },
      {
        name: 'grossIrr',
        data: [],
      },
    ],
    responsive: {
      rules: [
        {
          condition: {
            maxWidth: 500,
          },
          chartOptions: {
            legend: {
              layout: 'horizontal',
              align: 'center',
              verticalAlign: 'bottom',
            },
          },
        },
      ],
    },
  };
  selectedMetricValue: any[] = [];
  metricSelect: any[] = [];
  emptyCurrentValuation = true;
  colors: string[] = [
    '#4899c7',
    '#5a6f5e',
    '#7192ab',
    '#424146',
    '#7f8b4b',
    '#8a8f92',
    '#ebcd91',
    '#de9c2b',
    '#b13363',
    '#5cbdaa',
    '#bfe287',
    '#52b6c4',
    '#85a1ee',
    '#d3cec8',
    '#beac9e',
  ];

  /*Allocation*/
  selectedAllocationChart = 'sector';
  sectorCountryOptions = [
    { label: 'Sector', value: 'sector' },
    { label: 'Country', value: 'country' },
  ];
  allocationData: any[] = [];

  legendPosition = {
    itemWidth: 130,
    width: 300,
    layout: 'horizontal',
    maxHeight: 60,
    align: 'left',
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
        fontSize: '10px',
      },
    },
    itemStyle: {
      color: '#000000',
      fontWeight: 'bold',
      textOverflow: 'ellipsis',
      width: '110px',
      fontSize: '10px',
    },
  };
  isEmptyAllocation: boolean = false;
  isLoaded: boolean = false;
  fundLogoPicture: string | ArrayBuffer;
  isImageLoading: boolean;
  constructor(
    @Inject(ALLOCATION_PIE_CHART_TOKEN) public allocationPieChartComponent: any,
    private fundProfileService: FundProfileService,
    public searchService: SearchService,
    public featureToggleService: FeatureToggleService,
    private notificationService: NotificationService,
    private sharedAuditService: SharedAuditService,
    private valuationService: ValuationService,
    private shareholderService: FundShareholderService,
    private dashboardService: DashboardService,
    private moduleLoadService: ModuleLoadService,
    private uploadService: UploadService,
  ) {
    super(sharedAuditService);

    this.filterDate = new Date();
  }

  async ngOnInit() {
    this.getFund();
    this.getShareholders();
    await this.getAllValuations(this.getFundId());
    this.getCurrentValuation();
    this.SetIndicatorsMAp();
    await this.initializeAllocationChart();
  }

  async getFund() {
    if (!isNil(this.data) && !isNil(this.data.fund)) {
      await this.getFundFromSource(this.data.fund.id, this.data.revisionId)
        .toPromise()
        .then((res) => {
          this.fund = { ...res };
          if (this.fund.fundLogo != null) {
            this.getImageFromService(this.fund.fundLogo.id);
          }
          if (!isNil(this.fund.fundOwners))
            this.fund.fundOwners.forEach((fundOwner) => {
              fundOwner.name = `${fundOwner.firstName} ${fundOwner.lastName}`;
            });
        });
    } else {
      this.fund.fundOwners = [{ ...this.notificationService.user }];
      if (!isNil(this.fund.fundOwners))
        this.fund.fundOwners.forEach((fundOwner) => {
          fundOwner.name = `${fundOwner.firstName} ${fundOwner.lastName}`;
        });
    }
  }

  getFundFromSource(id: number, revisionId: number): Observable<any> {
    if (isNil(revisionId)) {
      return this.fundProfileService.getFund(id);
    }
    return this.fundProfileService.getFundAtSpecificRevision(id, revisionId);
  }
  getFundId(): number | null {
    if (this.data != null && this.data.fund != null) {
      return this.data.fund.id;
    }
    return null;
  }
  isEmptyFundText(text: any) {
    let result = false;
    if (text == '' || text == (null || undefined)) {
      result = true;
    }
    return result;
  }

  async getAllValuations(id: number) {
    const res = await this.valuationService.getAllValuationsByfund(id).toPromise();
    if (res && res.results) {
      res.results.forEach((val) => {
        let entry: ValuationDTO = new ValuationDTO();
        entry.convertToDto(val);
        this.valuations.push(entry);
      });
    }
  }

  getCurrentValuation(): void {
    if (this.valuations.length != 0) {
      this.currentValuation = this.valuations.reduce((latest, current) => {
        return new Date(latest.calculationDate) > new Date(current.calculationDate) ? latest : current;
      });
      this.emptyCurrentValuation = false;
    }
  }

  setChartInstance(chartInstance: Chart) {
    this.chartInstance = chartInstance;
    if (this.chartInstance != null) this.chartInstance.reflow();
  }

  getShareholders() {
    this.getShareHoldersPieChartData(this.getFundId(), this.data.revisionId).subscribe((data: any[]) => {
      const map = new Map();
      data.forEach((shareholderCommitment) => {
        if (isUndefined(map.get(shareholderCommitment.shortName))) {
          map.set(shareholderCommitment.shortName, {
            name: shareholderCommitment.shortName,
            y: shareholderCommitment.commitmentPortion * 100,
          });
        } else {
          const shareholder = map.get(shareholderCommitment.shortName);
          shareholder.y += shareholderCommitment.commitmentPortion * 100;
        }
      });
      this.chartShareHoldersOptions.series[0].data = this.setSortedShareholders(map).map((v) => ({
        name: v.name,
        y: v.y,
      }));
      this.updateFromInput = true;
    });
  }

  setSortedShareholders(map: Map<any, any>) {
    const sortedShareholders = Array.from(map.values()).sort((a, b) => b.y - a.y);
    const topShareholders = sortedShareholders.slice(0, 3);
    const others = sortedShareholders.slice(3).reduce(
      (acc, shareholder) => {
        acc.y += shareholder.y;
        return acc;
      },
      { name: 'Others', y: 0 },
    );
    if (others.y > 0) {
      topShareholders.push(others);
    }
    return topShareholders;
  }
  getShareHoldersPieChartData(id: number, revisionId: number): Observable<any> {
    if (isNil(revisionId)) {
      return this.shareholderService.getPieChartDataByInvestorName(id, this.investorName, this.filterDate);
    }
    return this.shareholderService.getPieChartDataByInvestorNameAtSpecificRevision(
      id,
      this.investorName,
      revisionId,
      this.filterDate,
    );
  }

  filterShareholders() {
    this.getShareholders();
  }
  setMetricsSelect() {
    this.lineChartOptions.series.forEach((elt) => this.metricSelect.push({ label: elt.name }));
  }
  SetIndicatorsMAp() {
    let labels = [];
    console.log('valuations date', this.valuations);
    this.valuations.forEach((valuation) => {
      if (valuation.calculationDate != null) {
        const date = valuation.calculationDate;
        labels.push(date);
      }
    });
    labels.sort((a, b) => a - b);
    this.lineChartOptions.plotOptions.series.pointStart = +labels[0];

    labels.forEach((date) => {
      this.lineChartOptions.series
        .find((serie) => serie.name === 'dpi')
        .data.push([
          Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()),
          this.valuations.find((value) => value.calculationDate == date).dpi,
        ]);
      this.lineChartOptions.series
        .find((serie) => serie.name === 'tvpi')
        .data.push([
          Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()),
          this.valuations.find((value) => value.calculationDate == date).tvpi,
        ]);
      this.lineChartOptions.series
        .find((serie) => serie.name === 'rvpi')
        .data.push([
          Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()),
          this.valuations.find((value) => value.calculationDate == date).rvpi,
        ]);
      this.lineChartOptions.series
        .find((serie) => serie.name === 'netIrr')
        .data.push([
          Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()),
          this.valuations.find((value) => value.calculationDate == date).netIrr,
        ]);
      this.lineChartOptions.series
        .find((serie) => serie.name === 'grossIrr')
        .data.push([
          Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()),
          this.valuations.find((value) => value.calculationDate == date).grossIrr,
        ]);
    });
    this.lineChartOptions = { ...this.lineChartOptions };
    this.setMetricsSelect();
    this.initSelectedMetricValue();
    this.addColorsToFundPerformanceChart();
  }
  onNodeSelect(event: { originalEvent: MouseEvent; node: TreeNode }) {
    this.updateSelectedMetricValues(event);
    this.addToLineChart();
  }

  onNodeUnselect(event: { originalEvent: MouseEvent; node: TreeNode }) {
    this.updateSelectedMetricValues(event);
    this.removeFromLineChart();
  }

  initSelectedMetricValue() {
    this.metricSelect.forEach((elt) => {
      this.selectedMetricValue.push(elt);
    });
  }

  addToLineChart() {
    this.lineChartOptions.series.forEach((serie: any) => {
      if (this.selectedMetricValue.findIndex((metric) => metric.label === serie.name) != -1) {
        serie.showInLegend = true;
        serie.visible = true;
      }
    });
    this.lineChartOptions = { ...this.lineChartOptions };
    console.log('selected charts', this.lineChartOptions);
  }

  removeFromLineChart() {
    this.lineChartOptions.series.forEach((serie: any) => {
      if (this.selectedMetricValue.findIndex((metric) => metric.label === serie.name) == -1) {
        serie.showInLegend = false;
        serie.visible = false;
      }
    });
    this.lineChartOptions = { ...this.lineChartOptions };
    console.log('selected charts', this.lineChartOptions);
  }

  getColor(): string {
    console.log(this.currentColorIndex);
    const color = this.colors[this.currentColorIndex];
    this.currentColorIndex = (this.currentColorIndex + 1) % this.colors.length;
    return color;
  }

  addColorsToFundPerformanceChart() {
    this.lineChartOptions.series.map((elt) => {
      elt.color = this.getColor();
    });
  }

  updateSelectedAllocationChart() {
    this.isLoaded = false;
    if (this.selectedAllocationChart == 'sector') {
      this.allocationPieChartRef.clear();
      this.dashboardService.getSectorPercentageByFundId(this.getFundId()).subscribe((res) => {
        this.allocationData = res;
        this.isEmptyAllocation = this.allocationData.length == 0;
        this.isLoaded = true;
        this.injectAllocationPieChart();
      });
    }
    if (this.selectedAllocationChart == 'country') {
      this.allocationPieChartRef.clear();
      this.dashboardService.getAllCountryPercentageByFund(this.getFundId()).subscribe((res) => {
        this.allocationData = res;
        this.isEmptyAllocation = this.allocationData.length == 0;
        this.isLoaded = true;
        this.injectAllocationPieChart();
      });
    }
  }
  injectAllocationPieChart() {
    if (!this.isEmptyAllocation) {
      this.moduleLoadService.loadModule(this.allocationPieChartComponent).then(() => {
        const factory = this.moduleLoadService.cfr.resolveComponentFactory(this.allocationPieChartComponent);
        const component = factory.create(this.allocationPieChartRef.parentInjector);

        // Cast the instance to the correct type
        const pieChartInstance = component.instance as AllocationPieChart;
        pieChartInstance.data = this.allocationData;
        pieChartInstance.type = this.selectedAllocationChart;
        pieChartInstance.width = 300;
        pieChartInstance.height = 200;
        pieChartInstance.legendPosition = this.legendPosition;
        this.allocationPieChartRef.insert(component.hostView);
      });
    }
  }
  async initializeAllocationChart() {
    this.allocationPieChartRef.clear();
    this.isLoaded = false;
    this.dashboardService.getSectorPercentageByFundId(this.getFundId()).subscribe((res) => {
      this.allocationData = res;
      this.isEmptyAllocation = this.allocationData.length == 0;
      this.isLoaded = true;
      this.injectAllocationPieChart();
    });
  }

  getImageFromService(imgId: number) {
    if (imgId != null) {
      this.isImageLoading = true;
      this.uploadService.downloadFile(imgId).subscribe(
        (data) => {
          this.createImageFromBlob(data);
          this.isImageLoading = false;
        },
        (error) => {
          this.isImageLoading = false;
        },
      );
    }
  }
  createImageFromBlob(image: Blob) {
    let reader = new FileReader();
    reader.addEventListener(
      'load',
      () => {
        this.fundLogoPicture = reader.result;
      },
      false,
    );

    if (image) {
      reader.readAsDataURL(image);
    }
  }

  stripHtml(html: string): string {
    const tempElement = document.createElement('div');
    tempElement.innerHTML = html;
    return tempElement.textContent || tempElement.innerText || '';
  }
  updateSelectedMetricValues(value){
    let n = value.node;
    let index = this.selectedMetricValue.findIndex(node => node.label == n.label);
    if(index>=0){
      this.selectedMetricValue.splice(index,1);
      this.selectedMetricValue = [...this.selectedMetricValue]
    }else{
      this.selectedMetricValue = [...this.selectedMetricValue,n]
    }
  }
}
