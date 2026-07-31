import { Component, OnInit, ViewChild, ViewContainerRef, ComponentFactoryResolver } from '@angular/core';
import { DealService } from '../../services/deal.service';
import { DealName } from '../../../shared/models/deal-name';
import { WindowService } from '../../../shared/components/window/service/window.service';
import { PortfolioCompanyWindowComponent } from '../portfolio-company-window/portfolio-company-window.component';
import { DealPortfolio } from '../../models/deal-portfolio';
import { SelectItem } from 'primeng/api';
import { Table } from 'primeng/table';
import { PortfolioFilter } from 'src/app/portfolio/models/portfolio-filter';
import { FundService } from '../../../shared/services/fund.service';
import { CustomTreeComponent } from 'src/app/shared/components/custom-tree/custom-tree.component';
import { isNil } from 'lodash';
import { saveAs } from 'file-saver';
import { FeatureToggleService } from 'src/app/shared/services/feature-toggle.service';
import { DocumentService } from 'src/app/documents/services/document.service';
import { AfricinvestEntity } from 'src/app/shared/models/africinvest-entity';
import { PortfolioState } from '../../models/portfolio-state';
import { TranslateService } from '@ngx-translate/core';
import { noop } from 'rxjs';

declare var require: any;
@Component({
  selector: 'app-company-list',
  templateUrl: './company-list.component.html',
  styleUrls: ['./company-list.component.css'],
})
export class CompanyListComponent implements OnInit {
  @ViewChild('dealPortfolioTable', { static: true }) table: Table;
  @ViewChild('countries', { read: ViewContainerRef, static: true })
  countriesContainer: ViewContainerRef;
  @ViewChild('sectors', { read: ViewContainerRef, static: true })
  sectorContainer: ViewContainerRef;

  state: PortfolioState = new PortfolioState();

  companies: DealName[] = [];
  dealPortfolioList: DealPortfolio[] = [];
  totals: DealPortfolio = new DealPortfolio();
  totalRecords: number = 0;
  selectedItems: DealPortfolio[] = [];
  cols: any[];
  colspan1: number = 5;
  colspan1_1: number = 3;
  colspan2: number = 6;
  colspan3: number = 6;
  colspan4: number = 4;

  searchdate: Date = new Date();
  types: SelectItem[];
  selectedCurrency: number;

  filter: PortfolioFilter = new PortfolioFilter();
  africinvestSectors: any[];
  offices: any[];
  investorFunds: any[] = [];
  suggestedFunds: any[];
  suggestedOffices: any[];
  suggestedAfricinvestSectors: any[];
  countries: any[] = [];
  selectedCountries: any[] = [];
  countriesComponent: CustomTreeComponent;
  sectorsGICS: any[] = [];
  sectorSearchArray: any[] = [];
  selectedSectors: any[] = [];
  countrySearchArray: any[] = [];
  sectorsComponent: CustomTreeComponent;
  dbCountries: any[] = [];
  dbSectors: any[] = [];

  lastFilterConfig: PortfolioFilter = new PortfolioFilter();
  itemsPerPage: number = 20;
  headerMap: Map<string, any> = new Map();
  translateHeaders: any;
  translateTableTitles: any;
  cutOffDate: Date;
  funds: any[];
  selectedFund: any;
  limitData: boolean;

  constructor(
    private dealService: DealService,
    private windowService: WindowService,
    private fundService: FundService,
    private componentFactoryResolver: ComponentFactoryResolver,
    public featureToggleService: FeatureToggleService,
    private documentService: DocumentService,
    private translateService: TranslateService,
  ) {
    this.translateService.get('PORTFOLIO_HEADER').subscribe((res) => {
      this.translateHeaders = res;
    });
    this.translateService.get('PORTFOLIO_TABLE_TITLE').subscribe((res) => {
      this.translateTableTitles = res;
    });
    this.headerMap.set('defaultHeader', this.translateHeaders);
    this.headerMap.set('defaultFullHeader', this.translateTableTitles);
  }

  ngOnInit() {
    this.initializePortfolio();
    this.getPortfolioParameters();
    this.initializeColumns();
    this.setColumnsDefaultStyle();
  }

  async initializePortfolio() {
    this.limitData = this.featureToggleService.isApplicable('INVESTOR_PORTALS_MODE.LIMITED_DATA');
    if (this.limitData) {
      this.state.disabledFundTagFilter = false;
      await this.fundService
        .getCutOffDate()
        .toPromise()
        .then((res) => {
          this.cutOffDate = !isNil(res) ? new Date(res) : new Date();
          this.searchdate = this.cutOffDate;
          this.state.disabledSearchDate = true;
        });
      await this.getInvestorFunds();
      if (this.funds.length > 0) {
        this.selectedFund = this.funds[0].id;
      }
      //this.filter.fund.push(this.funds[0]);
      this.filterPortfolio();
    } else {
      this.getPortfolio(null);
    }
  }

  initializeColumns() {
    // this.colspan1 = this.featureToggleService.isMCP() ? 6 : 8;
    this.colspan1 = this.limitData ? 3 : 5;
    this.cols = [
      {
        field: 'companyName',
        header: 'Company',
        style: 'company-col',
        title: 'Portfolio company name',
        skipForTotalsRow: true,
      },
      {
        field: 'funds',
        header: this.headerMap.get('defaultHeader').FUNDS,
        style: 'funds-col',
        title: this.headerMap.get('defaultFullHeader').FUNDS,
      },
      {
        field: 'invDate',
        header: 'Inv.Date',
        style: '',
        title: this.headerMap.get('defaultFullHeader').INVEST_DAT,
      },
      {
        field: 'exitDate',
        header: this.headerMap.get('defaultHeader').E_V_DATE,
        style: this.limitData ? 'hide' : '',
        title: this.headerMap.get('defaultFullHeader').E_V_DATE,
      },
      {
        field: 'lastDivestmentDate',
        header: this.headerMap.get('defaultHeader').Exit_DATE,
        style: !this.limitData ? 'hide' : '',
        title: this.headerMap.get('defaultFullHeader').Exit_DATE,
      },

      {
        field: 'held',
        header: this.headerMap.get('defaultHeader').HELD,
        style: '',
        title: this.headerMap.get('defaultFullHeader').HELD,
      },
      {
        field: 'divest',
        header: this.headerMap.get('defaultHeader').DIV,
        style: this.limitData ? 'hide' : '',
        title: this.headerMap.get('defaultFullHeader').DIV,
      },

      {
        field: 'invEq',
        header: this.headerMap.get('defaultHeader').I_Eq,
        style: 'tab-red-block',
        title: this.headerMap.get('defaultFullHeader').I_Eq,
      },
      {
        field: 'invDebt',
        header: this.headerMap.get('defaultHeader').I_Debt,
        style: 'tab-red-block',
        title: this.headerMap.get('defaultFullHeader').I_Debt,
      },
      {
        field: 'totalInv',
        header: 'Tot.Inv',
        style: 'tab-red-block',
        title: this.headerMap.get('defaultFullHeader').TOT_INV,
      },

      {
        field: 'costExited',
        header: this.headerMap.get('defaultHeader').C_EX,
        style: 'tab-green-block',
        title: this.headerMap.get('defaultFullHeader').C_EX,
      },
      {
        field: 'divIntReal',
        header: this.headerMap.get('defaultHeader').DIV_INV,
        style: 'tab-green-block',
        title: this.headerMap.get('defaultFullHeader').DIV_INV,
      },
      {
        field: 'exitProceeds',
        header: 'Exit.Proceeds',
        style: 'tab-green-block',
        title: this.headerMap.get('defaultFullHeader').EX_PROC,
      },
      {
        field: 'capGainReal',
        header: this.headerMap.get('defaultHeader').C_GAIN,
        style: 'tab-green-block',
        title: this.headerMap.get('defaultFullHeader').C_GAIN,
      },
      {
        field: 'costMultReal',
        header: this.headerMap.get('defaultHeader').C_Mult,
        style: this.limitData ? 'hide' : 'tab-green-block',
        title: this.headerMap.get('defaultFullHeader').C_Mult,
      },
      {
        field: 'IRRreal',
        header: 'IRR',
        style: this.limitData ? 'hide' : 'tab-green-block',
        title: this.headerMap.get('defaultFullHeader').REALIZED_IRR,
      },
      {
        field: 'costUnrealized',
        header: this.headerMap.get('defaultHeader').C_UNR,
        style: 'tab-red-block',
        title: this.headerMap.get('defaultFullHeader').C_UNR,
      },
      {
        field: 'divIntUnr',
        header: this.headerMap.get('defaultHeader').DIV_INV,
        style: this.limitData ? 'hide' : 'tab-red-block',
        title: this.headerMap.get('defaultFullHeader').UNREALIZED_DIV_INV,
      },
      {
        field: 'FMV',
        header: 'FMV',
        style: 'tab-red-block',
        title: 'Fair Market Value as of the Valuation Date',
      },
      {
        field: 'capGainUnreal',
        header: this.headerMap.get('defaultHeader').C_GAIN,
        style: 'tab-red-block',
        title: this.headerMap.get('defaultFullHeader').UNREALIZED_C_GAIN,
      },
      {
        field: 'costMultUnreal',
        header: this.headerMap.get('defaultHeader').C_Mult,
        style: this.limitData ? 'hide' : 'tab-red-block',
        title: this.headerMap.get('defaultFullHeader').UNREALIZED_C_Mult,
      },
      {
        field: 'IRRunreal',
        header: 'IRR',
        style: this.limitData ? 'hide' : 'tab-red-block',
        title: this.headerMap.get('defaultFullHeader').UNREALIZED_IRR,
      },
      {
        field: 'valMeth',
        header: 'Val.Method',
        style: 'tab-blue-block',
        title: this.headerMap.get('defaultFullHeader').V_METH,
      },
      {
        field: 'capGainOverall',
        header: this.headerMap.get('defaultHeader').C_GAIN,
        style: 'tab-blue-block',
        title: this.headerMap.get('defaultFullHeader').OVERALL_C_GAIN,
      },
      {
        field: 'costMultOverall',
        header: this.headerMap.get('defaultHeader').C_Mult,
        style: 'tab-blue-block',
        title: this.headerMap.get('defaultFullHeader').OVERALL_C_Mult,
      },
      {
        field: 'IRRoverall',
        header: 'IRR',
        style: 'tab-blue-block',
        title: this.headerMap.get('defaultFullHeader').OVERALL_IRR,
      },
    ];
  }

  setColumnsDefaultStyle() {
    if (this.limitData) {
      this.cols.splice(14, 2);
      this.cols.splice(18, 2);
      this.colspan2 = 4;
      this.colspan3 = 3;
    }

    this.state.isCostOfInvestmentVisible = false;
    this.cols[7].style = 'hide';
    this.cols[8].style = 'hide';
    this.colspan1_1 -= 2;

    this.state.isRealizedVisible = false;
    this.cols[10].style = 'hide';
    //this.cols[11].style = "hide";
    this.limitData ? noop : (this.cols[12].style = 'hide');
    this.colspan2 -= this.limitData ? 1 : 2;

    this.state.isUnrealizedVisible = false;
    this.limitData ? (this.cols[14].style = 'hide') : (this.cols[16].style = 'hide');
    this.limitData ? (this.cols[15].style = 'hide') : (this.cols[17].style = 'hide');
    this.limitData ? noop : (this.cols[18].style = 'hide');
    this.colspan3 -= this.limitData ? 1 : 3;
  }

  showHide(choice) {
    console.log('choice===>', choice);
    if (choice == 'realized') {
      if (this.state.isRealizedVisible) {
        this.state.isRealizedVisible = false;
        this.cols[10].style = 'hide';
        //this.cols[11].style = "hide";
        this.limitData ? noop : (this.cols[12].style = 'hide');
        this.colspan2 -= this.limitData ? 1 : 2;
      } else {
        this.state.isRealizedVisible = true;
        this.cols[10].style = 'tab-green-block';
        //this.cols[11].style = "tab-green-block";
        this.limitData ? noop : (this.cols[12].style = 'tab-green-block');
        this.colspan2 += this.limitData ? 1 : 2;
      }
    }
    if (choice == 'costOfInvestment') {
      if (this.state.isCostOfInvestmentVisible) {
        this.state.isCostOfInvestmentVisible = false;
        this.cols[7].style = 'hide';
        this.cols[8].style = 'hide';
        this.colspan1_1 -= 2;
      } else {
        this.state.isCostOfInvestmentVisible = true;
        this.cols[7].style = 'tab-red-block';
        this.cols[8].style = 'tab-red-block';
        this.colspan1_1 += 2;
      }
    }
    /*
    if(this.isMcp){
      this.cols[14].style = "hide";
      this.cols[15].style = "hide";
      this.cols[20].style = "hide";
      this.cols[21].style = "hide";
    } */
    if (choice == 'unrealized') {
      if (this.state.isUnrealizedVisible) {
        this.state.isUnrealizedVisible = false;
        this.limitData ? (this.cols[14].style = 'hide') : (this.cols[16].style = 'hide');
        this.limitData ? (this.cols[15].style = 'hide') : (this.cols[17].style = 'hide');
        this.limitData ? noop : this.limitData ? noop : (this.cols[18].style = 'hide');
        this.colspan3 -= this.limitData ? 1 : 3;
      } else {
        this.state.isUnrealizedVisible = true;
        this.limitData ? (this.cols[14].style = 'tab-red-block') : (this.cols[16].style = 'tab-red-block');
        this.limitData ? noop() : (this.cols[17].style = 'tab-red-block');
        this.limitData ? noop : (this.cols[18].style = 'tab-red-block');
        this.colspan3 += this.limitData ? 1 : 3;
      }
    }
  }

  getInvestorFunds() {
    this.documentService
      .getInvestorFunds()
      .toPromise()
      .then((res) => {
        this.investorFunds = res['results'];
        this.funds = [];
        res['results'].map((fund) => {
          let type: any = { id: null, label: '', value: '' };
          type.id = fund.id;
          type.label = fund.shortName;
          type.value = fund.id;
          this.funds.push(type);
        });
      });
  }

  getPortfolio(searchDate: Date) {
    this.dealService
      .getDealPortfoliosByInvestor(null, searchDate ? searchDate.getTime() : null, null, this.itemsPerPage)
      .subscribe((res) => {
        this.totalRecords = res['count'];
        res['results'].map((portfolio) => {
          let dealPortfolio: DealPortfolio = new DealPortfolio();
          dealPortfolio.convertToDealPortfolio(portfolio, false);
          this.dealPortfolioList.push(dealPortfolio);
        });
      });
  }

  getPortfolioParameters() {
    this.getInvestorFunds();
    this.dealService.getFilterParameter().subscribe((res) => {
      this.offices = res.offices;
      this.africinvestSectors = res.africinvestSector;
      this.dbCountries = res['countries'];
      this.dbSectors = res['sectors'];
      this.countries = this.createCountryTree(res['countries']);
      this.sectorsGICS = this.createSectorsTree(res['sectors']);
    });
    /* this.fundService.getFundByInvestor().subscribe(res => {
      this.investorFunds = res['results'];
    }); */
    this.types = [
      { label: 'Fcy', value: 1 },
      { label: 'Lcy', value: 0 },
    ];
  }

  insertSectorComponent() {
    this.sectorContainer.detach();
    const factory = this.componentFactoryResolver.resolveComponentFactory(CustomTreeComponent);
    const component = factory.create(this.sectorContainer.parentInjector);
    component.instance.countryDatas = this.sectorsGICS;
    component.instance.searchArray = this.sectorSearchArray;
    this.sectorsComponent = component.instance;
    this.sectorContainer.insert(component.hostView);
    component.instance.valueChange.subscribe((res) => {
      this.selectedSectors = res;
    });
  }

  filterTable(event) {
    console.log(this.filter);
  }

  createSectorsTree(data): any[] {
    let tree: any[] = [];
    data.map((sect) => {
      let parent: any = { label: '' };
      parent.label = sect.name;
      if (sect.groupIdustries.length != 0) {
        parent.children = [];
        sect.groupIdustries.map((subSect) => {
          let child: any = { label: '' };
          child.label = subSect.name;
          if (subSect.industries.length != 0) {
            child.children = [];
            subSect.industries.map((sector) => {
              let c: any = { label: '' };
              c.label = sector.name;
              if (sector.subIdustries.length != 0) {
                c.children = [];
                sector.subIdustries.map((sect) => {
                  let ch: any = { label: '' };
                  ch.label = sect.name;
                  c.children.push(ch);
                  this.sectorSearchArray.push(ch);
                });
              }
              child.children.push(c);
              this.sectorSearchArray.push(c);
            });
          }
          parent.children.push(child);
          this.sectorSearchArray.push(child);
        });
      }
      tree.push(parent);
      this.sectorSearchArray.push(parent);
    });
    return tree;
  }

  insertCountryComponent() {
    this.countriesContainer.detach();
    const factory = this.componentFactoryResolver.resolveComponentFactory(CustomTreeComponent);
    const component = factory.create(this.countriesContainer.parentInjector);
    component.instance.countryDatas = this.countries;
    component.instance.searchArray = this.countrySearchArray;
    this.countriesComponent = component.instance;
    this.countriesContainer.insert(component.hostView);
    component.instance.valueChange.subscribe((res) => {
      this.selectedCountries = res;
    });
  }

  createCountryTree(data): any[] {
    let tree: any[] = [];
    data.map((region) => {
      let parent: any = { label: '' };
      parent.label = region.name;
      if (region.subRegions.length != 0) {
        parent.children = [];
        region.subRegions.map((subRegion) => {
          let child: any = { label: '' };
          child.label = subRegion.name;
          if (subRegion.countries.length != 0) {
            child.children = [];
            subRegion.countries.map((cntry) => {
              let cntryChild: any = { label: '' };
              cntryChild.label = cntry.name;
              child.children.push(cntryChild);
              this.countrySearchArray.push(cntryChild);
            });
          }
          parent.children.push(child);
          this.countrySearchArray.push(child);
        });
      }
      tree.push(parent);
      this.countrySearchArray.push(parent);
    });
    return tree;
  }

  showDetails(comp) {
    console.log({ company: comp });
    this.windowService.openWindow(PortfolioCompanyWindowComponent, comp, comp.companyName);
  }

  getPage(event) {
    if (event.first == 0) {
    } else {
      if (this.state.filterMode == true) {
        this.fundService
          .getFilteredPortfolioPage(
            this.searchdate ? this.searchdate.getTime() : null,
            isNil(this.selectedCurrency) ? 1 : this.selectedCurrency,
            this.filter,
            event.first / this.itemsPerPage + 1,
            this.itemsPerPage,
          )
          .subscribe((res) => {
            this.setPage(res['results'], event.first / this.itemsPerPage + 1);
          });
      } else {
        let curr: number;
        if (this.selectedCurrency != undefined) {
          curr = this.selectedCurrency;
        }
        this.dealService
          .getDealPortfoliosByInvestor(
            event.first / this.itemsPerPage + 1,
            this.searchdate ? this.searchdate.getTime() : null,
            curr,
            this.itemsPerPage,
          )
          .subscribe((res) => {
            this.setPage(res['results'], event.first / this.itemsPerPage + 1);
          });
      }
    }
  }

  setPage(data, page) {
    let index: number = (page - 1) * this.itemsPerPage;
    if (this.dealPortfolioList[index] == undefined) {
      data.map((portfolio) => {
        let dealPortfolio: DealPortfolio = new DealPortfolio();
        dealPortfolio.convertToDealPortfolio(portfolio, false);
        this.dealPortfolioList[index] = dealPortfolio;
        index++;
      });
    }
  }

  windowParameters(): any {
    let options: any = {};
    options.width = 1400;
    return options;
  }

  searchDealPortfolios() {
    if (this.state.filterMode == true) {
      this.resetFilters();
    }
    this.totalRecords = 0;
    this.dealService
      .getDealPortfoliosByInvestor(
        null,
        this.searchdate ? this.searchdate.getTime() : null,
        this.selectedCurrency,
        this.itemsPerPage,
      )
      .subscribe((res) => {
        this.totalRecords = res['count'];
        this.dealPortfolioList = [];
        res['results'].map((portfolio) => {
          let dealPortfolio: DealPortfolio = new DealPortfolio();
          dealPortfolio.convertToDealPortfolio(portfolio, false);
          this.dealPortfolioList.push(dealPortfolio);
        });
        this.table.first = 0;
      });
  }

  showFilterSection() {
    // this.filter = new PortfolioFilter();
    this.state.filterOn = !this.state.filterOn;
  }

  filterField(event, field: string) {
    let aux: any[] = [];
    switch (field) {
      case 'funds': {
        this.investorFunds
          .filter((fund) => fund.shortName.toLowerCase().includes(event.query.toLowerCase()))
          .map((filteredFund) => {
            aux.push(filteredFund);
          });
        this.suggestedFunds = [...aux];
        break;
      }
      case 'offices': {
        this.offices
          .filter((office) => office.officeName.toLowerCase().includes(event.query.toLowerCase()))
          .map((filteredOffice) => {
            aux.push(filteredOffice);
          });
        this.suggestedOffices = [...aux];
        break;
      }
      case 'africinvestSectors': {
        this.africinvestSectors
          .filter((afSector) => afSector.value.toLowerCase().includes(event.query.toLowerCase()))
          .map((filteredAfSector) => {
            aux.push(filteredAfSector);
          });
        this.suggestedAfricinvestSectors = [...aux];
        break;
      }
    }
  }

  filterPortfolio() {
    if (!this.state.disabledFundTagFilter) {
      this.filter.fund = [];
      let fund = new AfricinvestEntity();
      fund.id = this.selectedFund;
      this.filter.fund.push(fund);
    }
    this.filter.countries.forEach((country) => {
      country.children = [];
      country.parent = [];
    });
    this.filter.sector.forEach((country) => {
      country.children = [];
      country.parent = [];
    });
    if (this.selectedCountries.length != 0) {
      this.selectedCountries.map((country) => {
        let id: number = this.getCountryId(country.label);
        this.filter.countries.push({ id });
      });
    }
    if (this.selectedSectors.length != 0) {
      this.selectedSectors.map((sector) => {
        let id: number = this.getSectorId(sector.label);
        this.filter.sector.push({ id });
      });
    }
    this.dealPortfolioList = [];
    this.state.filterMode = true;
    this.fundService
      .getFilteredPortfolioPage(
        this.searchdate ? this.searchdate.getTime() : new Date().getTime(),
        isNil(this.selectedCurrency) ? 1 : this.selectedCurrency,
        this.filter,
        1,
        this.itemsPerPage,
      )
      .subscribe((res) => {
        if (!isNil(this.table)) {
          this.table.totalRecords = res['count'];
          this.table.first = 0;
        }
        this.totalRecords = res['count'];
        res['results'].map((entry) => {
          let dealPortfolio: DealPortfolio = new DealPortfolio();
          dealPortfolio.convertToDealPortfolio(entry, false);
          this.dealPortfolioList.push(dealPortfolio);
        });
        this.lastFilterConfig = { ...this.filter };
        let totals: DealPortfolio = new DealPortfolio();
        this.totals = totals.convertToDealPortfolio(res['totals'], true);
        this.totals.held = '';
      });
  }

  getCountryId(country: string): number {
    let id: number;
    this.dbCountries.map((reg) => {
      if (reg.name == country) {
        id = reg.id;
      } else {
        if (reg.subRegions.length != 0) {
          reg.subRegions.map((subReg) => {
            if (subReg.name == country) {
              id = subReg.id;
            } else {
              if (subReg.countries.length != 0) {
                subReg.countries.filter((cntry) => cntry.name == country).map((rescntry) => (id = rescntry.id));
              }
            }
          });
        }
      }
    });
    return id;
  }

  getSectorId(sector: string): number {
    let id: number;
    this.dbSectors.map((sect) => {
      if (sect.name == sector) {
        id = sect.id;
      } else {
        if (sect.groupIdustries.length != 0) {
          sect.groupIdustries.map((grp) => {
            if (grp.name == sector) {
              id = grp.id;
            } else {
              if (grp.industries.length != 0) {
                grp.industries.map((indus) => {
                  if (indus.name == sector) {
                    id = indus.id;
                  } else {
                    if (indus.subIdustries.length != 0) {
                      indus.subIdustries.map((subIndus) => {
                        if (subIndus.name == sector) {
                          id = subIndus.id;
                        }
                      });
                    }
                  }
                });
              }
            }
          });
        }
      }
    });
    return id;
  }

  resetFilters() {
    this.filter = new PortfolioFilter();
    if (this.selectedCountries.length != 0) {
      this.selectedCountries.map((country) => {
        this.countriesComponent.unselectNode(country, this.countriesComponent.countryDatas);
      });
    }
    if (this.selectedSectors.length != 0) {
      this.selectedSectors.map((sect) => {
        this.sectorsComponent.unselectNode(sect, this.sectorsComponent.countryDatas);
      });
    }
  }

  exportPortfolios() {
    let params: any = {};
    params.date = !isNil(this.searchdate) ? this.searchdate : new Date().getTime();
    params.fcy = isNil(this.selectedCurrency) ? 1 : this.selectedCurrency;
    if (this.lastFilterConfig.fund.length == 0) {
      this.lastFilterConfig.fund = [...this.investorFunds];
    }
    params.filter = this.lastFilterConfig;
    this.fundService.exportFilteredPortfolios(params).subscribe((res) => {
      this.fundService.downloadFile(res['id']).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, 'Portfolios.csv');
      });
    });
  }
}
