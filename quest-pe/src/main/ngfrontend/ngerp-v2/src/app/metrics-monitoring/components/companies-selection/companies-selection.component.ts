import { Component, OnInit, Output } from '@angular/core';
import { Company } from '../../../company/models/company';
import { WindowConfigService, WindowService, Window } from 'window-lib';
import { CompanyService } from '../../../company/services/company.service';
import { isNil } from 'lodash';
import { UntypedFormBuilder } from '@angular/forms';
import { BehaviorSubject } from 'rxjs';
import { DealService } from '../../../deal/services/deal.service';
import { SearchService } from '../../../utils/services/search.service';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';

@Component({
  selector: 'app-companies-selection',
  templateUrl: './companies-selection.component.html',
  styleUrls: ['./companies-selection.component.css'],
})
export class CompaniesSelectionComponent extends Window implements OnInit {
  companiesPage: any[] = [];
  pTableColumns: any[] = [
    { header: 'Company' },
    { header: 'Sector(s)' },
    { header: 'Region' },
    { header: 'Currency' },
    { header: 'Office' },
  ];
  pTablePaginator: { pageSize: any; totalRecords: any } = { pageSize: 20, totalRecords: 0 };
  isAllSelected: boolean = true;
  @Output() selection: { selected: any[]; unselected: any[] } = { selected: [], unselected: [] };
  filterForm = this.formBuilder.group({
    funds: [[]],
    sectors: [[]],
    regions: [[]],
    officesInCharge: [[]],
    internalSectors: [[]],
  });
  filterParams: any;
  filterBehaviorSubject: BehaviorSubject<CompanyFilter | null> = new BehaviorSubject<CompanyFilter | null>(
    new CompanyFilter(null),
  );
  isFilterDisplayed: boolean = false;
  // if boolean isSelectedAll true then we are interested in the unselected attribute as output, vice versa.
  constructor(
    public searchService: SearchService,
    private dealService: DealService,
    private formBuilder: UntypedFormBuilder,
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    private companyService: CompanyService,
    private parameterStorageService: ParameterStorageService,
  ) {
    super();
  }

  filter() {
    this.filterBehaviorSubject.next(new CompanyFilter(this.filterForm.value));
    this.loadCompaniesFirstPage(this.filterBehaviorSubject.getValue());
  }
  resetFilter() {
    this.filterForm.patchValue({ funds: [], sectors: [], regions: [], officesInCharge: [], internalSectors: [] });
    this.filter();
  }

  private static setIsSelected(results: any[], value: boolean) {
    results.forEach((company) => {
      company['isSelected'] = value;
    });
    return results;
  }

  ngOnInit() {
    this.filterParams = this.parameterStorageService.dealFilterParameters;
    this.selection = this.data.selectedCompanies;
    this.loadCompaniesFirstPage(this.filterBehaviorSubject.getValue());
  }

  private loadCompaniesFirstPage(filter: CompanyFilter) {
    this.companyService
      .getSuggestionsForMetricsMonitoring({ pageNumber: 1, pageSize: 20 }, filter)
      .subscribe((res: { results: any[]; count: number }) => {
        if (this.selection.selected.length == 0 && this.selection.unselected.length == 0) {
          this.companiesPage = CompaniesSelectionComponent.setIsSelected(res.results, this.isAllSelected);
        } else if (this.selection.selected.length > 0) {
          this.isAllSelected = false;
          this.companiesPage = CompaniesSelectionComponent.setIsSelected(res.results, this.isAllSelected);
          this.companiesPage
            .filter((company) => {
              return this.selection.selected.some((selected) => selected.id == company.id);
            })
            .forEach((row) => {
              row['isSelected'] = true;
            });
        } else if (this.selection.unselected.length > 0) {
          this.isAllSelected = true;
          this.companiesPage = CompaniesSelectionComponent.setIsSelected(res.results, this.isAllSelected);
          this.companiesPage
            .filter((company) => {
              return this.selection.unselected.some((unselected) => unselected.id == company.id);
            })
            .forEach((row) => {
              row['isSelected'] = false;
            });
        }
        this.pTablePaginator.totalRecords = res.count;
      });
  }

  getPage(event) {
    if (event.first == 0) {
    } else {
      this.companyService
        .getSuggestionsForMetricsMonitoring(
          {
            pageNumber: event.first / this.pTablePaginator.pageSize + 1,
            pageSize: this.pTablePaginator.pageSize,
          },
          { funds: [], sectors: [], regions: [], officesInCharge: [], internalSectors: [] },
        )
        .subscribe((res) => {
          CompaniesSelectionComponent.setIsSelected(res.results, this.isAllSelected);
          this.setPage(res['results'], event.first / this.pTablePaginator.pageSize + 1);
          if (this.selection.selected.length > 0) {
            this.companiesPage
              .filter((company) => {
                return this.selection.selected.some((selected) => selected.id == company.id);
              })
              .forEach((row) => {
                row['isSelected'] = true;
              });
          }

          if (this.selection.unselected.length > 0) {
            this.companiesPage
              .filter((company) => {
                return this.selection.unselected.some((unselected) => unselected.id == company.id);
              })
              .forEach((row) => {
                row['isSelected'] = false;
              });
          }
        });
    }
  }
  setPage(data, page) {
    let index: number = (page - 1) * this.pTablePaginator.pageSize;
    if (this.companiesPage[index] == undefined) {
      data.map((company) => {
        this.companiesPage[index] = company;
        index++;
      });
    }
  }

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    this.selection = { selected: [], unselected: [] };
    if (this.isAllSelected) {
      this.selection.unselected = this.companiesPage
        .filter((company) => !company.isSelected)
        .map((company) => {
          return { id: company.id, name: company.name };
        });
    } else {
      this.selection.selected = this.companiesPage
        .filter((company) => company.isSelected)
        .map((company) => {
          return { id: company.id, name: company.name };
        });
    }
    this.dataChangeEvent.emit(this.selection);
    this.closeEvent.emit();
  }

  concatSectors(sectors) {
    let result = '';
    if (!isNil(sectors) && sectors.length !== 0) {
      sectors.map((sector) => {
        let sectorName = `${sector.sectorDto.name}.` + `\n`;
        result += sectorName;
      });
    } else {
      result = '-';
    }
    return result;
  }

  onClickFilterHandler() {
    this.isFilterDisplayed = !this.isFilterDisplayed;
  }

  onIsAllSelectedChange(value: boolean) {
    this.isAllSelected = value;
    CompaniesSelectionComponent.setIsSelected(this.companiesPage, value);
  }
}
class CompanyFilter {
  funds: any[] = [];
  sectors: any[] = [];
  regions: any[] = [];
  officesInCharge: any[] = [];
  internalSectors: any[] = [];

  constructor(value: CompanyFilter) {
    if (!isNil(value)) {
      this.funds = value.funds.map((fund) => fund.id);
      this.sectors = value.sectors.map((sector) => sector.id);
      this.regions = value.regions.map((region) => region.id);
      this.officesInCharge = value.officesInCharge.map((office) => office.id);
      this.internalSectors = value.internalSectors.map((internalSector) => internalSector.id);
    }
  }
}
