import { Component, OnInit } from '@angular/core';
import { Profile } from '../../models/Profile';
import * as Highcharts from 'highcharts';
import { ShareholdingService } from '../../services/shareholding.service';
import { FundMeeting } from '../../models/fund-meeting';
import { FundMeetingsService } from '../../services/fund-meetings.service';
import { isNil } from 'lodash';
import { noop } from 'rxjs';
import { ProfileService } from '../../services/profile.service';
import { Window } from '../../../shared/components/window/component/window';
import { CapcallanddestributionsService } from '../../services/capcallanddestributions.service';
import { CapitalCallDistChartData } from '../../models/capital-call-dist-chart-data';
import { CAPITAL_CALL_DISTRIBUTION_BARCHART, SHAREHOLDING_PIECHART } from '../../fund-config';
import { FundPerformance } from '../../models/fund-performance';
import { Valuation } from '../../models/valuation';
import { TranslateService } from '@ngx-translate/core';
@Component({
  selector: 'app-fundoverview',
  templateUrl: './overview.component.html',
  styleUrls: ['./overview.component.css'],
})
export class FundOverviewComponent extends Window implements OnInit {
  valuations: Valuation[] = [];
  selectedValuation: Valuation = new Valuation();
  Highcharts = Highcharts;
  shareholdingData: any[] = [];
  barchartData: CapitalCallDistChartData = new CapitalCallDistChartData();
  barchart: any;
  PieChart: any;
  fundMeetings: FundMeeting[];
  totalMeetingRecords: number;
  nbOfMeetingRows: number = 10;
  profile: Profile = new Profile();
  performance: FundPerformance = new FundPerformance();

  constructor(
    private profileService: ProfileService,
    private fundMeetingService: FundMeetingsService,
    private shareholdingService: ShareholdingService,
    private capitalCallDistService: CapcallanddestributionsService,
    private translate: TranslateService,
  ) {
    super();
    this.barchart = CAPITAL_CALL_DISTRIBUTION_BARCHART(this.barchartData);
    this.PieChart = SHAREHOLDING_PIECHART(this.shareholdingData, 'Fund Shareholding');
  }

  ngOnInit() {
    this.getFundMeetings();
    this.getFund();
    this.getFundShareholdingChartByFundId();
    this.getValuationByFund();
    this.getFundCompanies();
    this.getCapitalcallAndDistributionsGraph();
  }

  updateChartSeries() {
    this.PieChart = SHAREHOLDING_PIECHART(this.shareholdingData, 'Fund Shareholding');
  }

  updateBarChartSeries() {
    this.barchart = CAPITAL_CALL_DISTRIBUTION_BARCHART(this.barchartData);
  }

  moveLeft() {
    if (this.barchartData.maxX < this.barchartData.years.length - 1) {
      this.barchartData.minX += 3;
      this.barchartData.maxX +=
        this.barchartData.years[this.barchartData.maxX + 3] != undefined
          ? 3
          : this.barchartData.years[this.barchartData.maxX + 2] != undefined
          ? 2
          : 1;
      this.updateBarChartSeries();
    }
  }

  moveRight() {
    if (this.barchartData.minX > 0) {
      this.barchartData.minX -= 3;
      this.barchartData.maxX = this.barchartData.minX + 2;
      this.updateBarChartSeries();
    }
  }

  nextValuation() {
    var index: number = this.valuations.indexOf(this.selectedValuation);
    if (index != this.valuations.length - 1) {
      this.selectedValuation = this.valuations[index + 1];
    }
  }

  previousValuation() {
    var index: number = this.valuations.indexOf(this.selectedValuation);
    if (index != 0) {
      this.selectedValuation = this.valuations[index - 1];
    }
  }

  getFundMeetings() {
    this.fundMeetings = [];
    this.fundMeetingService.getFundMeetingsByFund(this.data.fundId, 1, this.nbOfMeetingRows).subscribe((res) => {
      this.totalMeetingRecords = res['count'];
      this.fundMeetings = [...res['results']];
    });
  }

  onMeetingPageChange(event) {
    this.fundMeetingService
      .getFundMeetingsByFund(this.data.fundId, event.first / this.nbOfMeetingRows + 1, this.nbOfMeetingRows)
      .subscribe((res) => {
        this.totalMeetingRecords = res['count'];
        this.setPage(res['results'], event.first / this.nbOfMeetingRows + 1);
      });
  }

  setPage(data, page) {
    let index: number = (page - 1) * this.nbOfMeetingRows;
    if (this.fundMeetings[index] == undefined) {
      data.map((FundMeeting) => {
        this.fundMeetings[index] = FundMeeting;
        index++;
      });
    }
  }

  updateChart(data) {
    let date = !isNil(data[0]) ? new Date(data[0].date) : null;
    let year = !isNil(date) ? date.getFullYear() : 0;
    this.barchartData = new CapitalCallDistChartData();
    var amountByType: Map<string, any> = new Map([
      ['DISTRIBUTION', { value: 0 }],
      ['Recallable Distribution', { value: 0 }],
      ['CAPITAL_CALL', { value: 0 }],
      ['RESIDUAL_VALUE', { value: 0 }],
      ['DISTRIBUTION_OF_CURRENT_PROCEEDS', { value: 0 }],
      ['Sum', { value: 0 }],
    ]);
    for (let i = 0; i < data.length; i++) {
      let thisDate = new Date(data[i].date);
      let thisYear = thisDate.getFullYear();
      let nextYear = 0;
      if (i < data.length - 1) {
        let nextDate = new Date(data[i + 1].date);
        nextYear = nextDate.getFullYear();
      }
      amountByType.get(data[i].typeCashflow.type).value += data[i].amount * data[i].typeCashflow.sign;
      amountByType.get('Sum').value += data[i].typeCashflow.type == 'CAPITAL_CALL' ? -data[i].amount : data[i].amount;
      if (!(thisYear == year && data[i + 1] && nextYear == year)) {
        this.barchartData.years.push(String(year));
        this.barchartData.capitalCallAmount.push(amountByType.get('CAPITAL_CALL').value);
        this.barchartData.distributedAmount.push(amountByType.get('DISTRIBUTION').value);
        this.barchartData.sum.push(amountByType.get('Sum').value);
        this.barchartData.netCashflow.push(
          amountByType.get('DISTRIBUTION').value + amountByType.get('CAPITAL_CALL').value,
        );
        amountByType.forEach((entry) => {
          entry.value = 0;
        });
        let nextComparisonYear = 0;
        if (i < data.length - 1) {
          let nextComparisonDate = new Date(data[i + 1].date);
          nextComparisonYear = nextComparisonDate.getFullYear();
        }
        year = nextComparisonYear;
      }
    }
    this.barchartData.years[this.barchartData.maxX] == undefined
      ? this.barchartData.years[this.barchartData.maxX - 1] == undefined
        ? (this.barchartData.maxX -= 2)
        : (this.barchartData.maxX -= 1)
      : noop();
    this.updateBarChartSeries();
  }

  getFund() {
    this.profileService.getFund(this.data.fundId).subscribe((res) => {
      this.profile = this.profile.convertFundDTO(res);
    });
  }

  getFundShareholdingChartByFundId() {
    this.shareholdingService.getFundShareholdingChartByFundId(this.data.fundId).subscribe((res) => {
      this.shareholdingData = [];
      res.map((shareholder) => {
        if (shareholder.commitmentPortion !== 0) {
          this.shareholdingData.push({
            name: shareholder.shortName,
            y: shareholder.commitmentPortion,
          });
        }
      });
      this.updateChartSeries();
    });
  }

  getValuationByFund() {
    this.valuations = [];
    this.profileService.getValuationHistory(this.data.fundId).subscribe((res) => {
      this.valuations = res['results'];
      this.valuations.sort((a, b) => {
        if (a.calculationDate < b.calculationDate) return -1;
        else if (a.calculationDate > b.calculationDate) return 1;
        return 0;
      });
      this.selectedValuation = this.valuations[0];
    });
  }

  getFundCompanies() {
    this.profileService.getCompaniesByFundId(this.data.fundId).subscribe((res) => {
      this.performance.getPerformanceFromData(res);
    });
  }

  getCapitalcallAndDistributionsGraph() {
    this.capitalCallDistService.getOverviewChartDataByFundId(this.data.fundId).subscribe((res) => {
      this.barchartData.minX = 0;
      this.barchartData.maxX = 2;
      this.updateChart(res['results']);
    });
  }
}
