import { Component, Input, OnChanges, OnInit, SimpleChanges } from '@angular/core';
import { AccessRightsService } from '../../services/access-rights.service';
import {
  INTRO_CONFIG_FUNDRAISING,
  Window,
  WindowService,
  WindowConfigService,
  ConfirmationDialogService,
} from 'window-lib';
import { AddSharingRuleComponent } from '../add-sharing-rule/add-sharing-rule.component';
import { MEDIUM, TableDirective } from 'utils-lib';
import { SharingRule } from '../../models/SharingRule';
import { TableUtil } from 'src/app/utils/models/table-util';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { MessageService } from 'primeng/api';
import { EntityAuditEnum, NotificationStatusEnum, PageQuery } from 'models-lib';
import { ARModule } from '../../models/module';
import { TableConfig } from '../access-rights.config';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Privilege } from '../../models/privilege';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { OverlayPanel } from 'primeng/overlaypanel';

@Component({
  selector: 'app-sharing-rule-list',
  templateUrl: './sharing-rule-list.component.html',
  styleUrls: ['./sharing-rule-list.component.css'],
})
export class SharingRuleListComponent extends Window implements OnChanges {
  tableDirective: TableDirective;
  sharingRules: SharingRule[] = [];
  @Input() subModuleList: any;
  @Input() module: ARModule;
  tableUtil = new TableUtil(
    (requestedPage: PageQuery) =>
      this.accessRightsService.loadSharingRules(requestedPage, this.module?.name ? this.module.name.toString() : ''),
    TableConfig.getSharingRuleTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );
  visiblityMap: Map<String, boolean> = new Map<String, boolean>();

  constructor(
    private accessRightsService: AccessRightsService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    public globalDeleteService: GlobalDeleteService,
    private confirmationDialogService: ConfirmationDialogService,
    private messageService: MessageService,
    private globalMessageService: GlobalMessageService,
    private featureToggleService: FeatureToggleService,
  ) {
    super();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['module']?.currentValue) {
      this.tableDirective.reloadTable();
    }
  }

  deleteSharingRule(sharingRule: SharingRule) {
    this.confirmationDialogService
      .displayConfirmModal('Are you sure you want to delete this Sharing Rule ?')
      .subscribe((res) => {
        this.accessRightsService.deleteSharingRule(sharingRule.id).subscribe(
          (data) => {
            if (data) {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                'Sharing Rule deleted',
                'Success',
              );
            }
            this.tableDirective.reloadTable();
          },
          (error) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Sharing Rule delete Failed',
              'Error',
            );
          },
        );
      });
  }

  async editSharingRule(sharingRule: SharingRule) {
    let windowConf = { ...MEDIUM };
    let data = {
      sharingRule,
    };
    this.windowService
      .openWindow(AddSharingRuleComponent, data, this.windowConfigService.createConfig(windowConf, 'Edit Sharing Rule'))
      .then((window) => {
        window.onDataChange.subscribe((user) => {
          this.tableDirective.reloadTable();
        });
      });
  }

  filterPrivilegeSets(privilege: Privilege) {
    privilege.viewSet = this.filterSet(privilege.viewSet);
    privilege.editSet = this.filterSet(privilege.editSet);
  }

  filterSet(moduleSet: any[]) {
    return moduleSet.filter((module) => this.visiblityMap.get(module.toString()) !== false);
  }

  isFeatureVisible(featureKey: string): boolean {
    const featureToggleMap = this.accessRightsService.getFeatureToggleMap();
    const togglePath = featureToggleMap.get(featureKey);

    if (togglePath) {
      return this.featureToggleService.isVisible(togglePath);
    }

    return false;
  }

  getViewEditSetVisibilityMap(): void {
    this.visiblityMap = new Map<string, boolean>();

    const featureToggleMap = this.accessRightsService.getFeatureToggleMap();
    featureToggleMap.forEach((_, featureKey) => {
      const isVisible = this.isFeatureVisible(featureKey);
      this.visiblityMap.set(featureKey, isVisible);
    });
  }

  viewHistory(SharingRule?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    const title = 'Revisions';
    const data = { entity: SharingRule, entityName: EntityAuditEnum.SHARING_RULE };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }
}
