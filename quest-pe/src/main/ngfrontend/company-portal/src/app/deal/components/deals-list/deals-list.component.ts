import { Component, OnInit, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import { WindowConfigService, WindowService } from 'window-lib';

import { TASKS_STATUS_HISTORY_CONFIG } from '../../../task/tasks-config';
import { isNil } from 'lodash';
import { PageRequest } from '../../../utils/models/page-request';
import { DealService } from '../../services/deal.service';
import { TranslateService } from '@ngx-translate/core';
import { DealStatusHistoryComponent } from '../deal-status-history/deal-status-history.component';
import { CustomAboutDealComponent } from '../custom-about-deal/custom-about-deal.component';
import { CustomAboutCompanyComponent } from '../../../company/components/custom-about-company/custom-about-company.component';
import { CONFIG } from '../../../../environments/overviewFieldsConfig';
import { LARGE } from 'utils-lib';

@Component({
  selector: 'app-deals-list',
  templateUrl: './deals-list.component.html',
  styleUrls: ['./deals-list.component.css'],
})
export class DealsListComponent implements OnInit {
  @ViewChild('Table') table: Table;
  dealsList: any[];
  nbOfRows = 20;
  totalRecords: any;
  currentPage = { first: 0, rows: 20 };
  dataNotFound = false;
  details: any;
  fieldSetsWithRelatedFields: any = {};
  overviewFieldsConfig: any = CONFIG.FieldSetsConfig;
  constructor(
    private translateService: TranslateService,
    private dealService: DealService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });

    this.fieldSetsWithRelatedFields = JSON.parse(JSON.stringify(this.overviewFieldsConfig));
  }

  ngOnInit() {
    this.getAllDeals();
  }

  addDeal() {
    this.windowService
      .openWindow(CustomAboutDealComponent, null, this.windowConfigService.createConfig(LARGE, 'Add new Deal'))
      .then((addWindow) => {
        addWindow.onDataChange.subscribe(() => {
          addWindow.onClose.subscribe((res) => {
            this.windowService.removeFromActiveWindow(addWindow);
            this.onPageChange(this.currentPage);
          });
        });
      });
  }

  showDealDetails(deal: any) {
    if (deal.companyDetails.statusOpportunity === 'REVALIDATION') {
      const data = {
        company: deal.companyDetails,
        isEditable: deal.companyDetails.statusOpportunity === 'REVALIDATION',
        displayProceedToDealBtn: true,
        isRevalidation: deal.companyDetails.statusOpportunity === 'REVALIDATION',
      };
      this.windowService
        .openWindow(
          CustomAboutCompanyComponent,
          data,
          this.windowConfigService.createConfig(LARGE, deal.companyDetails.name),
        )
        .then((addWindow) => {
          addWindow.onDataChange.subscribe(() => {
            addWindow.onClose.subscribe((res) => {
              this.windowService.removeFromActiveWindow(addWindow);
              this.onPageChange(this.currentPage);
            });
          });
        });
    } else if (deal.statusOpportunity === 'REVALIDATION') {
      const data = { company: deal.companyDetails, deal, isRevalidationDeal: true, isEditable: true };
      this.windowService
        .openWindow(
          CustomAboutDealComponent,
          data,
          this.windowConfigService.createConfig(LARGE, deal.companyDetails.name),
        )
        .then((addWindow) => {
          addWindow.onDataChange.subscribe(() => {
            addWindow.onClose.subscribe((res) => {
              this.windowService.removeFromActiveWindow(addWindow);
              this.onPageChange(this.currentPage);
            });
          });
        });
    } else {
      const data = { company: deal.companyDetails, deal, isEditable: false, fromTaskOpportunity: false };
      this.windowService
        .openWindow(
          CustomAboutDealComponent,
          data,
          this.windowConfigService.createConfig(LARGE, deal.companyDetails.name),
        )
        .then((addWindow) => {
          addWindow.onDataChange.subscribe(() => {
            addWindow.onClose.subscribe((res) => {
              this.windowService.removeFromActiveWindow(addWindow);
              this.onPageChange(this.currentPage);
            });
          });
        });
    }
  }

  getDealFund(deal: any) {
    const firstInvestmentEntity = deal.firstInvestmentEntity?.investmentEntity;
    const secondInvestmentEntity = deal.secondInvestmentEntity?.investmentEntity;

    if (!isNil(firstInvestmentEntity) || !isNil(secondInvestmentEntity)) {
      const firstInvestment = firstInvestmentEntity?.name ? firstInvestmentEntity?.name : '';
      const secondInvestment = secondInvestmentEntity?.name ? secondInvestmentEntity?.name : '';
      return `${firstInvestment} . ${secondInvestment}`;
    }
    return this.details.FUND_NOT_SPECIFIED;
  }
  showDealStatusHistory(id) {
    this.windowService.openWindow(DealStatusHistoryComponent, { dealId: id }, TASKS_STATUS_HISTORY_CONFIG);
  }

  async getAllDeals() {
    this.dealsList = [];
    if (!isNil(this.table)) {
      this.table.first = 0;
    }

    await this.dealService
      .getAllDeals(new PageRequest(1, this.nbOfRows))
      .toPromise()
      .then((res) => {
        res.results.map((deal) => {
          this.dealsList.push(deal);
        });
        this.totalRecords = res.count;
        this.dataNotFound = this.totalRecords == 0;
      });
  }
  getCompanySectorNames(deal: any): string {
    if (deal.companyDetails && deal.companyDetails.companySector && deal.companyDetails.companySector.length > 0) {
      return deal.companyDetails.companySector.map((sector) => sector.name).join(', ');
    }
    return '';
  }

  onPageChange(event) {
    this.currentPage = event;
    this.dealService.getAllDeals(new PageRequest(event.first / this.nbOfRows + 1, this.nbOfRows)).subscribe((res) => {
      this.setPage(res['results']);
      this.dataNotFound = res.count == 0;
    });
  }
  setPage(data) {
    this.dealsList = [];
    data.map((company) => {
      this.dealsList.push(company);
    });
  }
}
