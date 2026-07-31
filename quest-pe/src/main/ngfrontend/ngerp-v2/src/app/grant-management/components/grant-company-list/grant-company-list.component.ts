import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CompanyDetails } from 'models-lib';
import { TableDirective, MEDIUM } from 'utils-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { GrantCompanyService } from '../../services/grant-company.service';
import { WindowService, WindowConfigService } from 'window-lib';
import { TranslateService } from '@ngx-translate/core';
import { GrantCompanyTableConfig } from '../../grant-company-table.config';
import { CompanyDetailsComponent } from 'src/app/company/components/company-details/company-details/company-details.component';

@Component({
  selector: 'app-grant-company-list',
  templateUrl: './grant-company-list.component.html',
  styleUrls: ['./grant-company-list.component.css'],
})
export class GrantCompanyListComponent implements OnInit {
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();
  tableDirective: TableDirective;
  companies: CompanyDetails[] = [];
  tableUtil: TableUtil;
  translationData: any;
  showSearchBar = false;
  translatedData: any;

  constructor(
    private companyService: GrantCompanyService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private translate: TranslateService,
  ) {
    this.getTranslatedLabels();
  }

  ngOnInit(): void {
    this.initializeTableUtil();
  }

  private initializeTableUtil() {
    this.tableUtil = new TableUtil(
      this.data && this.data.id ? this.initializeTableWithPromoter() : this.initializeTableWithoutPromoter(),
      this.companyService.getGrantCompanyTableColumns,
      null,
      GrantCompanyTableConfig.getGrantCompanyFieldMapping(),
    );
  }

  private initializeTableWithPromoter() {
    this.companyService.promoterId = this.data.id;
    return this.companyService.loadCompaniesPageByPromoter;
  }

  private initializeTableWithoutPromoter() {
    this.showSearchBar = true;
    return this.companyService.loadCompaniesPage;
  }

  getTranslatedLabels() {
    this.translate.get('GRANT').subscribe((res) => {
      this.translatedData = res;
    });
  }

  editDblClickEventHandler(company: CompanyDetails) {
    this.windowService
      .openWindow(
        CompanyDetailsComponent,
        company,
        this.windowConfigService.createConfig(MEDIUM, this.translatedData.COMPANY_DETAILS),
      )
      .then(() => {});
  }
}
