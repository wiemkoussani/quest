import { Component, ElementRef, OnInit, Renderer2, ViewChild } from '@angular/core';
import { AccessRightsService } from '../../services/access-rights.service';
import { ARModule } from '../../models/module';
import { AccessRightsModuleEnum } from '../../models/module.enum';
import { WindowService, WindowConfigService } from 'window-lib';
import { AddSharingRuleComponent } from '../add-sharing-rule/add-sharing-rule.component';
import { AuditComponent, MEDIUM, TableDirective } from 'utils-lib';
import { SharingRuleListComponent } from '../sharing-rule-list/sharing-rule-list.component';
import { SharingRule } from '../../models/SharingRule';
import { EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { Privilege } from '../../models/privilege';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { TranslateService } from '@ngx-translate/core';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';

@Component({
  selector: 'app-access-rights',
  templateUrl: './access-rights.component.html',
  styleUrls: ['./access-rights.component.css'],
})
export class AccessRightsComponent extends AuditComponent implements OnInit {
  allModuleData: ARModule[];
  currentModule: ARModule;
  currentModuleEnum;
  tableDirective: TableDirective;
  @ViewChild(SharingRuleListComponent, { static: false })
  sharingRuleList: SharingRuleListComponent;
  isAllModulesLoaded: boolean = false;
  moduleEnum: string[];
  visiblityMap: Map<String, boolean> = new Map<String, boolean>();
  translationData: any;

  constructor(
    private accessRightsService: AccessRightsService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
    private translateService: TranslateService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedService: SharedAuditService,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.moduleEnum = Object.keys(AccessRightsModuleEnum).filter((item) => {
      return isNaN(Number(item)) && this.featureToggleService.isVisible(AccessRightsModuleEnum[item]);
    });
    this.loadModules();
    this.translateService.get('ACCESS_RIGHTS').subscribe((res) => {
      this.translationData = res;
    });
  }

  loadModules() {
    this.accessRightsService.getModules().subscribe((data) => {
      this.allModuleData = data;
      this.filterViewEditSetVisibility();
      this.currentModule = data[0];
      this.currentModuleEnum = this.currentModule.name;
      this.isAllModulesLoaded = true;
    });
  }

  saveModule(module: ARModule) {
    if (!this.accessRightsService.isModuleValid(module)) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        this.translationData.MODULE_NOT_SAVED_SUCCESFULLY,
        this.translationData.ERROR,
      );
    } else {
      this.accessRightsService.saveModule(module).subscribe((module) => {
        this.currentModule = module;
        this.accessRightsService.filterViewEditSetVisibilityModule(module);
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          this.translationData.MODULE_SAVED_SUCCESFULLY,
          this.translationData.SUCCESS,
        );
      });
    }
  }

  changeCurrentModule() {
    this.currentModule = this.allModuleData.find((module) => module.name.toString() === this.currentModuleEnum);
  }

  addSharingRule(module: ARModule) {
    let data = {
      module,
    };
    let windowConf = { ...MEDIUM };
    this.windowService
      .openWindow(AddSharingRuleComponent, data, this.windowConfigService.createConfig(windowConf, 'Add Sharing Rule'))
      .then((window) => {
        window.onDataChange.subscribe((user) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Succesfully saved',
            'Success',
          );
          this.sharingRuleList.tableDirective.reloadTable();
        });
      });
  }

  filterViewEditSetVisibility() {
    this.allModuleData.forEach((module) => {
      this.accessRightsService.filterViewEditSetVisibilityModule(module);
    });
  }

  viewHistory(module?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    const title = 'Revisions';
    const data = { entity: module, entityName: EntityAuditEnum.MODULE };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  getKey(moduleName): string | undefined {
    return this.getEnumValueByKey(moduleName);
  }

  getEnumValueByKey(key: string): string | undefined {
    if (key in AccessRightsModuleEnum) {
      return AccessRightsModuleEnum[key as keyof typeof AccessRightsModuleEnum];
    }
    return undefined;
  }
  cancel() {
    this.closeEvent.emit();
  }
}
