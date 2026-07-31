import { Component, OnInit } from '@angular/core';
import { FundPortfolio } from '../../models/Portfolio';
import { FundPortfolioService } from '../../services/portfolio.service';
import { SelectItem, SortEvent } from 'primeng/api';
import { WindowService } from '../../../shared/components/window/service/window.service';
import { PortfolioCompanyWindowComponent } from 'src/app/portfolio/portfolio/portfolio-company-window/portfolio-company-window.component';
import { Window } from '../../../shared/components/window/component/window';
import { saveAs } from 'file-saver';
import { noop } from 'rxjs';

@Component({
  selector: 'app-fundportfolio',
  templateUrl: './portfolio.component.html',
  styleUrls: ['./portfolio.component.css'],
})
export class FundPortfolioComponent extends Window implements OnInit {
  cols: any[];
  colspan1: number = 7;
  colspan2: number = 3;
  colspan3: number = 3;
  colspan4: number = 3;
  isVisible: boolean = true;
  portfolioList: FundPortfolio[] = [];
  totalRecords: number = 0;
  types: SelectItem[];
  selectedCurrency: number = 1;
  searchdate: Date = new Date();
  nbOfRows: number = 20;
  searchTerm: string = '';
  constructor(private fundPortfolioService: FundPortfolioService, private windowService: WindowService) {
    super();
  }

  ngOnInit() {
    this.types = [
      { label: 'Fcy', value: 1 },
      { label: 'Lcy', value: 0 },
    ];
    this.cols = [
      { field: 'company', header: 'Company', style: 'funds-company-col' },
      { field: 'invDate', header: 'Inv.Date', style: '' },
      { field: 'exValDate', header: 'Ex/Val.Date', style: '' },
      { field: 'invEq', header: 'Inv.Eq', style: '' },
      { field: 'invDebt', header: 'Inv.Debt', style: '' },
      { field: 'totalInv', header: 'Tot.Inv', style: '' },
      { field: 'heldPercent', header: '% Held', style: '' },
      { field: 'divPercent', header: '% div', style: '' },
      {
        field: 'realizedCapGain',
        header: 'Cap.Gain',
        style: 'tab-green-block',
      },
      {
        field: 'realizedCostMult',
        header: 'Cost Mult',
        style: 'tab-green-block',
      },
      { field: 'realizedIRR', header: 'IRR', style: 'tab-green-block' },
      {
        field: 'unrealizedCapGain',
        header: 'Cap.Gain',
        style: 'tab-red-block',
      },
      {
        field: 'unrealizedCostMult',
        header: 'Cost Mult',
        style: 'tab-red-block',
      },
      { field: 'unrealizedIRR', header: 'IRR', style: 'tab-red-block' },
      { field: 'overallCapGain', header: 'Cap.Gain', style: 'tab-blue-block' },
      {
        field: 'overallCostMult',
        header: 'Cost Mult',
        style: 'tab-blue-block',
      },
      { field: 'overallIRR', header: 'IRR', style: 'tab-blue-block' },
    ];

    this.getPortfolioByFund();
  }

  getPortfolioByFund() {
    this.portfolioList = [];
    this.fundPortfolioService.getPortfolioByInvestor(this.data.fundId, 1, null).subscribe((res) => {
      this.setPage(res['results'], 1);
      this.totalRecords = res['count'];
    });
  }

  setPage(data, page) {
    let index: number = (page - 1) * this.nbOfRows;
    if (this.portfolioList[index] == undefined) {
      data.map((portflio) => {
        let portfolio = new FundPortfolio();
        portfolio = portfolio.convertToPortfolio(portflio);
        this.portfolioList.push(portfolio);
        index++;
      });
    }
  }

  windowParameters(): any {
    let options: any = {};
    options.width = 1000;
    options.height = 700;
    return options;
  }

  showDetails(deal) {
    deal.companyName = deal.company;
    this.windowService.openWindow(PortfolioCompanyWindowComponent, deal, deal.company);
  }

  customExport() {
    let params = {
      date: this.searchdate.getTime(),
      fcy: this.selectedCurrency,
    };
    this.fundPortfolioService.exportFundPortfolios(this.data.fundId, params, this.searchTerm).subscribe((res) => {
      this.fundPortfolioService.downloadFile(res['id']).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, 'Portfolios.csv');
      });
    });
  }

  showHide() {
    if (this.isVisible) {
      this.isVisible = false;
      this.cols[8].style = 'hide';
      this.colspan2 -= 1;
    } else {
      this.isVisible = true;
      this.cols[8].style = 'tab-green-block';
      this.colspan2 += 1;
    }
  }

  getFundPortfolio() {
    this.portfolioList = [];
    this.fundPortfolioService
      .getPortfolioByInvestor(
        this.data.fundId,
        this.selectedCurrency,
        this.searchdate ? this.searchdate.getTime() : null,
      )
      .subscribe((res) => {
        res.results.map((port) => {
          let portfolio = new FundPortfolio();
          portfolio = portfolio.convertToPortfolio(port);
          this.portfolioList.push(portfolio);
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
    if (field == 'company') {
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
    } else if (['heldPercent', 'divPercent'].includes(field)) {
      let firstNumber = +firstValue.replace('%', '');
      let secondNumber = +secondValue.replace('%', '');
      result = firstNumber > secondNumber ? 1 : firstNumber < secondNumber ? -1 : 0;
    } else if (['realizedCostMult', 'unrealizedCostMult', 'overallCostMult'].includes(field)) {
      let firstNumber = +firstValue.substring(1, firstValue.length);
      let secondNumber = +secondValue.substring(1, secondValue.length);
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
    this.searchTerm = event;
  }
}
