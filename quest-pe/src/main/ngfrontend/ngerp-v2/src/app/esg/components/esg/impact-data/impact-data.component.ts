import { Component, ComponentFactoryResolver, ElementRef, OnInit, Renderer2, ViewChild } from '@angular/core';
import { BankingImpactComponent } from './banking-impact/banking-impact.component';
import { ClassicImpactComponent } from './classic-impact/classic-impact.component';
import { InsuranceImpactComponent } from './insurance-impact/insurance-impact.component';
import { EsgService } from '../../../services/esg.service';
import { NotificationStatusEnum, EntityAuditEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Table } from 'primeng/table';
import { isNil } from 'lodash';
import { ComparatorConstants } from 'src/app/portfolio/models/comparator-constants';
import { ImpactDataFilter } from '../../../models/impact-data-filter';
import { SearchService } from 'src/app/utils/services/search.service';
import { ConfirmationDialogService, DynamicWindowComponent, WindowConfigService, WindowService } from 'window-lib';
import { DETAIL_IMPACT_DATA_CONFIG } from '../../../esg.config';
import { CountriesTreeDirective, FilterService, AuditComponent } from 'utils-lib';
import { noop } from 'rxjs';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from '../../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';
import { SavedSearchComponent } from '../../../../utils/modules/saved-search/components/saved-search/saved-search.component';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-impact-data',
  templateUrl: './impact-data.component.html',
  styleUrls: ['./impact-data.component.css'],
  providers: [],
})
export class ImpactDataComponent extends AuditComponent implements OnInit {
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;
  @ViewChild('dt', { static: true }) table: Table;
  @ViewChild('countriesTree') countriesTree: CountriesTreeDirective;
  totalRecords: number;
  nbOfRows: number = 20;
  data: any = { operationOrigin: 'pipeline' };
  dealId: number = -1;
  companyId: number = -1;
  impactDataList: any[] = [];
  financialSector: string;
  companyParams: any;
  company: any;
  cols: any[] = [];
  removeImpact: boolean = false;
  operationOrigin: string;
  filterOn: boolean = false;
  sortParam: any = null;
  sortParams: any[] = [];
  filteredSortParam: any[];
  filterMode: boolean = false;
  filteredCompanies: any[];
  yearsFrom: any[] = [];
  filteredYearFrom: any[] = [];
  yearsTo: any[] = [];
  filteredYearTo: any[] = [];
  filteredFunds: any[] = [];
  dbCountries: any[] = [];
  countries: any[] = [];
  filter: ImpactDataFilter = new ImpactDataFilter();
  window: DynamicWindowComponent;
  filterWord: string;
  globalFilterFields: any[] = ['company.name', 'financialSector.value', 'year', 'currency.name'];
  filterFields: any[] = ['financialSector.value', 'year', 'currency.name'];
  uploadOn: boolean = false;
  ID: string;
  hasUpdateAccess: boolean = true;
  headers: any;
  translateData: any;
  details: any;
  protected readonly location = location;

  constructor(
    private translateService: TranslateService,
    private esgService: EsgService,
    private windowConfigService?: WindowConfigService,
    private windowService?: WindowService,
    private cfr?: ComponentFactoryResolver,
    private globalMessageService?: GlobalMessageService,
    private confirmationDialogService?: ConfirmationDialogService,
    private searchService?: SearchService,
    private componentFactoryResolver?: ComponentFactoryResolver,
    private filterService?: FilterService,
    public featureToggleService?: FeatureToggleService,
    sharedService?: SharedAuditService,
    private renderer?: Renderer2,
    private elementRef?: ElementRef,
  ) {
    super(sharedService);
    this.translateService.get('TABLE').subscribe((res) => {
      this.headers = res;
    });
    this.translateService.get('DELETION').subscribe((res) => {
      this.translateData = res;
    });
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });

    this.sortParams = [
      { label: 'Default sort', value: 'creationDate' },
      { label: 'Company Name', value: 'company.shortName' },
    ];
    this.esgService.getUpdateNotification().subscribe((_) => {
      this.getImpactsList();
    });
    this.esgService.getCloseWindowNotification().subscribe((_) => {
      this.closeWindow();
    });
    this.ID = this.generateID();

    this.cols = [{ header: 'Type' }, { header: this.headers.YEAR }, { header: this.headers.CURRENCY }];
  }

  ngOnInit() {
    this.operationOrigin = this.data.operationOrigin;
    switch (this.operationOrigin) {
      case 'pipeline': {
        this.getCompanyParameters();
        this.getCompanyName();
        this.getImpactsList();
        break;
      }
      case 'portfolio': {
        this.getPortfolioImpactsList();
        this.getImpactsParameters();
        break;
      }
      case 'company': {
        this.getCompanyParameters();
        this.getImpactsList();
        break;
      }
    }
    this.yearsFrom = ComparatorConstants.YEARS;
    this.yearsTo = ComparatorConstants.YEARS;
  }

  getPortfolioImpactsList() {
    this.esgService.getPortfolioImpactsList(20, 1, null).subscribe((res) => {
      this.impactDataList = res.results;
      this.totalRecords = res.count;
    });
  }

  resetFilters() {
    this.savedSearch.selectedSearch = null;
    this.filter = new ImpactDataFilter();
    this.filter.filterYearFrom = null;
    this.filter.filterYearTo = null;
  }

  filterImpactData() {
    this.updateFilter();
    this.filter.firstYear = this.filter.filterYearFrom?.value;
    this.filter.lastYear = this.filter.filterYearTo?.value;
    console.log(this.filter.firstYear);
    this.esgService.getFilteredImpacts(1, this.nbOfRows, this.filter).subscribe((res) => {
      this.filterMode = true;
      this.totalRecords = res.count;
      this.table.totalRecords = res.count;
      this.table.first = 0;
      this.impactDataList = [];
      this.setPage(res['results'], 1);
    });
  }

  updateFilter() {
    // this.filter.firstYear = !isNil(this.filterYearFrom) ? this.filterYearFrom.value : null;
    // this.filter.lastYear = !isNil(this.filterYearTo) ? this.filterYearTo.value : null;
  }

  getImpactsParameters() {
    this.esgService.getImpactParameter().subscribe((res) => {
      this.dbCountries = res['countries'];
      this.countries = this.createCountryTree(res['countries']);
    });
  }

  createCountryTree(data: any) {
    let locations: any[] = [];
    data
      .filter((region) => region.active == true)
      .map((region) => {
        let parent: any = { label: '' };
        if (region.subRegions.length == 0) {
          parent.label = region.name;
        } else {
          parent = this.getChildCountries(region);
          parent.label = region.name;
        }
        locations.push(parent);
      });
    return locations;
  }

  getChildCountries(region) {
    let parent: any = { label: '' };
    parent.children = [];
    parent.id = region.id;
    region.subRegions
      .filter((subRegion) => subRegion.active == true)
      .map((child) => {
        let childF: any = { label: '' };
        childF.id = child.id;
        childF.children = [];
        if (child.countries.length == 0) {
          childF.label = child.name;
        } else {
          child.countries
            .filter((country) => country.active == true)
            .map((subCountry) => {
              let aux: any = { label: '' };
              aux.label = subCountry.name;
              aux.id = subCountry.id;
              childF.children.push(aux);
            });
          childF.label = child.name;
        }
        parent.children.push(childF);
      });
    return parent;
  }

  onSortParamSelect(event) {
    this.filterMode = false;
    this.impactDataList = [];
    this.esgService.getPortfolioImpactsList(this.nbOfRows, 1, this.sortParam.value).subscribe((res) => {
      setTimeout(() => {
        this.totalRecords = res.count;
        this.table.totalRecords = res.count;
      }, 100);
      this.table.first = 0;
      this.impactDataList = [...res.results];
    });
  }

  searchSortParam(event) {
    this.filteredSortParam = [];
    this.sortParams.map((param) => {
      if (param.label.toLowerCase().includes(event.query.toLowerCase())) {
        this.filteredSortParam.push(param);
      }
    });
  }

  onClear(field: string) {
    switch (field) {
      case 'SortParam': {
        this.sortParam = null;
        break;
      }
      case 'YearFrom': {
        this.filter.filterYearFrom = null;
        break;
      }
      case 'YearTo': {
        this.filter.filterYearTo = null;
        break;
      }
    }
  }

  search(event, field: string) {
    switch (field) {
      case 'Company': {
        this.searchService.searchCompanies(event.query.toLowerCase()).subscribe((res) => {
          this.filteredCompanies = [...res];
        });
        break;
      }
      case 'YearFrom': {
        let aux: any[] = [];
        this.yearsFrom
          .filter((year) => year.label.toLowerCase().includes(event.query.toLowerCase()))
          .map((resYear) => {
            aux.push(resYear);
          });
        this.filteredYearFrom = [...aux];
        break;
      }
      case 'YearTo': {
        let aux: any[] = [];
        this.yearsTo
          .filter((year) => year.label.toLowerCase().includes(event.query.toLowerCase()))
          .map((resYear) => {
            aux.push(resYear);
          });
        this.filteredYearTo = [...aux];
        break;
      }
      case 'Fund': {
        this.searchService.searchFunds(event.query.toLowerCase()).subscribe((res) => {
          this.filteredFunds = [...res];
        });
        break;
      }
    }
  }

  showFilterSection() {
    this.filterOn = !this.filterOn;
  }

  getImpactsList() {
    if (!isNil(this.dealId)) {
      this.esgService.getImpactsList(this.dealId).subscribe((res) => {
        this.impactDataList = res;
      });
    } else {
      this.esgService.getCompanyImpactsList(this.companyId).subscribe((res) => {
        this.impactDataList = res;
      });
    }
  }

  getCompanyParameters() {
    if (!isNil(this.dealId)) {
      this.esgService.getCompanyParameters(this.dealId).subscribe((res) => {
        this.companyParams = res;
        if (res.financialSector != null) this.financialSector = res.financialSector.value;
      });
    } else {
      this.esgService.getParametersByCompany(this.companyId).subscribe((res) => {
        this.companyParams = res;
        this.financialSector = res.financialSector.value;
      });
    }
  }

  getCompanyName() {
    this.esgService.getCompanyName(this.dealId).subscribe((res) => (this.company = res));
  }

  createImpactComponents(criteria: string, operation: string, ImpactId: number = null, index?: number) {
    let data: any = {};
    data.dealId = this.dealId;
    data.companyId = this.companyId;
    data.operation = operation;
    data.impactId = ImpactId;
    data.companyParams = this.companyParams;
    data.company = this.company;
    switch (criteria) {
      case 'Banking': {
        this.windowService
          .openWindowDeprecated(
            BankingImpactComponent,
            data,
            this.windowConfigService.createConfig(DETAIL_IMPACT_DATA_CONFIG, `${operation} Banking Impact`),
          )
          .then((bankingWindow) => {
            this.window = bankingWindow;
            this.window.onDataChange.subscribe((data) => {
              if (data.navigationOption) {
                this.createImpactComponents(data.result.financialSector, 'edit', data.result.id);
              } else if (isNil(index) || data.isDuplicated) {
                this.impactDataList.push(data.result);
              } else {
                this.impactDataList[index] = data.result;
              }
            });
          });
        break;
      }
      case 'Classic': {
        this.windowService
          .openWindowDeprecated(
            ClassicImpactComponent,
            data,
            this.windowConfigService.createConfig(DETAIL_IMPACT_DATA_CONFIG, `${operation} Classic Impact`),
          )
          .then((classicWindow) => {
            this.window = classicWindow;
            this.window.onDataChange.subscribe((data) => {
              if (data.navigationOption) {
                this.createImpactComponents(data.result.financialSector, 'edit', data.result.id);
              } else if (isNil(index) || data.isDuplicated) {
                this.impactDataList.push(data.result);
              } else {
                this.impactDataList[index] = data.result;
              }
            });
          });
        break;
      }
      case 'Insurance': {
        console.log('case insurance!!');
        this.windowService
          .openWindowDeprecated(
            InsuranceImpactComponent,
            data,
            this.windowConfigService.createConfig(DETAIL_IMPACT_DATA_CONFIG, `${operation} Insurance Impact`),
          )
          .then((insuranceWindow) => {
            this.window = insuranceWindow;
            this.window.onDataChange.subscribe((data) => {
              if (data.navigationOption) {
                this.createImpactComponents(data.result.financialSector, 'edit', data.result.id);
              } else if (isNil(index) || data.isDuplicated) {
                this.impactDataList.push(data.result);
              } else {
                this.impactDataList[index] = data.result;
              }
            });
          });
        break;
      }
    }
  }

  closeWindow() {
    console.log('triggeredClose');
    this.window.display = false;
    this.windowService.removeFromActiveWindow(this.window);
  }

  addImpact() {
    if (isNil(this.financialSector)) {
      this.confirmationDialogService.displayAlertModal(
        'Financial/ESG Sector under Profile > Overview > Company Profile > Financial/ESG Sector is unfilled',
      );
    } else {
      this.createImpactComponents(this.financialSector, 'add', null);
    }
  }

  editImpact(impact: any, index: number) {
    this.createImpactComponents(impact.financialSector.value, 'edit', impact.id, index);
  }

  viewHistory(impact?) {
    const title = 'Revisions';
    const data = { entity: impact, entityName: EntityAuditEnum.IMPACT_DATA };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  deleteImpact(impactId) {
    this.confirmationDialogService.displayConfirmModal(this.translateData.DELETE_IMPACT).subscribe(() => {
      this.esgService.removeImpact(impactId).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          this.details.IMPACT_DELETED,
        );
        this.getImpactsList();
      });
    });
  }

  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.impactDataList;
      this.table.totalRecords = this.totalRecords;
    }
    if (!this.filterMode) {
      this.esgService
        .getPortfolioImpactsList(
          this.nbOfRows,
          event.first / this.nbOfRows + 1,
          !isNil(this.sortParam) ? this.sortParam.value : null,
        )
        .subscribe((res) => {
          this.setPage(res['results'], event.first / this.nbOfRows + 1);
        });
    } else {
      this.esgService
        .getFilteredImpacts(event.first / this.nbOfRows + 1, this.nbOfRows, this.filter)
        .subscribe((res) => {
          this.impactDataList = [];
          this.setPage(res['results'], event.first / this.nbOfRows + 1);
        });
    }
  }

  setPage(data, page) {
    let index: number = (page - 1) * this.nbOfRows;
    if (this.impactDataList[index] == undefined) {
      data.map((impactData) => {
        this.impactDataList[index] = impactData;
        index++;
      });
    }
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateImpacts: any[] = this.table.first != 0 ? this.impactDataList.slice(0, this.table.first) : [];
      let page: any[] = this.impactDataList.slice(this.table.first, this.table.first + this.nbOfRows);
      let filteredObjects: any[] = this.filterService.filter(
        page,
        this.data.operationOrigin == 'portfolio' ? this.globalFilterFields : this.filterFields,
        this.filterWord,
      );
      filteredObjects.map((entry) => {
        duplicateImpacts.push(entry);
      });
      this.table.value = duplicateImpacts;
      this.table.totalRecords = this.totalRecords;
    } else {
      this.table.value = this.impactDataList;
      this.table.totalRecords = this.totalRecords;
    }
  }

  generateID() {
    return `_${Math.random().toString(36).substr(2, 9)}`;
  }

  showUploadSection() {
    this.uploadOn = !this.uploadOn;
  }

  editDblClickEventHandler(impact, rowIndex) {
    this.hasUpdateAccessOperation() ? this.editImpact(impact, rowIndex) : noop();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  setFormValue(event: any) {
    this.filter = event;
    this.countriesTree.resetTree();
    this.countriesTree.selectNodeOfSavedSearch(event.locations.map((elem) => elem.id));
  }

  closeSideBar() {
    this.filterOn = false;
  }
}
