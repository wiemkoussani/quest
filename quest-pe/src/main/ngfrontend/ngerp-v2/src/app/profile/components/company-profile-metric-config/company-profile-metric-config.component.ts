import { Component, OnInit, ViewChild } from '@angular/core';
import { ProfilesService } from '../../services/profiles.service';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { isNil } from 'lodash';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AddCompanyProfileMetricConfigComponent } from '../add-company-profile-metric-config/add-company-profile-metric-config.component';
import { ADD_CONFIGURATIONS_CONFIG } from '../../profile.config';
import { companyProfileMetricConfig } from '../../models/companyProfileMetricconfig';
import { Table } from 'primeng/table';
import { FilterService } from 'utils-lib';

@Component({
  selector: 'app-company-profile-metric-config',
  templateUrl: './company-profile-metric-config.component.html',
  styleUrls: ['./company-profile-metric-config.component.css'],
})
export class CompanyProfileMetricConfigComponent implements OnInit {
  @ViewChild('table', { static: false }) table: Table;
  configurations: companyProfileMetricConfig[];
  totalRecords: number = 0;
  filterWord: string;
  itemsPerPage: number = 10;
  filterFields: string[] = ['companyProfile.name', 'templates'];
  constructor(
    private profileService: ProfilesService,
    private permissionService: PermissionService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private filterService: FilterService,
  ) {
    this.configurations = [];
  }

  ngOnInit() {
    this.getAllConficurations();
  }

  cols: any[] = [
    { field: 'companyProfile.name', header: 'Company Profile', width: '110px' },
    { field: 'template.name', header: 'Template', width: '110px' },
    //   { field: 'numberOfColumn', header: 'numberOfColumn', width: '80px' },
  ];

  hasPermission(operation: string) {
    return this.permissionService.hasPermission(operation);
  }

  getAllConficurations() {
    this.configurations = [];
    this.profileService.getAllConfiguration().subscribe((res) => {
      this.totalRecords = res['count'];
      res['results'].map((company) => {
        this.configurations.push(company);
      });
    });
  }

  edit(configuration?: companyProfileMetricConfig) {
    let data: any = null;
    let title = 'Add Configuration';

    if (!isNil(configuration)) {
      data = {};
      data.configuration = configuration;
      title = 'Edit Company Profile';
    }
    // if (this.hasPermission('addCompany')) {
    this.windowService
      .openWindowDeprecated(
        AddCompanyProfileMetricConfigComponent,
        data,
        this.windowConfigService.createConfig(ADD_CONFIGURATIONS_CONFIG, title),
      )
      .then((addActionWindow) => {
        addActionWindow.onDataChange.subscribe((res) => {
          this.getAllConficurations();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Company Profile config saved',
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

  delete(configuration: companyProfileMetricConfig) {
    // if (this.hasPermission('removeCompanyProfile')) {
    this.confirmationDialogService.displayConfirmModal('Do you want to delete this Company Profile').subscribe(() => {
      this.profileService.deleteConfiguration(configuration.id).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Company Profile Config deleted',
          'Success',
        );
        this.getAllConficurations();
      });
    });
    //  } else {
    //   this.confirmationDialogService.displayAlertModal('Sorry, You do not have the permission to delete company profile')
    // }
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicatePortfolios: companyProfileMetricConfig[] =
        this.table.first != 0 ? this.configurations.slice(0, this.table.first) : [];
      let page: companyProfileMetricConfig[] = this.configurations.slice(
        this.table.first,
        this.table.first + this.itemsPerPage,
      );
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicatePortfolios.push(entry);
      });
      this.table.value = duplicatePortfolios;
      this.table.totalRecords = this.totalRecords;
    } else {
      this.table.value = this.configurations;
      this.table.totalRecords = this.totalRecords;
    }
  }

  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.configurations;
      this.table.totalRecords = this.configurations.length;
    }
  }
}
