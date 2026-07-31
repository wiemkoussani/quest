import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { TableUtil } from 'src/app/utils/models/table-util';
import { FtiGrant } from '../../models/FtiGrant';
import { FtiGrantTableConfig } from '../../grant-table-config';
import { WindowService, WindowConfigService } from 'window-lib';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { GrantDetailsComponent } from '../grant-details/grant-details.component';
import { LARGE } from 'utils-lib';
import { GrantManagementService } from '../../services/grant-management.service';
import { GrantProfileComponent } from '../grant-profile/grant-profile.component';
import { TranslateService } from '@ngx-translate/core';
import { PageQuery } from 'src/app/deliverables/models/PageQuery';

@Component({
  selector: 'app-grant-list',
  templateUrl: './grant-list.component.html',
  styleUrls: ['./grant-list.component.css'],
})
export class GrantListComponent implements OnInit {
  @Input() data: any;
  @Input() grants: any;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  ftiGrants: FtiGrant[] = [];
  tableUtil: TableUtil;
  componentName: any;
  translatedData: any;
  showSearchBar = false;

  constructor(
    private grantManagementService: GrantManagementService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private translateService: TranslateService,
  ) {
    this.getTranslatedLabels();
  }

  getTranslatedLabels() {
    this.translateService.get('GRANT').subscribe((res) => {
      this.translatedData = res;
    });
  }

  ngOnInit(): void {
    this.initializeTable();
  }

  initializeTable() {
    if (this.data && this.data.id) {
      this.grantManagementService.promoterId = this.data.id;
      this.tableUtil = new TableUtil(
        this.grantManagementService.loadFtiGrantsPageByPomoter,
        this.grantManagementService.getPromoterFtiGrantsTableColumns,
        null,
        FtiGrantTableConfig.getPromoterFtiGrantFieldMapping(),
      );
      this.getFtiGrantsByPromoter(this.data.id);
    } else if (this.data && this.data.projectId) {
      this.grantManagementService.projectId = this.data.projectId;
      this.tableUtil = new TableUtil(
        this.grantManagementService.loadFtiGrantsPageByPoject,
        this.grantManagementService.getFtiGrantsTableColumns,
        null,
        FtiGrantTableConfig.getFtiGrantFieldMapping(),
      );
    } else {
      this.tableUtil = new TableUtil(
        this.grantManagementService.loadFtiGrantsPage,
        this.grantManagementService.getFtiGrantsTableColumns,
        null,
        FtiGrantTableConfig.getFtiGrantFieldMapping(),
      );
      this.showSearchBar = true;
    }
  }

  getFtiGrantsByPromoter(id: number) {
    this.grantManagementService.getGrantsByPromoter(id).subscribe((res) => {
      this.ftiGrants = res;
    });
  }

  editDblClickEventHandler(ftiGrant: FtiGrant) {
    let data = ftiGrant;
    this.windowService
      .openWindow(
        GrantDetailsComponent,
        data,
        this.windowConfigService.createConfig(LARGE, this.translatedData.EDIT_GRANT),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.initializeTable();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Fund contact saved",',
            'Success',
          );
        });
      });
  }

  showAddInfrastructureExpensesButton(grant: FtiGrant): boolean {
    return grant.benefitName == 'REGIONAL_DEVELOPMENT_GRANT' && grant.hasInfrastructureAddButton;
  }

  openAddInfrastructureExpensesWindow(grant: FtiGrant) {
    let data = grant;
    data.editInfrastructure = true;
    this.windowService
      .openWindowDeprecated(
        GrantProfileComponent,
        data,
        this.windowConfigService.createConfig(LARGE, this.translatedData.EDIT_GRANT),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.tableUtil.loadEntityPage(new PageQuery(1, 20, 0));
        });
      });
  }
}
