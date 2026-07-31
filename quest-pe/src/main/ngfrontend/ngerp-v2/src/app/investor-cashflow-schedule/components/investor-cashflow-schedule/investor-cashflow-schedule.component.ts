import { Component, ElementRef, Input, OnInit, Renderer2, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import { Fund, FundName } from 'models-lib';
import { TableParameters } from 'src/app/utils/models/table-parameters';
import { SearchService } from 'src/app/utils/services/search.service';
import { InvestorCashflowFilter } from '../../models/investor-cashflow-filter';
import { InvestorCashflowScheduleItem } from '../../models/investor-cashflow-schedule-item';
import { InvestorCashflowScheduleService } from '../../services/investor-cashflow-schedule.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-investor-cashflow-schedule',
  templateUrl: './investor-cashflow-schedule.component.html',
  styleUrls: ['./investor-cashflow-schedule.component.css'],
})
export class InvestorCashflowScheduleComponent extends AuditComponent implements OnInit {
  @ViewChild('scheduleTable', { static: true }) table: Table;
  @Input() fund: Fund;

  tableParameters: TableParameters;
  filter: InvestorCashflowFilter = new InvestorCashflowFilter();
  // investors: InvestorName[];
  funds: FundName[];
  investorCashflowScheduleItems: InvestorCashflowScheduleItem[];
  scheduleTotal: InvestorCashflowScheduleItem;
  submitted: any;
  selectedFund: null;
  displaySearch: boolean = false;
  isContDist: boolean = false;
  colspan = 1;

  constructor(
    public searchService: SearchService,
    public cfscheduleService: InvestorCashflowScheduleService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    this.tableParameters = new TableParameters(20);
    this.investorCashflowScheduleItems = [];
    this.scheduleTotal = new InvestorCashflowScheduleItem();
  }

  ngOnInit() {
    this.cfscheduleService.getParameters().subscribe((res) => {
      this.funds = res['funds'];
    });
    this.initializeFilter(this.fund);
    this.simulateInvestorCashflowSchedule();
  }

  initializeFilter(fund: any) {
    this.filter.fund = new FundName().fromFund(fund);
    this.filter.fromDate = new Date(2010, 0, 1);
    this.filter.toDate = new Date();
  }

  simulateInvestorCashflowSchedule() {
    this.cfscheduleService.simulateInvestorCashflowSchedule(this.filter).subscribe((res) => {
      this.investorCashflowScheduleItems = res['results'];
      this.scheduleTotal = res['totals'];
      console.log(this.scheduleTotal);
    });
  }

  exportTable() {
    this.cfscheduleService.InvestorCashflowSchedule(this.filter);
  }

  resetFilter() {}
  showHide() {
    if (this.isContDist) {
      this.isContDist = false;
      this.colspan -= 2;
    } else {
      this.isContDist = true;
      this.colspan += 2;
    }
  }

  closeFilterSideBar() {
    this.displaySearch = false;
  }
}
