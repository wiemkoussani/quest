import { Component, OnInit, ViewChild } from '@angular/core';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { Company } from '../../models/company';
import { TranslateService } from '@ngx-translate/core';
import { FilterService } from 'utils-lib';
import { isNil } from 'lodash';
import { AddCompanyProfileComponent } from '../add-company-profile/add-company-profile.component';
import {
  ComponentIdentifierForVisibilityEnum,
  NotificationStatusEnum,
  STableConfig,
  TableColumn,
  EntityAuditEnum,
} from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ADD_MEDIUM } from '../../profile.config';
import { ProfilesService } from '../../services/profiles.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { OverlayPanel } from 'primeng/overlaypanel';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUNDRAISING,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TableColumnProfileService } from '../../services/table-column-profile.service';

@Component({
  selector: 'app-company-profile',
  templateUrl: './company-profile.component.html',
  styleUrls: ['./company-profile.component.css'],
})
export class CompanyProfileComponent implements OnInit {
  @ViewChild('table', { static: false }) table;
  data: { company: Company };
  filterWord: string;
  totalRecords: number;
  itemsPerPage: number = 10;
  filterFields: string[] = ['name', 'country', 'officeInCharge', 'sectors', 'description'];
  companies: Company[] = [];
  componentName: any;
  cols: any[] = [];
  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: true,
    rowNumberPerPage: 3,
    includeSort: true,
    isNoRecordsVisible: false,
    maxHeight: '300px',
    isSearchEnabled: true,
  };
  tableColumns = TableColumnProfileService.getCompanyTableColumns(this.featureToggleService);
  constructor(
    private permissionService: PermissionService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private filterService: FilterService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private profileService: ProfilesService,
    private featureToggleService: FeatureToggleService,
    private translateService: TranslateService,
  ) {
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });

    let translateData;
    translateService.get('TABLE').subscribe((res) => {
      translateData = res;
    });
    this.cols = [
      { field: 'name', header: translateData.NAME, width: '80px' },
      { field: 'countries', header: translateData.COUNTRY, width: '80px' },
      { field: 'office', header: translateData.OFFICE_IN_CHARGE, width: '80px' },
      { field: 'sectors', header: translateData.SECTORS, width: '80px' },
      { field: 'funds', header: translateData.FUNDS, width: '80px' },
      { field: 'description', header: 'Description', width: '80px' },
    ];
  }

  ngOnInit() {
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.COMPANY_PROFILE,
      this.tableColumns,
    );
    this.refreshPage();
  }

  updateTableColumnsVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.COMPANY_PROFILE)
      .subscribe();
  }

  hasPermission(operation: string) {
    return this.permissionService.hasPermission(operation);
  }

  refreshPage() {
    this.companies = [];
    this.profileService.getCompanyProfiles().subscribe((res) => {
      this.totalRecords = res['count'];
      res['results'].map((company) => {
        this.companies.push(company);
      });
    });
  }

  edit(company?: Company) {
    let windowConf = { ...ADD_MEDIUM };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addCompanyProfile;
    let data: any = null;
    let title = this.componentName.ADD_COMPANY_PROFILE;
    if (!isNil(company)) {
      data = {};
      data.company = company;
      title = this.componentName.EDIT_COMPANY_PROFILE;
    }
    // if (this.hasPermission('addCompany')) {
    this.windowService
      .openWindowDeprecated(AddCompanyProfileComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((addActionWindow) => {
        addActionWindow.onDataChange.subscribe((res) => {
          this.refreshPage();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Company Profile saved',
            'Success',
          );
        });
      });
    // } else {
    //   this.confirmationDialogService.displayAlertModal('Sorry, You do not have the permission to edit company profile')
    // }
  }

  add() {
    this.edit();
  }

  viewHistory(company: Company) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: company, entityName: EntityAuditEnum.COMPANY_PROFILE };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  delete(company: Company) {
    //if (this.hasPermission('removeCompanyProfile')) {

    this.confirmationDialogService.displayConfirmModal('Do you want to delete this Company Profile').subscribe(() => {
      this.profileService.verifyCompanyProfileNotRelatedToEntities(company.id).subscribe((res) => {
        if (res) {
          this.profileService.deleteCompanyProfile(company.id).subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Company Profile deleted',
              'Success',
            );
            this.refreshPage();
          });
        } else
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            "Sorry, This company profile can 't be deleted",
            'Success',
          );
      });
      /*  } else {
      this.confirmationDialogService.displayAlertModal('Sorry, You do not have the permission to delete company profile')
    } */
    });
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicatePortfolios: Company[] = this.table.first != 0 ? this.companies.slice(0, this.table.first) : [];
      let page: Company[] = this.companies.slice(this.table.first, this.table.first + this.itemsPerPage);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicatePortfolios.push(entry);
      });
      this.table.value = duplicatePortfolios;
      this.table.totalRecords = this.totalRecords;
    } else {
      this.table.value = this.companies;
      this.table.totalRecords = this.totalRecords;
    }
  }

  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.companies;
      this.table.totalRecords = this.companies.length;
    }
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }
}
