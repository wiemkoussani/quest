import { Component, OnInit, ViewChild } from '@angular/core';
import { Cashflow } from '../../models/Cashflow';
import { CashflowService } from '../../services/cashflows.service';
import { FundPortfolio } from '../../models/Portfolio';
import { ObjectUtils } from 'primeng/utils';
import { ExportService } from '../../../shared/services/export.service';
import { NumberFormatPipe } from '../../../shared/pipes/number-format.pipe';
import { CashflowFilter } from '../../models/cashflow-filter';
import { isNil } from 'lodash';
import { Table } from 'primeng/table';
import { saveAs } from 'file-saver';
import { CAPITAL_CALL_TABLE_ROWS } from '../../fund-config';
import { SelectItem } from 'primeng/api';
import { Window } from '../../../shared/components/window/component/window';
import { Dropdown } from 'primeng/dropdown';

@Component({
  selector: 'app-cashflows',
  templateUrl: './cashflows.component.html',
  styleUrls: ['./cashflows.component.css'],
})
export class CashflowsComponent extends Window implements OnInit {
  @ViewChild('dt', { static: true }) table: Table;
  @ViewChild('rowsDropdown', { static: true }) dropdown: Dropdown;
  cashflowList: Cashflow[] = [];
  cols: any[];
  totalRecords: number = 0;
  filterOn: boolean = false;
  filter: CashflowFilter = new CashflowFilter();
  suggestedTypes: any[];
  suggestedCompanies: any[];
  investmentCashflowTypes: any[] = [];
  filteredDataMode: boolean = false;
  lastFilterConfig: CashflowFilter = new CashflowFilter();
  rowsOptions: SelectItem[];
  nbOfRows: number = 30;
  searchTerm: string = '';

  constructor(
    private cashflowService: CashflowService,
    public objectUtils: ObjectUtils,
    private exportService: ExportService,
  ) {
    super();
    this.rowsOptions = CAPITAL_CALL_TABLE_ROWS;
  }

  async ngOnInit() {
    this.cols = [
      { field: 'Company', header: 'Company' },
      { field: 'Date', header: 'Date' },
      { field: 'TransactionNature', header: 'Transaction Nature' },
      { field: 'AmountFcy', header: 'Amount In Fcy' },
      { field: 'AmountLcy', header: 'Amount In Lcy' },
      { field: 'ExchangeRate', header: 'Exchange Rate' },
      { field: 'Description', header: 'Description' },
    ];
    this.filter.fund.push({ id: this.data.fundId });
    this.getCashflow(1, this.nbOfRows);
    await this.cashflowService
      .getParameters()
      .toPromise()
      .then((res) => {
        this.investmentCashflowTypes = res['investmentCashflowType'];
      });
    this.cashflowService.getParameters(true).subscribe((res) => {
      this.investmentCashflowTypes.push(...res['investmentCashflowType']);
    });
  }

  getCashflow(page: number, rows: number) {
    this.cashflowService.getCashflowsByFundId(this.data.fundId, page, rows).subscribe((res) => {
      this.setPage(res['results'], page);
      this.totalRecords = res['count'];
    });
  }

  getPage(event) {
    if (event.first == 0) {
    } else {
      if (this.filteredDataMode) {
        this.cashflowService
          .getFilteredCashflowsPage(this.lastFilterConfig, event.first / this.nbOfRows + 1, this.nbOfRows)
          .subscribe((res) => {
            this.totalRecords = res.count;
            //this.totalRecords = res['count'];
            console.log(this.totalRecords);
            this.table.totalRecords = res['count'];
            console.log(this.totalRecords);
            this.setPage(res['results'], event.first / this.nbOfRows + 1);
          });
      } else {
        this.cashflowService
          .getCashflowsByFundId(this.data.fundId, event.first / this.nbOfRows + 1, this.nbOfRows)
          .subscribe((res) => {
            this.totalRecords = res.count;
            //this.totalRecords = res['count'];
            console.log(this.totalRecords);
            this.table.totalRecords = res['count'];
            console.log(this.totalRecords);
            this.setPage(res['results'], event.first / this.nbOfRows + 1);
          });
      }
    }
  }

  setPage(data, page) {
    let index: number = (page - 1) * this.nbOfRows;
    if (this.cashflowList[index] == undefined) {
      data.map((cashflow) => {
        let convertedCashflow: Cashflow = new Cashflow();
        convertedCashflow = convertedCashflow.convertCashflowDTO(cashflow);
        this.cashflowList[index] = convertedCashflow;
        index++;
      });
    }
  }

  onPageSizeChange(event) {
    this.nbOfRows = !(event.value == 'ALL') ? event.value : this.totalRecords;
    this.cashflowList = [];
    if (this.filteredDataMode) {
      this.filterCashflows();
    } else {
      this.getCashflow(1, this.nbOfRows);
    }
  }

  showFilterSection() {
    this.filterOn = !this.filterOn;
  }

  filterField(event, field: string) {
    let aux: any[] = [];
    switch (field) {
      case 'TransactionNature': {
        this.investmentCashflowTypes
          .filter((cashflowType) => cashflowType.code.toLowerCase().includes(event.query.toLowerCase()))
          .map((filteredType) => {
            aux.push(filteredType);
          });
        this.suggestedTypes = [...aux];
        break;
      }
      case 'Company': {
        this.cashflowService.searchCompanies(event.query.toLowerCase()).subscribe((res) => {
          this.suggestedCompanies = [...res];
        });
        break;
      }
    }
  }

  filterCashflows() {
    this.nbOfRows = 30;
    this.dropdown.value = this.nbOfRows;
    this.cashflowList = [];
    this.cashflowService.getFilteredCashflowsPage(this.filter, 1, this.nbOfRows).subscribe((res) => {
      if (!isNil(this.table)) {
        this.totalRecords = res['count'];
        this.table.totalRecords = res['count'];
        this.table.first = 0;
      }
      this.filteredDataMode = true;
      this.table.totalRecords = res['count'];
      res['results'].map((cashflow) => {
        let convertedCashflow: Cashflow = new Cashflow();
        convertedCashflow = convertedCashflow.convertCashflowDTO(cashflow);
        this.cashflowList.push(convertedCashflow);
      });
      this.totalRecords = res['count'];
      this.lastFilterConfig = { ...this.filter };
    });
  }
  getItem(event: any) {
    console.log(event);
    this.searchTerm = event;
    this.table.totalRecords = this.totalRecords;
  }

  resetFilters() {
    this.filter = new CashflowFilter();
    this.filter.fund.push({ id: this.data.fundId });
  }

  exportCashflows() {
    if (this.lastFilterConfig.fund.length == 0) {
      this.lastFilterConfig.fund.push({ id: this.data.fundId });
    }
    this.cashflowService.exportFilteredCashflows(this.lastFilterConfig, this.searchTerm).subscribe((res) => {
      this.cashflowService.downloadFile(res['id']).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, 'Cashflows.csv');
      });
    });
  }
}
