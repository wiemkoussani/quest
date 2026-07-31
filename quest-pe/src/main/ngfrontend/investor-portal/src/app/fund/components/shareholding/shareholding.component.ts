import { Component, OnInit, ViewChild, Output, EventEmitter } from '@angular/core';
import { FundShareHolding } from '../../models/FundShareHolding';
import * as Highcharts from 'highcharts';
import { saveAs } from 'file-saver';
import { ShareholdingService } from '../../services/shareholding.service';
import { SortEvent, SelectItem } from 'primeng/api';
import { noop } from 'rxjs';
import { Window } from '../../../shared/components/window/component/window';
import { isNil } from 'lodash';
import { SHAREHOLDING_TABLE_ROWS, SHAREHOLDING_PIECHART } from '../../fund-config';
import { Table } from 'primeng/table';

@Component({
  selector: 'app-shareholding',
  templateUrl: './shareholding.component.html',
  styleUrls: ['./shareholding.component.css'],
})
export class ShareholdingComponent extends Window implements OnInit {
  @ViewChild('dt', { static: true }) table: Table;

  cols: any[];
  chartData: any[] = [];
  Highcharts = Highcharts;
  PieChart: any;
  shareholdingList: FundShareHolding[] = [];
  nbOfRows: number = 20;
  totalRecords: number;
  rowsOptions: SelectItem[];
  searchTerm: string = '';

  constructor(private shareholdingService: ShareholdingService) {
    super();
    this.rowsOptions = SHAREHOLDING_TABLE_ROWS;
    this.PieChart = SHAREHOLDING_PIECHART(this.chartData, 'Fund Shareholding');
  }

  ngOnInit() {
    this.cols = [
      { field: 'InvestorName', header: 'InvestorName' },
      { field: 'Date', header: 'Date' },
      { field: 'ClosingType', header: 'Closing Type' },
      { field: 'TotalCommitment', header: 'Comm.(FCY)' },
      { field: 'CommitmentPercent', header: 'Comm. %' },
      { field: 'PaidIn', header: 'Paid in (FCY)' },
      { field: 'Distributed', header: 'Distributed (FCy)' },
      { field: 'ResidualValue', header: 'Residual value' },
      { field: 'DPI', header: 'DPI' },
      { field: 'RVPI', header: 'RVPI' },
      { field: 'TVPI', header: 'TVPI' },
    ];
    this.getFundShareholdingByFundId();
  }

  onPageSizeChange(event) {
    this.nbOfRows = event.value == 'ALL' ? this.totalRecords : event.value;
    this.table.first = 0;
    this.getFundShareholdingByFundId();
  }

  getFundShareholdingByFundId(page?: number) {
    this.shareholdingList = [];
    this.totalRecords = 0;
    this.table.first = 0;
    this.shareholdingService
      .getFundShareholdingByFundId(this.data.fundId, !isNil(page) ? page : 1, this.nbOfRows)
      .subscribe((res) => {
        this.totalRecords = res['count'];
        this.setPage(res['results'], !isNil(page) ? page : 1);
        this.getFundShareholdingChartByFundId(res['results']);
      });
  }

  onPageChange(event) {
    this.shareholdingService
      .getFundShareholdingByFundId(this.data.fundId, event.first / this.nbOfRows + 1, this.nbOfRows)
      .subscribe((res) => {
        this.totalRecords = res['count'];
        this.setPage(res['results'], event.first / this.nbOfRows + 1);
        this.getFundShareholdingChartByFundId(res['results']);
      });
  }

  getFundShareholdingChartByFundId(data) {
    this.chartData = [];
    data.map((shareholder) => {
      if (shareholder.stats.commitmentPortion !== 0) {
        this.chartData.push({
          name: shareholder.investor?.shortName,
          y: shareholder.stats.totalCommitment,
        });
      }
    });
    this.updateChartSeries();
  }

  setPage(data, page) {
    let index: number = (page - 1) * this.nbOfRows;
    if (this.shareholdingList[index] == undefined) {
      data.map((shrholder) => {
        let convertedShareholding: FundShareHolding = new FundShareHolding();
        convertedShareholding = convertedShareholding.convertShareholdingDTO(shrholder);
        this.shareholdingList[index] = convertedShareholding;
        index++;
      });
    }
  }

  updateChartSeries() {
    this.PieChart = SHAREHOLDING_PIECHART(this.chartData, 'Fund Shareholding');
  }

  customExport() {
    this.shareholdingService.exportFundShareholdingsByFund(this.data.fundId, this.searchTerm).subscribe((res) => {
      this.shareholdingService.downloadFile(res['id']).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, 'FundShareholdings.csv');
      });
    });
  }

  customSort(event: SortEvent) {
    event.data.sort((data1, data2) => {
      let firstVal = data1[event.field];
      let secondVal = data2[event.field];
      let result = null;
      if (firstVal == null && secondVal != null) result = -1;
      else if (firstVal != null && secondVal == null) result = 1;
      else if (firstVal == null && secondVal == null) result = 0;
      else if (typeof firstVal === 'string' && typeof secondVal === 'string')
        result = this.compareValuesBasedOnField(firstVal, secondVal, event.field);

      return event.order * result;
    });
  }

  compareValuesBasedOnField(firstValue: string, secondValue: string, field: string) {
    let result: number;
    if (field == 'InvestorName' || field == 'ClosingType') {
      result = firstValue.localeCompare(secondValue);
    } else if (field.includes('Date')) {
      let firstDate: Date = new Date(
        `20${firstValue.substring(firstValue.lastIndexOf('/') + 1, firstValue.length)}-${firstValue.substr(
          3,
          2,
        )}-${firstValue.substr(0, 2)}`,
      );
      let secondDate: Date = new Date(
        `20${secondValue.substring(secondValue.lastIndexOf('/') + 1, secondValue.length)}-${secondValue.substr(
          3,
          2,
        )}-${secondValue.substr(0, 2)}`,
      );
      result = firstDate > secondDate ? 1 : firstDate < secondDate ? -1 : 0;
    } else if (field == 'CommitmentPercent') {
      let firstNumber = +firstValue.replace('%', '');
      let secondNumber = +secondValue.replace('%', '');
      result = firstNumber > secondNumber ? 1 : firstNumber < secondNumber ? -1 : 0;
    } else {
      let firstCoeff: number = 1;
      let secondCoeff: number = 1;
      firstValue.indexOf('m') != -1
        ? (firstCoeff = Math.pow(10, 6))
        : firstValue.indexOf('k') != -1
        ? (firstCoeff = Math.pow(10, 3))
        : noop();
      secondValue.indexOf('m') != -1
        ? (secondCoeff = Math.pow(10, 6))
        : secondValue.indexOf('k') != -1
        ? (secondCoeff = Math.pow(10, 3))
        : noop();
      let firstNumber = +firstValue.replace(/[a-zA-Z]/g, '') * firstCoeff;
      let secondNumber = +secondValue.replace(/[a-zA-Z]/g, '') * secondCoeff;
      result = firstNumber > secondNumber ? 1 : firstNumber < secondNumber ? -1 : 0;
    }
    return result;
  }
  getSearchTerm(event: any) {
    console.log(event);
    this.searchTerm = event;
  }
}
