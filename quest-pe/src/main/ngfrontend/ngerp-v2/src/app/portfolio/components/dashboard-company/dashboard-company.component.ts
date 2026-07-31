import { Component, OnInit, ViewChild } from '@angular/core';
import { DashboardCompanyService } from '../../services/dashboard-company.service';
import { saveAs } from 'file-saver';
import { NotificationStatusEnum, TableFilterConfig } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { CompanyDetailsComponent } from '../../../company/components/company-details/company-details/company-details.component';
import { COMPANY_DEAL_CONFIG } from '../../../pipeline/pipeline.config';
import { WindowService, WindowConfigService } from 'window-lib';
import { DASHBOARD_COMPANIES_FILTER_FIELDS } from '../../portfolio.config';
import { filter } from 'rxjs/operators';
import { Table } from 'primeng/table';

@Component({
  selector: 'app-dashboard-company',
  templateUrl: './dashboard-company.component.html',
  styleUrls: ['./dashboard-company.component.css'],
})
export class DashboardCompanyComponent implements OnInit {
  @ViewChild('ct', { static: true }) table: Table;

  companies: any[];
  itemsPerPage: number = 10;
  totalRecords: number;

  filterConfig: TableFilterConfig = new TableFilterConfig();

  constructor(
    private dashboardCompanyService: DashboardCompanyService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {
    this.filterConfig = new TableFilterConfig();
  }

  ngOnInit() {
    this.dashboardCompanyService.getDashboardCompanies(20, 1, 3).subscribe((res) => {
      console.log(res);
      this.totalRecords = res['count'];
      this.companies = res['results'];
      this.filterConfig.setConfig(this.table, this.companies, DASHBOARD_COMPANIES_FILTER_FIELDS);
    });
  }

  editCompany(company) {
    this.windowService.openWindowDeprecated(
      CompanyDetailsComponent,
      company,
      this.windowConfigService.createConfig(COMPANY_DEAL_CONFIG, company.shortName),
    );
  }

  getPage(event) {
    if (event.first == 0) {
    } else {
      this.dashboardCompanyService.getDashboardCompanies(20, event.first / 20 + 1, 3).subscribe((res) => {
        this.setPage(res['results'], event.first / 20 + 1);
      });
    }
  }
  setPage(data, page) {
    let index: number = (page - 1) * 20;
    if (this.companies[index] == undefined) {
      data.map((cmp) => {
        this.companies[index] = cmp;
        index++;
      });
    }
  }

  downloadFile(fileId, fileName) {
    this.dashboardCompanyService.downloadFile(fileId).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, fileName);
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        '`Document had been downloaded`',
        'Success',
      );
    });
  }
}
