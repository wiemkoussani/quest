import { Component, OnInit, ViewChild } from '@angular/core';
import * as Highcharts from 'highcharts';
import { CapitalCallAndDistribution } from '../../models/CapitalCallAndDistribution';
import { CAPITAL_CALL_TABLE_ROWS, CAPITAL_CALL_DISTRIBUTION_BARCHART } from '../../fund-config';
import { CapitalCallsFilter } from '../../models/capital-calls-dist-filter';
import { CapcallanddestributionsService } from '../../services/capcallanddestributions.service';
import { isNil } from 'lodash';
import { Table } from 'primeng/table';
import { saveAs } from 'file-saver';
import { noop } from 'rxjs';
import { SelectItem } from 'primeng/api';
import { Window } from '../../../shared/components/window/component/window';
import { CapitalCallDistChartData } from '../../models/capital-call-dist-chart-data';
import { Dropdown } from 'primeng/dropdown';

@Component({
  selector: 'app-capitalcalls',
  templateUrl: './capitalcalls.component.html',
  styleUrls: ['./capitalcalls.component.css'],
})
export class CapitalcallsComponent extends Window implements OnInit {
  @ViewChild('dt', { static: true }) table: Table;
  @ViewChild('rowsDropdown', { static: true }) dropdown: Dropdown;

  capitalCallList: CapitalCallAndDistribution[] = [];
  cols: any[];
  totalRecords = 0;
  Highcharts = Highcharts;
  barchart: any;
  filterOn: boolean = false;
  filter: CapitalCallsFilter = new CapitalCallsFilter();
  lastFilterConfig: CapitalCallsFilter = new CapitalCallsFilter();
  cashflowTypes: any[] = [];
  suggestedTypes: any[];
  suggestedInvestors: any[];
  filteredDataMode: boolean = false;
  nbOfRows: number = 30;
  rowsOptions: SelectItem[];
  chartData: CapitalCallDistChartData = new CapitalCallDistChartData();
  searchTerm: string = '';
  constructor(private capitalCallsAndDistributionsService: CapcallanddestributionsService) {
    super();
    this.rowsOptions = CAPITAL_CALL_TABLE_ROWS;
    this.barchart = CAPITAL_CALL_DISTRIBUTION_BARCHART(this.chartData);
  }

  ngOnInit() {
    this.cols = [
      { field: 'date', header: 'Date', style: 'col-date' },
      { field: 'investorName', header: 'Investor Name' },
      { field: 'typeCashflow', header: 'Type Cashflow' },
      { field: 'amount', header: 'Amount' },
      { field: 'description', header: 'Description', style: 'col-description' },
    ];
    this.capitalCallsAndDistributionsService.getParameters().subscribe((res) => {
      this.cashflowTypes = res['typeCashflow'];
    });
    this.filter.funds.push({ id: this.data.fundId });
    this.getCashflows(1, false);
  }

  onPageSizeChange(event) {
    this.nbOfRows = event.value == 'ALL' ? this.totalRecords : event.value;
    this.table.first = 0;
    this.chartData.minX = 0;
    this.chartData.maxX = 2;
    this.getCashflows(1, true);
  }

  getCashflows(page, onPageSizeChange) {
    if (page == 1 && onPageSizeChange) {
      this.capitalCallList = [];
    }
    this.totalRecords = 0;
    if (this.filteredDataMode == true) {
      this.capitalCallsAndDistributionsService
        .getFilteredCapitalCallsAndDistPage(this.lastFilterConfig, '', page, this.nbOfRows)
        .subscribe((res) => {
          this.setCapitalCallPage(res['results'], page);
          this.totalRecords = res['count'];
          console.log(this.totalRecords);
          this.table.totalRecords = res['count'];
          console.log(this.totalRecords);
          this.updateChart(res['results']);
        });
    } else {
      this.capitalCallsAndDistributionsService
        .getCapitalCallAndDistByFundId(this.data.fundId, page, this.nbOfRows)
        .subscribe((res) => {
          this.setCapitalCallPage(res['results'], page);
          this.totalRecords = res['count'];
          this.updateChart(res['results']);
        });
    }
  }

  setCapitalCallPage(data, page) {
    let index: number = (page - 1) * this.nbOfRows;
    if (this.capitalCallList[index] == undefined) {
      data.map((val) => {
        let convertedcapitalCall: CapitalCallAndDistribution = new CapitalCallAndDistribution();
        convertedcapitalCall = convertedcapitalCall.convertCapitalCallAndDistribution(val);
        delete convertedcapitalCall.datePipe;
        this.capitalCallList[index] = convertedcapitalCall;
        index++;
      });
    }
  }

  updateChartSeries() {
    this.barchart = CAPITAL_CALL_DISTRIBUTION_BARCHART(this.chartData);
  }

  moveLeft() {
    if (this.chartData.maxX < this.chartData.years.length - 1) {
      this.chartData.minX += 3;
      this.chartData.maxX +=
        this.chartData.years[this.chartData.maxX + 3] != undefined
          ? 3
          : this.chartData.years[this.chartData.maxX + 2] != undefined
          ? 2
          : 1;
      this.updateChartSeries();
    }
  }

  moveRight() {
    if (this.chartData.minX > 0) {
      this.chartData.minX -= 3;
      this.chartData.maxX = this.chartData.minX + 2;
      this.updateChartSeries();
    }
  }

  onPageChange(event) {
    this.chartData.minX = 0;
    this.chartData.maxX = 2;
    this.getCashflows(event.first / this.nbOfRows + 1, false);
  }

  showFilterSection() {
    this.filterOn = !this.filterOn;
  }

  filterField(event, field: string) {
    switch (field) {
      case 'CashflowType': {
        this.suggestedTypes = this.cashflowTypes.filter((cashflowType) =>
          cashflowType.code.toLowerCase().includes(event.query.toLowerCase()),
        );
        break;
      }
      case 'Investor': {
        this.capitalCallsAndDistributionsService.searchInvestors(event.query.toLowerCase()).subscribe((res) => {
          this.suggestedInvestors = [...res];
        });
        break;
      }
    }
  }

  filterCashflows() {
    this.nbOfRows = 30;
    this.dropdown.value =this.nbOfRows;
    this.capitalCallList = [];
    this.chartData.minX = 0;
    this.chartData.maxX = 2;
    this.capitalCallsAndDistributionsService
      .getFilteredCapitalCallsAndDistPage(this.filter, this.searchTerm, 1, this.nbOfRows)
      .subscribe((res) => {
        if (!isNil(this.table)) {
          this.table.totalRecords = res['count'];
          this.table.first = 0;
        }
        this.filteredDataMode = true;
        res['results'].map((capitalCall) => {
          let convertedcapitalCall: CapitalCallAndDistribution = new CapitalCallAndDistribution();
          convertedcapitalCall = convertedcapitalCall.convertCapitalCallAndDistribution(capitalCall);
          delete convertedcapitalCall.datePipe;
          this.capitalCallList.push(convertedcapitalCall);
        });
        this.totalRecords = res['count'];
        this.lastFilterConfig = { ...this.filter };
        this.updateChart(res['results']);
      });
  }

  resetFilters() {
    this.filter = new CapitalCallsFilter();
    this.filter.funds.push({ id: this.data.fundId });
  }

  updateChart(data: any[]) {
    let reversedData = data.reverse();
    let date = !isNil(reversedData[0]) ? new Date(reversedData[0].date) : null;
    let year = !isNil(date) ? date.getFullYear() : 0;
    this.chartData = new CapitalCallDistChartData('Capital calls and Distributions');
    var amountByType: Map<string, any> = new Map([
      ['DISTRIBUTION', { value: 0 }],
      ['Recallable Distribution', { value: 0 }],
      ['Net Cash', { value: 0 }],
      ['CAPITAL_CALL', { value: 0 }],
      ['RESIDUAL_VALUE', { value: 0 }],
      ['DISTRIBUTION_OF_CURRENT_PROCEEDS', { value: 0 }],
      ['Sum', { value: 0 }],
    ]);

    for (let i = 0; i < reversedData.length; i++) {
      let thisDate = new Date(data[i].date);
      let thisYear = thisDate.getFullYear();
      let nextYear = 0;
      if (i < reversedData.length - 1) {
        let nextDate = new Date(reversedData[i + 1].date);
        nextYear = nextDate.getFullYear();
      }
      amountByType.get(reversedData[i].typeCashflow.type).value +=
        reversedData[i].amount * reversedData[i].typeCashflow.sign;
      amountByType.get('Sum').value +=
        reversedData[i].typeCashflow.type == 'CAPITAL_CALL' ? -reversedData[i].amount : reversedData[i].amount;

      if (!(thisYear == year && reversedData[i + 1] && nextYear == year)) {
        this.chartData.years.push(String(year));
        this.chartData.capitalCallAmount.push(amountByType.get('CAPITAL_CALL').value);
        this.chartData.distributedAmount.push(amountByType.get('DISTRIBUTION').value);
        this.chartData.sum.push(amountByType.get('Sum').value);
        this.chartData.netCashflow.push(
          amountByType.get('DISTRIBUTION').value + amountByType.get('CAPITAL_CALL').value,
        );
        amountByType.forEach((entry) => {
          entry.value = 0;
        });
        let nextComparisonYear = 0;
        if (i < reversedData.length - 1) {
          let nextComparisonDate = new Date(reversedData[i + 1].date);
          nextComparisonYear = nextComparisonDate.getFullYear();
        }
        year = nextComparisonYear;
      }
    }
    this.chartData.years[this.chartData.maxX] == undefined
      ? this.chartData.years[this.chartData.maxX - 1] == undefined
        ? (this.chartData.maxX -= 2)
        : (this.chartData.maxX -= 1)
      : noop();
    this.updateChartSeries();
  }

  exportCashflows() {
    if (this.lastFilterConfig.funds.length == 0) {
      this.lastFilterConfig.funds.push({ id: this.data.fundId });
    }
    this.capitalCallsAndDistributionsService
      .exportFilteredCapitalCallAndDists(this.lastFilterConfig, this.searchTerm)
      .subscribe((res) => {
        this.capitalCallsAndDistributionsService.downloadFile(res['id']).subscribe((res) => {
          const data = new Blob([res], { type: 'application/octet-stream' });
          saveAs(data, 'CapitalCallsAndDistributions.csv');
        });
      });
  }
  getSearchTerm(event) {
    console.log(event);
    this.searchTerm = event;
    this.searchTerm = event;
    this.table.totalRecords = this.totalRecords;
  }
}
