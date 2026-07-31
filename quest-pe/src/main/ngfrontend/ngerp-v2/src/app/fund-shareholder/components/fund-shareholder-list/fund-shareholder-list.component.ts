import { Component, ElementRef, Input, OnInit, Renderer2, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import { FundShareholding } from '../../models/fund-shareholding';
import { FundShareholderService } from 'src/app/fund-shareholder/services/fund-shareholder.service';
import { NotificationStatusEnum, TableFilterConfig } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AddFundShareholderComponent } from '../add-fund-shareholder/add-fund-shareholder.component';
import { isNil, isUndefined } from 'lodash';
import { ConfirmationDialogService, INTRO_CONFIG_FUND, WindowConfigService, WindowService } from 'window-lib';
import { TotalIndicators } from '../../models/total-indicators';
import { AuditComponent } from 'utils-lib';
import { PageRequest } from '../../../utils/models/page-request';
import { TableParameters } from '../../../utils/models/table-parameters';
import { ADD_FEES_CONFIG } from '../../../fees/fees-config';
import { FUND_SHAREHOLDER_FILTER_FIELDS } from '../../fund-sharholder-config';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import * as Highcharts from 'highcharts';
import { Chart } from 'highcharts';
import { noop, Observable } from 'rxjs';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { GlobalDeleteService } from '../../../utils/services/global-delete.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-fund-shareholder-list',
  templateUrl: './fund-shareholder-list.component.html',
  styleUrls: ['./fund-shareholder-list.component.css'],
  providers: [],
})
export class FundShareholderListComponent extends AuditComponent implements OnInit {
  @Input() displayInFundOverview: boolean = false;
  @Input() fund: any;
  @Input() hasUpdateAccess: boolean = false;
  @ViewChild('ShareholdersTable', { static: true }) table: Table;

  shareholders: FundShareholding[] = [];
  tableParameters: TableParameters;

  filterDate: Date;
  totalIndicators: TotalIndicators;

  filterConfig: TableFilterConfig;
  translateData: any;
  updateFromInput: boolean = false;
  chartInstance: Highcharts.Chart;
  Highcharts: typeof Highcharts = Highcharts;
  chartConstructor: string = 'chart';
  chartOptions = {
    chart: {
      plotBackgroundColor: null,
      plotBorderWidth: null,
      plotShadow: false,
      type: 'pie',
    },
    title: {
      text: 'Fund Shareholders Commitment',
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
        innerSize: '50%',
        allowPointSelect: true,
        cursor: 'pointer',
        dataLabels: {
          enabled: true,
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
  constructor(
    private shareholderService: FundShareholderService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    public featureToggleService: FeatureToggleService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedService: SharedAuditService,
    public globalDeleteService: GlobalDeleteService,
    private translate: TranslateService,
  ) {
    super(sharedService);
    this.shareholders;
    this.filterDate = new Date();
    this.totalIndicators = new TotalIndicators();
    this.tableParameters = new TableParameters(20);
    this.filterConfig = new TableFilterConfig();
    this.initializeChart();
  }

  ngOnInit() {
    console.log(this.displayInFundOverview);
    this.getShareholders();
    this.filterConfig.setConfig(this.table, this.shareholders, FUND_SHAREHOLDER_FILTER_FIELDS);
    this.globalDeleteService.getUpdateNotification().subscribe((res) => this.getShareholders());
    this.translate.get('FUND').subscribe((data) => {
      this.translateData = data;
    });
  }

  getShareholders() {
    this.shareholders = [];
    this.getShareholdersPage(
      this.fund.id,
      this.data?.revisionId,
      this.filterDate,
      new PageRequest(1, this.tableParameters.rows),
    ).subscribe((res: { results: any[] }) => {
      this.tableParameters.totalRecords = res['results'].length;
      this.setPage(res['results']);
      this.shareholders.forEach((shareholder) => {
        shareholder.investorGroup = shareholder.investorEntity.name;
      });
      this.shareholders.sort((a, b) => a.investorGroup.localeCompare(b.investorGroup));
      this.table.value = this.shareholders;
      this.table.totalRecords = this.tableParameters.totalRecords;
      this.calculateTotals(res['results']);
      // for (var i = this.shareholders.length; i <  this.tableParameters.totalRecords; i++) {
      //   this.shareholders.push(new FundShareholding());
      // }
      this.getPieChartData(this.fund.id, this.data.revisionId).subscribe((data: any[]) => {
        const map = new Map();
        data.map((shareholderCommitment) => {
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
        this.initializeChart();
        this.chartOptions.series[0].data = [];
        map.forEach((v) => {
          this.chartOptions.series[0].data.push({ name: v.name, y: v.y });
        });
        this.updateFromInput = true;
      });
    });
  }
  setPage(data: any) {
    let index: number = 0;
    data.map((entry) => {
      this.shareholders[index] = entry;

      index++;
    });
  }
  getShareholdersPage(id: number, revisionId: number, date: Date, page: PageRequest): Observable<any> {
    if (isNil(revisionId)) {
      return this.shareholderService.getShareholdersPage(
        id,
        this.investorName,
        this.filterDate,
        new PageRequest(1, this.tableParameters.rows),
      );
    }
    return this.shareholderService.getShareholdersPageAtSpecificRevision(
      id,
      revisionId,
      this.filterDate,
      new PageRequest(1, this.tableParameters.rows),
    );
  }
  getPieChartData(id: number, revisionId: number): Observable<any> {
    if (isNil(revisionId)) {
      return this.shareholderService.getPieChartDataByInvestorName(this.fund.id, this.investorName, this.filterDate);
    }
    return this.shareholderService.getPieChartDataByInvestorNameAtSpecificRevision(
      this.fund.id,
      this.investorName,
      revisionId,
      this.filterDate,
    );
  }

  calculateTotals(data: FundShareholding[]) {
    const investorGroupsSet = new Set<string>();
    this.totalIndicators = new TotalIndicators();
    data.map((shareholder) => {
      this.totalIndicators.investorTotalCommitment += shareholder.commitment;
      if (!investorGroupsSet.has(shareholder.investorEntity.name)) {
        this.totalIndicators.totalCommitment += shareholder.stats.totalCommitment;
        this.totalIndicators.totalDistributed += shareholder.stats.distributed;
        this.totalIndicators.totalDPI += shareholder.stats.dpi;
        this.totalIndicators.totalPaidIn += shareholder.stats.paidIn;
        this.totalIndicators.totalResidualValue += shareholder.stats.residualValue;
        this.totalIndicators.totalRVPI += shareholder.stats.rvpi;
        this.totalIndicators.totalTVPI += shareholder.stats.tvpi;
      }
      investorGroupsSet.add(shareholder.investorEntity.name);
    });
  }

  addShareholder() {
    this.editShareholder();
  }

  editShareholder(entity?: FundShareholding) {
    let data = { fund: this.fund, shareholder: entity };
    let title = this.translateData.ADD_SHAREHOLDING;
    let windowConf = { ...ADD_FEES_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUND.addShareholder;
    this.windowService
      .openWindowDeprecated(AddFundShareholderComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((addShareholderWindow) => {
        addShareholderWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Shareholder saved',
            'Success',
          );
          this.getShareholders();
        });
      });
  }

  deleteShareholder(shareholder: FundShareholding) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this Shareholder ?')
      .subscribe(() => {
        this.shareholderService.deleteShareholder(shareholder.id).subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Shareholder deleted',
            'Success',
          );
          this.getShareholders();
        });
      });
  }

  filterShareholders() {
    this.getShareholders();
  }

  setChartInstance(chartInstance: Chart) {
    this.chartInstance = chartInstance;
    this.chartInstance.reflow();
  }

  editDblClickEventHandler(entity: FundShareholding) {
    this.hasUpdateOperationAccess() ? this.editShareholder(entity) : noop();
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  viewFundShareholdingHistory(shareholder) {
    let title = 'Revisions';
    var data = { entity: shareholder, entityName: 'FundShareholding' };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  initializeChart() {
    this.chartOptions = {
      chart: {
        plotBackgroundColor: null,
        plotBorderWidth: null,
        plotShadow: false,
        type: 'pie',
      },
      title: {
        text: 'Fund Shareholders Commitment',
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
          innerSize: '50%',
          allowPointSelect: true,
          cursor: 'pointer',
          dataLabels: {
            enabled: true,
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
  }
  calculateRowspan(investorGroup: string): number {
    // Logic to calculate rowspan based on the number of rows in the group
    const rowCount = this.shareholders.filter((shareholder) => shareholder.investorGroup === investorGroup).length;
    return rowCount > 1 ? rowCount : null;
  }
  isFirstOccurrence(investorGroup: string, rowIndex: number): boolean {
    return this.shareholders.findIndex((sh) => sh.investorGroup === investorGroup) === rowIndex;
  }
  get typeColumnVisibile() {
    return this.featureToggleService.isVisible('FUND.SHAREHOLDER.TYPE');
  }
}
