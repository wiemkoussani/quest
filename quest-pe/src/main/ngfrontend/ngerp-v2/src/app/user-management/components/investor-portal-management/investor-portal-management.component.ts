import { TranslateService } from '@ngx-translate/core';
import { ChangeDetectionStrategy, Component, OnInit, ViewChild } from '@angular/core';
import { Investor } from '../../models/investor';
import { InvestorporatlmanagmentService } from '../../services/investorportalmanagment.services';
import { NotificationStatusEnum, EntityAuditEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { UsersService } from '../../services/users.services';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUNDRAISING,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { isNil } from 'lodash';
import { SearchService } from '../../../utils/services/search.service';
import { Table } from 'primeng/table';
import { FilterService, TableDirective, ImgUtilsService } from 'utils-lib';
import { InvestorPrtalManagementAddEditComponent } from '../investor-prtal-management-add-edit/investor-prtal-management-add-edit.component';
import { ADD_INVESTOR_PORTAL, USER_HISTORY_CONFIG } from '../../user-management.config';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { TableUtil } from 'src/app/utils/models/table-util';
import { InvestorTableConfig } from '../../investor-management.config';
import { UserPortalHistoryComponent } from '../user-portal-history/user-portal-history.component';
import { ReceiverMailTypeEnum } from '../../models/receiver-mail-type.enum';
import { SafeUrl } from '@angular/platform-browser';
import { OverlayPanel } from 'primeng/overlaypanel';

@Component({
  selector: 'app-investorportalmanagement',
  templateUrl: './investor-portal-management.component.html',
  styleUrls: ['./investor-portal-management.component.css'],
  providers: [InvestorporatlmanagmentService, UsersService],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class InvestorportalmanagementComponent implements OnInit {
  @ViewChild('iv', { static: true }) table: Table;
  dialog: boolean = false;
  validmail: boolean = true;
  investor: Investor = new Investor();
  cols: any[];
  investors: Investor[];
  alreadyExists: boolean = false;
  submitted: boolean = false;
  dialogTitle: String;
  filterWord: string;
  filterFields: any[] = ['name', 'email', 'investor', 'login'];
  componentName: any;
  investorLocked: boolean = false;

  activeAudit: boolean;
  cache: Map<number, SafeUrl> = new Map<number, SafeUrl>();

  tableDirective: TableDirective;
  tableUtil = new TableUtil(
    this.investorporatlmanagmentService.loadInvestorPage,
    this.investorporatlmanagmentService.getInvestorsTableColumns,
    InvestorTableConfig.converter,
    InvestorTableConfig.getFieldMapping(),
  );

  constructor(
    private investorporatlmanagmentService: InvestorporatlmanagmentService,
    public searchService: SearchService,
    private windowService: WindowService,
    private UsersServices: UsersService,
    private confirmationDialogService: ConfirmationDialogService,
    private filterService: FilterService,
    private imgUtilsService: ImgUtilsService,
    private globalMessageService: GlobalMessageService,
    private windowConfigService: WindowConfigService,
    private permissionService: PermissionService,
    private translateService: TranslateService,
    public featureToggleService: FeatureToggleService,
  ) {
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });

    let translateData;
    translateService.get('USER_MANAGER').subscribe((res) => {
      translateData = res;
    });
    this.investors = [];
    this.cols = [
      { field: 'img', header: 'Image' },
      { field: 'name', header: translateData.NAME },
      { field: 'email', header: 'Email' },
      { field: 'investor', header: translateData.INVESTOR },
      { field: 'login', header: translateData.USERNAME },
      { field: 'creationDate', header: 'Created on', isDate: true },
      { field: 'lastLoginDate', header: 'Last Activity' },
      { field: 'accountStatus', header: 'Account Status' },
      { field: 'passwordStatus', header: 'Password Status' },
    ];
  }
  ngOnInit() {
    this.activeAudit = this.featureToggleService.isVisible('AUDIT.VIEW_HISTORY');
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  add() {
    let windowConf = { ...ADD_INVESTOR_PORTAL };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addInvestorPortal;
    if (this.hasPermission('addInvestor')) {
      this.windowService
        .openWindowDeprecated(
          InvestorPrtalManagementAddEditComponent,
          null,
          this.windowConfigService.createConfig(windowConf, this.componentName.ADD_USER_PORTAL),
        )
        .then((window) => {
          window.onDataChange.subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'User is saved',
              'Success',
            );
            this.investors = [];
            this.tableDirective.reloadTable();
          });
        });
    } else {
      this.confirmationDialogService.displayAlertModal('You do not have permission to delete investors');
    }
  }

  onPageLoad() {
    this.tableDirective.onPageLoad.subscribe((res) => (this.investors = res));
  }
  edit(investor: Investor) {
    let windowConf = { ...ADD_INVESTOR_PORTAL };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addInvestorPortal;
    if (this.hasPermission('editInvestor')) {
      let data: any = {};
      data.investor = investor;
      data.editPortalMode = true;
      this.windowService
        .openWindowDeprecated(
          InvestorPrtalManagementAddEditComponent,
          data,
          this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_USER_PORTAL),
        )
        .then((window) => {
          window.onDataChange.subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'User is saved',
              'Success',
            );
            this.investors = [];
            this.tableDirective.reloadTable();
            //this.getInvestorData();
          });
        });
    } else {
      this.confirmationDialogService.displayAlertModal('You do not have permission to edit investors');
    }
  }

  viewHistory(investor: Investor) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: investor, entityName: EntityAuditEnum.INVESTOR_PORTAL_USER };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  delete(investor: Investor) {
    if (this.hasPermission('removeInvestor')) {
      this.confirmationDialogService.displayConfirmModal('Do you want to delete this user ?').subscribe(() => {
        // this.investors.splice(this.investors.indexOf(investor), 1);
        this.investorporatlmanagmentService.deleteInvestorUser(investor.id).subscribe(
          (res) => {
            this.investors = [];
            this.tableDirective.reloadTable();
            //this.getInvestorData();
          },
          (error) => {
            console.log(`An error occurred while deleting.${error}`);
          },
        );
      });
    } else {
      this.confirmationDialogService.displayAlertModal('You do not have permission to delete investors');
    }
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateInvestors: Investor[] = this.table.first != 0 ? this.investors.slice(0, this.table.first) : [];
      let page: Investor[] = this.investors.slice(this.table.first, this.table.first + 10);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateInvestors.push(entry);
      });
      this.table.value = duplicateInvestors;
      this.table.totalRecords = this.investors.length;
    } else {
      this.table.value = this.investors;
      this.table.totalRecords = this.investors.length;
    }
  }

  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.investors;
      this.table.totalRecords = this.investors.length;
    }
  }

  handleChange(investor: Investor) {
    this.confirmationDialogService
      .displayConfirmModal(`Do you really want to ${investor.enabled ? 'lock' : 'unlock'} this user ?`)
      .subscribe(() => {
        investor.enabled = !investor.enabled;
        this.investorporatlmanagmentService.putlockInvestor(investor).subscribe((res) => {
          // investor.enabled = !investor.enabled;
          this.tableDirective.reloadTable();
        });
      });
  }

  viewUserHistory(investor: Investor) {
    var data = { user: investor, userStatus: ReceiverMailTypeEnum.INVESTORPORTAL };
    this.windowService
      .openWindow(
        UserPortalHistoryComponent,
        data,
        this.windowConfigService.createConfig(USER_HISTORY_CONFIG, 'Investor History'),
      )
      .then(() => {});
  }

  getUserProfilePicture(imageId: any) {
    return this.imgUtilsService.loadImageAndCache(imageId, this.cache);
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }
}
