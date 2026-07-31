import { Component, Input, OnInit, ViewChild } from '@angular/core';
import { InvestorsService } from '../../../../services/investors.service';
import { Table } from 'primeng/table';
import { FilterService } from 'utils-lib';
import { isNil } from 'lodash';
import { TranslateService } from '@ngx-translate/core';
import { TableParameters } from '../../../../../utils/models/table-parameters';

@Component({
  selector: 'funds-summary',
  templateUrl: './funds-summary.component.html',
  styleUrls: ['./funds-summary.component.css'],
})
export class FundsSummaryComponent implements OnInit {
  @ViewChild('dt', { static: false }) table: Table;
  @Input() data: any;
  id: number;
  date: Date = new Date();
  fundsList: any[] = [];
  cols: any[] = [];
  headerColsList: any[] = [];
  filterWord: string;
  itemsPerPage: number = 20;
  tableParameters: TableParameters;
  filterFields: any[] = [
    'fund.name',
    'stats.commitmentPortion',
    'commitment',
    'stats.paidIn',
    'stats.distributed',
    'stats.residualValue',
    'stats.dpi',
    'stats.rvpi',
    'stats.tvpi',
  ];
  hasUpdateAccess: boolean;
  constructor(
    private investorsService: InvestorsService,
    private filterService: FilterService,
    private translateService: TranslateService,
  ) {
    this.tableParameters = new TableParameters(20);
  }

  ngOnInit(): void {
    if (this.data.readOnly) {
      this.date = this.data.revisionDate;
    }
    let translateData;
    this.translateService.get('TABLE').subscribe((res) => {
      translateData = res;
    });

    this.getInvestorFundsSummary(this.id, this.date);
    this.headerColsList = [
      { header: translateData.FUND_NAME },
      { header: 'Vehicle', visible: this.data.isInvestorVehicle == undefined },
      { header: 'Com. FCY' },
      { header: translateData.COMMITMENT },
      { header: `Global Total ${translateData.COMMITMENT}` },
      { header: `${translateData.COMMITMENT} within fund` },
      { header: `Total ${translateData.COMMITMENT} within fund` },
      { header: 'Paid. FCY' },
      { header: 'Dist. FCY' },
      { header: translateData.RESIDUAL_VALUE },
      { header: 'DPI' },
      { header: 'RVPI' },
      { header: 'TVPI' },
    ];
    this.headerColsList
      .filter((col) => isNil(col.visible) || col.visible)
      .forEach((col) => this.cols.push(col));
  }

  getInvestorFundsSummary(id: number, date: any = null) {
    this.investorsService.getInvestorFundsSummary(id, date ? date.getTime() : null).subscribe((res) => {
      this.getFundsList(res);
    });
  }
  private getFundsList(res) {
    this.tableParameters.totalRecords = res['count'];
    this.setPage(res['results'], this.table.first / this.tableParameters.rows + 1);
    this.fundsList.forEach((shareholder) => {
      shareholder.fundGroup = shareholder.fund.name;
    });
    this.fundsList.sort((a, b) => a.fundGroup.localeCompare(b.fundGroup));
    this.table.value = this.fundsList;
    this.table.totalRecords = this.tableParameters.totalRecords;
  }
  getPage() {
    this.getInvestorFundsSummary(this.id, this.date);
  }
  setPage(data: any, page: number) {
    let index: number = 0;
    data.map((entry) => {
      this.fundsList[index] = entry;

      index++;
    });
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateSummary: any[] = this.table.first != 0 ? this.fundsList.slice(0, this.table.first) : [];
      let page: any[] = this.fundsList.slice(this.table.first, this.table.first + 20);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateSummary.push(entry);
      });
      this.table.value = duplicateSummary;
      this.table.totalRecords = this.tableParameters.totalRecords;
    } else {
      this.table.value = this.fundsList;
      this.table.totalRecords = this.tableParameters.totalRecords;
    }
  }

  isFirstOccurrence(fundGroup: string, rowIndex: number): boolean {
    const isFirst = this.fundsList.findIndex((sh) => sh.fundGroup === fundGroup) === rowIndex;
    return isFirst;
  }
  calculateRowspan(fundGroup: string): number {
    const fundsInCurrentPage = this.fundsList.filter((fund) => fund.fundGroup === fundGroup);
    const fundsInOtherPages = this.fundsList.filter(
      (fund) => fund.fundGroup === fundGroup && fundsInCurrentPage.indexOf(fund) === -1,
    );
    return fundsInCurrentPage.length + fundsInOtherPages.length;
  }
}
