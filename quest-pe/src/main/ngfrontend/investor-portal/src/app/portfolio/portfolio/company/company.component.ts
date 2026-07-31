import { Component, OnInit, Input } from '@angular/core';
import { MenuItem, TreeNode } from 'primeng/api';
import { PortfolioCompany } from '../../models/portfolio-company';
import { CompanyShareholder } from '../../models/company-shareholder';
import { CompanyService } from '../../services/company.service';
import { ShareholderHistoryParameters } from '../../models/shareholder-history-parameters';
import { DatePipe } from '@angular/common';
import { Shareholder } from 'src/app/portfolio/models/shareholder';
import { isNil } from 'lodash';
import { FeatureToggleService } from '../../../shared/services/feature-toggle.service';
import * as Highcharts from 'highcharts';
import { SHAREHOLDING_PIECHART, SHAREHOLDING_PIECHART_WITH_TREE } from '../../../fund/fund-config';
import { OverviewComponent } from '../overview/overview.component';

@Component({
  selector: 'app-company',
  templateUrl: './company.component.html',
  styleUrls: ['./company.component.css'],
  providers: [DatePipe],
})
export class CompanyComponent implements OnInit {
  @Input() data: any;
  items: any[] = [];
  company: PortfolioCompany = new PortfolioCompany();
  shareholdersDates: Date[] = [];
  // shareholders: CompanyShareholder[] = [];
  limit: number = 150;

  shareholderHistoryParameters: ShareholderHistoryParameters;
  shareholders: Shareholder[];
  shareholdersTree: TreeNode[] = [];
  updateFromInput: boolean = false;
  Highcharts = Highcharts;
  pieOptions: any = SHAREHOLDING_PIECHART_WITH_TREE([], '');

  constructor(
    private companyService: CompanyService,
    private datepipe: DatePipe,
    public featureToggleService: FeatureToggleService,
  ) {
    this.shareholderHistoryParameters = new ShareholderHistoryParameters();
  }

  ngOnInit() {
    this.companyService.getCompanyShareholders(this.data.companyId).subscribe((res) => {
      res.shareholders.map((shr) => (shr.date = new Date(shr.date)));
      this.getMaxDate(res.shareholders);
      this.getFilteredDates(this.shareholderHistoryParameters.allDates);
      this.filterShareholdersByDate();
    });
  }

  getMaxDate(data: any[]) {
    this.shareholders = data;
    data.map((shareholder) => {
      this.shareholderHistoryParameters.allDates.push(shareholder.date.setHours(0, 0, 0, 0));
    });
    let list = [...this.shareholderHistoryParameters.allDates];
    this.shareholderHistoryParameters.selectedDate = list.sort().pop();
    this.shareholderHistoryParameters.maxDate = this.shareholderHistoryParameters.selectedDate;
  }

  getFilteredDates(dates: any) {
    let filteredDates: number[] = [];
    this.shareholderHistoryParameters.shareholdersDates = [];
    filteredDates = dates.sort().filter((x, i, a) => x && a.indexOf(x) === i);
    filteredDates.map((date) => {
      let label: string;
      label = new Date(date).toLocaleString().split(',')[0];
      label = this.datepipe.transform(date, 'dd/MM/yyyy');
      this.shareholderHistoryParameters.shareholdersDates.push({
        label,
        value: date,
      });
    });
  }
  filterShareholdersByDate() {
    this.shareholderHistoryParameters.filteredShareholders = [];
    this.shareholders.map((shareholder) => {
      if (
        shareholder.date.setHours(0, 0, 0, 0) < this.shareholderHistoryParameters.selectedDate ||
        shareholder.date.setHours(0, 0, 0, 0) === this.shareholderHistoryParameters.selectedDate
      ) {
        let existedShareholder: Shareholder;
        existedShareholder = this.existingShareholder(shareholder);

        if (existedShareholder != null) {
          if (existedShareholder.date < shareholder.date) {
            this.shareholderHistoryParameters.filteredShareholders.splice(
              this.shareholderHistoryParameters.filteredShareholders.indexOf(existedShareholder),
              1,
            );
            this.shareholderHistoryParameters.filteredShareholders.push(shareholder);
          }
        } else {
          this.shareholderHistoryParameters.filteredShareholders.push(shareholder);
        }
      }
    });
    this.calculateTotals();
    this.createTreeNode();
  }

  calculateTotals() {
    let totalSharesCount: number = 0;
    this.shareholderHistoryParameters.filteredShareholders.map((shareholder) => {
      totalSharesCount += shareholder.sharesCount;
    });
    this.shareholderHistoryParameters.filteredShareholders.map((shareholder) => {
      shareholder.hold = Math.round((shareholder.sharesCount / totalSharesCount) * 100 * 100) / 100;
    });
  }

  existingShareholder(shareholder: Shareholder) {
    let shareholderTobeReturned: Shareholder;
    this.shareholderHistoryParameters.filteredShareholders.map((fShareholder) => {
      if (fShareholder.shareholder != null && shareholder.shareholder != null) {
        if (fShareholder.shareholder.id == shareholder.shareholder.id) {
          shareholderTobeReturned = fShareholder;
          return;
        }
      } else if (fShareholder.shareholder == null && shareholder.shareholder == null)
        return (shareholderTobeReturned = fShareholder);
    });
    return shareholderTobeReturned;
  }

  createTreeNode() {
    this.shareholdersTree = [];
    this.shareholderHistoryParameters.filteredShareholders.map((shareholder) => {
      let shareholderFstLevel: any;
      shareholderFstLevel = { data: {}, children: [], selectable: true };
      shareholderFstLevel.data = shareholder;
      shareholderFstLevel.data.level = 1;
      shareholderFstLevel.children = [];

      if (!isNil(shareholder.subSpvShareholders) && shareholder.subSpvShareholders.length > 1) {
        let total = this.getTotalSharesCount(shareholder.subSpvShareholders);
        shareholder.subSpvShareholders.map((scdShareholder) => {
          if (total != 0)
            scdShareholder.hold = Math.round((scdShareholder.sharesCount / total) * shareholder.hold * 100) / 100;
          let shareholderSdLevel: any;
          shareholderSdLevel = { data: {}, children: [], selectable: false };
          shareholderSdLevel.data = scdShareholder;
          shareholderSdLevel.data.level = 2;
          shareholderFstLevel.children.push(shareholderSdLevel);
        });
      }
      this.shareholdersTree.push(shareholderFstLevel);
    });
  }

  getTotalSharesCount(shareholders: Shareholder[]): number {
    let total: number = 0;
    shareholders.map((shareholder) => {
      total += shareholder.sharesCount;
    });
    return total;
  }
  updateShareholderPie(data, hasTree: boolean = false) {
    if (hasTree) {
      const series = this.convertShareholdingToHighchartsSeries(data);
      this.pieOptions.series = series;
      console.log(this.pieOptions);
      this.updateFromInput = true;
    }
  }
  private convertShareholdingToHighchartsSeries(data: any) {
    const series: {
      name: string;
      data: { color: any; name: string; y: number }[];
      size: string;
      innerSize: string;
      dataLabels: any;
    }[] = [];
    const dataLabels = {
      formatter() {
        return this.y > 100 ? `${this.point.name}<br>  ${(Math.round(this.point.y * 100) / 100).toFixed(0)}%` : null;
      },
      color: '#ffffff',
      distance: -30,
    };
    console.log(data);
    const numberOfLevels = OverviewComponent.getNumberOflevels(data);
    console.log(numberOfLevels);
    OverviewComponent.initSeries(series, numberOfLevels, dataLabels);
    const shareholdersNodeList: ShareholdingNode[] = data.shareholders;
    shareholdersNodeList.map((node, index) => {
      const shares = data.events[0].shareholdingRecords.find(
        (record) => record.shareholder.id == node.id,
      ).sharesPercentage;
      series
        .find((serie) => serie.name == '0')
        .data.push({
          name: node.shareholderInfo.name,
          y: shares,
          color: this.Highcharts.getOptions().colors[index],
        });
      this.fillGrandChildren(series, index, node.indirectShareholdersList, 1, shares);
    });
    console.log(series);
    return series;
  }

  private fillGrandChildren(
    series: {
      name: string;
      data: { color: any; name: string; y: number }[];
      size: string;
      dataLabels: any;
    }[],
    index: number,
    indirectShareholdersList: ShareholdingNode[],
    level: number,
    shares: number,
  ) {
    if (indirectShareholdersList.length == 0 && series.find((serie) => serie.name == `${level}`) != undefined) {
      series.find((serie) => serie.name == `${level}`).data.push({ name: '', y: shares, color: '#FFF' });
      this.fillGrandChildren(series, index, indirectShareholdersList, level + 1, shares);
    } else {
      // let totalShares = 0;
      // indirectShareholdersList.map(node => {
      //   const shares = node.indirectRecordsByEventDto[0].sharesPercentage;
      //   totalShares += shares;
      // });

      indirectShareholdersList.map((node) => {
        const shares = node.indirectRecordsByEventDto[0].sharesPercentage;
        series
          .find((serie) => serie.name == `${level}`)
          .data.push({
            name: node.shareholderInfo.name,
            y: shares,
            color: this.Highcharts.getOptions().colors[index],
          });
        this.fillGrandChildren(series, index, node.indirectShareholdersList, level + 1, shares);
      });
    }
  }
}
const getArrayDepth = (arr) => {
  return Array.isArray(arr)
    ? 1 + Math.max(...arr.map(getArrayDepth))
    : Array.isArray(arr.indirectShareholdersList) && arr.indirectShareholdersList.length
    ? 1 + Math.max(...arr.indirectShareholdersList.map(getArrayDepth))
    : 0;
};
interface ShareholdingNode {
  id: number;
  shareholderInfo: { id: number; name: string };
  indirectShareholdersList: ShareholdingNode[];
  indirectRecordsByEventDto: { event: any; sharesPercentage: number }[];
}

//windowParameters(): any{
//  let options :any = {};
// options.width=1740;
// return options;
//}
