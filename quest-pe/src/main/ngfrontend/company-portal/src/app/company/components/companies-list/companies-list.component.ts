import { Component, OnInit, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import { isNil } from 'lodash';
import { CompanyService } from '../../services/company.service';
import { PageRequest } from '../../../utils/models/page-request';
import { Company } from 'models-lib';
import { WindowService, WindowConfigService } from 'window-lib';
import { TaskStatusDetailsComponent } from '../../../task/components/task-status-details/task-status-details.component';
import { TASKS_STATUS_HISTORY_CONFIG } from '../../../task/tasks-config';
import { CompanyStatusHistoryComponent } from '../company-status-history/company-status-history.component';
import { CustomAboutCompanyComponent } from '../custom-about-company/custom-about-company.component';
import { LARGE } from 'utils-lib';

@Component({
  selector: 'app-companies-list',
  templateUrl: './companies-list.component.html',
  styleUrls: ['./companies-list.component.css'],
})
export class CompaniesListComponent implements OnInit {
  @ViewChild('Table') table: Table;
  companiesList: Company[];
  nbOfRows: number = 20;
  totalRecords: any;
  currentPage = { first: 0, rows: 20 };
  dataNotFound = false;

  constructor(
    private companyService: CompanyService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {}

  ngOnInit() {
    this.getAllCompanies();
  }

  addCompany() {
    this.windowService
      .openWindow(CustomAboutCompanyComponent, null, this.windowConfigService.createConfig(LARGE, 'Add new Company'))
      .then((addWindow) => {
        addWindow.onDataChange.subscribe(() => {
          addWindow.onClose.subscribe((res) => {
            this.windowService.removeFromActiveWindow(addWindow);
            this.onPageChange(this.currentPage);
          });
        });
      });
  }

  showCompanyDetails(company: any) {
    let data = {
      isEditCompany: true,
      company,
      fromTaskOpportunity: false,
      isEditable: company.statusOpportunity === 'REVALIDATION',
      displayProceedToDealBtn: false,
      isRevalidation: company.statusOpportunity === 'REVALIDATION',
    };
    this.windowService
      .openWindow(CustomAboutCompanyComponent, data, this.windowConfigService.createConfig(LARGE, company.name))
      .then((addWindow) => {
        addWindow.onDataChange.subscribe(() => {
          addWindow.onClose.subscribe((res) => {
            this.windowService.removeFromActiveWindow(addWindow);
            this.onPageChange(this.currentPage);
          });
        });
      });
  }

  showCompanyStatusHistory(id) {
    this.windowService.openWindow(CompanyStatusHistoryComponent, { companyId: id }, TASKS_STATUS_HISTORY_CONFIG);
  }

  async getAllCompanies() {
    this.companiesList = [];
    if (!isNil(this.table)) {
      this.table.first = 0;
    }

    await this.companyService
      .getAllCompanies(new PageRequest(1, this.nbOfRows))
      .toPromise()
      .then((res) => {
        res.results.map((company) => {
          this.companiesList.push(company);
        });
        this.totalRecords = res.count;
        this.dataNotFound = this.totalRecords == 0;
      });
  }

  onPageChange(event) {
    this.currentPage = event;
    this.companyService
      .getAllCompanies(new PageRequest(event.first / this.nbOfRows + 1, this.nbOfRows))
      .subscribe((res) => {
        this.setPage(res['results']);
        this.dataNotFound = res.count == 0;
      });
  }
  setPage(data) {
    this.companiesList = [];
    data.map((company) => {
      this.companiesList.push(company);
    });
  }
}
