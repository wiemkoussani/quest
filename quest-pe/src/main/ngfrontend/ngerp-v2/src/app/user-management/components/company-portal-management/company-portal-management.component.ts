import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit, ViewChild } from '@angular/core';
import { Company, EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { UsersService } from '../../services/users.services';
import { Table } from 'primeng/table';
import { CompanyportalmanagmentService } from '../../services/company-portal-management.services';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUNDRAISING,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { isNil } from 'lodash';
import { SearchService } from '../../../utils/services/search.service';
import { FilterService, ImgUtilsService } from 'utils-lib';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { ADD_INVESTOR_PORTAL, USER_HISTORY_CONFIG } from '../../user-management.config';
import { CompanyPortalManagementAddEditComponent } from '../company-portal-management-add-edit/company-portal-management-add-edit.component';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { UserPortalHistoryComponent } from '../user-portal-history/user-portal-history.component';
import { ReceiverMailTypeEnum } from '../../models/receiver-mail-type.enum';
import { OverlayPanel } from 'primeng/overlaypanel';

@Component({
  selector: 'app-companyportalmanagement',
  templateUrl: './company-portal-management.component.html',
  styleUrls: ['./company-portal-management.component.css'],
  providers: [CompanyportalmanagmentService],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CompanyportalmanagementComponent implements OnInit {
  @ViewChild('CompanyTable', { static: true }) table: Table;
  companies: Company[];
  cols: any[];
  filteredCompanies: any[];
  submitted: boolean = false;
  filterWord: string;
  filterFields: any[] = ['name', 'email', 'company', 'login'];
  componentName: any;
  constructor(
    private cdRef: ChangeDetectorRef,
    private companyportalmanagmentService: CompanyportalmanagmentService,
    public searchService: SearchService,
    private permissionService: PermissionService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private usersServices: UsersService,
    private confirmationDialogService: ConfirmationDialogService,
    private filterService: FilterService,
    private globalMessageService: GlobalMessageService,
    private translateService: TranslateService,
    public featureToggleService: FeatureToggleService,
    private imgUtilsService: ImgUtilsService,
  ) {
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });

    let translateData;
    translateService.get('TABLE').subscribe((res) => {
      translateData = res;
    });
    this.companies = [];
    this.cols = [
      { field: 'name', header: translateData.NAME },
      { field: 'email', header: 'Email' },
      { field: 'company', header: translateData.COMPANY },
      { field: 'login', header: translateData.USER_NAME },
    ];
  }
  ngOnInit() {
    this.getCompanyData();
  }

  getCompanyData() {
    this.companyportalmanagmentService.getCompanyUsers().subscribe((res) => {
      console.log(res);
      res
        .filter((company) => company.company != null)
        .map((companyList) => {
          let convertedCompany: Company = new Company();
          convertedCompany = convertedCompany.convertComapny(companyList);
          this.setCompanyProfilePicture(convertedCompany);
          this.companies.push(convertedCompany);
        });
      this.cdRef.detectChanges();
    });
  }

  setCompanyProfilePicture(company: Company) {
    if (company?.imageDto?.id != null) {
      company.imageDto = this.imgUtilsService.getSideImageFromService(company.imageDto.id);
    }
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  add() {
    let windowConf = { ...ADD_INVESTOR_PORTAL };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addUser;
    if (this.hasPermission('addPortalCompany')) {
      this.windowService
        .openWindowDeprecated(
          CompanyPortalManagementAddEditComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.ADD_COMPANY_PORTAL_MANAGEMENT),
        )
        .then((window) => {
          window.onDataChange.subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Company Portal is saved',
              'Success',
            );
            this.companies = [];
            this.getCompanyData();
          });
        });
    } else {
      this.confirmationDialogService.displayAlertModal('You do not have permission to delete companies');
    }
  }

  edit(company: Company) {
    let windowConf = { ...ADD_INVESTOR_PORTAL };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addUser;
    if (this.hasPermission('addPortalCompany')) {
      let data: any = {};
      data.company = company;
      this.windowService
        .openWindowDeprecated(
          CompanyPortalManagementAddEditComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_COMPANY_PORTAL_MANAGEMENT),
        )
        .then((window) => {
          window.onDataChange.subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'User is saved',
              'Success',
            );
            this.companies = [];
            this.getCompanyData();
          });
        });
    } else {
      this.confirmationDialogService.displayAlertModal('You do not have permission to edit companies');
    }
  }

  viewHistory(company: Company) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: company, entityName: EntityAuditEnum.COMPANY_PORTAL_USER };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  delete(company: Company) {
    if (this.hasPermission('addPortalCompany')) {
      this.confirmationDialogService.displayConfirmModal('Do you want to delete this user ?').subscribe(() => {
        this.companyportalmanagmentService.deleteCompanyUser(company.id).subscribe(
          (res) => {
            console.log('user deleted successfully.');
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Company portal user is deleted',
              'Success',
            );
            this.companies = [];
            this.getCompanyData();
          },
          (error) => {
            console.log(`An error occurred while deleting.${error}`);
          },
        );
      });
    } else {
      this.confirmationDialogService.displayAlertModal('You do not have permission to delete portal company users');
    }
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateCompanies: Company[] = this.table.first != 0 ? this.companies.slice(0, this.table.first) : [];
      let page: Company[] = this.companies.slice(this.table.first, this.table.first + 10);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateCompanies.push(entry);
      });
      this.table.value = duplicateCompanies;
      this.table.totalRecords = this.companies.length;
    } else {
      this.table.value = this.companies;
      this.table.totalRecords = this.companies.length;
    }
  }

  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.companies;
      this.table.totalRecords = this.companies.length;
    }
  }
  viewUserHistory(companyportal) {
    var data = { user: companyportal, userStatus: ReceiverMailTypeEnum.COMPANYPORTAL };
    console.log(companyportal);
    this.windowService
      .openWindow(
        UserPortalHistoryComponent,
        data,
        this.windowConfigService.createConfig(USER_HISTORY_CONFIG, 'Company History'),
      )
      .then(() => {});
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }
}
