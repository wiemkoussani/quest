import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { NotificationStatusEnum } from 'models-lib';
import { MessageService } from 'primeng/api';
import { RuleService } from 'src/app/custom-rule/services/rule.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { ARModule } from '../../models/module';
import { AccessRightsModuleEnum, ModuleKeyToEnumMap } from '../../models/module.enum';
import { SharingRule } from '../../models/SharingRule';
import { AccessRightsService } from '../../services/access-rights.service';
import { Privilege } from '../../models/privilege';

@Component({
  selector: 'app-add-sharing-rule',
  templateUrl: './add-sharing-rule.component.html',
  styleUrls: ['./add-sharing-rule.component.css'],
})
export class AddSharingRuleComponent extends AuditComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  sharingRule: SharingRule = new SharingRule();
  module: ARModule;
  ruleListUsers: any;
  ruleListEntities: any;
  searchUsers: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.USER];
  searchEntities: CustomSearchEntityEnum[] = [];
  submitted: boolean = false;
  map = new Map<AccessRightsModuleEnum, CustomSearchEntityEnum>([
    [AccessRightsModuleEnum.COMPANY, CustomSearchEntityEnum.COMPANY],
    [AccessRightsModuleEnum.PIPELINE, CustomSearchEntityEnum.DEAL],
    [AccessRightsModuleEnum.CONTACT, CustomSearchEntityEnum.CONTACT],
    [AccessRightsModuleEnum.INVESTOR, CustomSearchEntityEnum.INVESTOR],
    [AccessRightsModuleEnum.FUND, CustomSearchEntityEnum.FUND],
  ]);
  visiblityMap: Map<String, boolean> = new Map<String, boolean>();

  constructor(
    sharedService: SharedAuditService,
    private accessRightsService: AccessRightsService,
    private messageService: MessageService,
    private ruleService: RuleService,
    private globalMessageService: GlobalMessageService,
    private searchService: SearchService,
    private featureToggleService: FeatureToggleService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  async ngOnInit() {
    if (this.data?.sharingRule?.id) {
      let sharingRuleDetails: SharingRule = await this.accessRightsService
        .getSharingRuleById(this.data.sharingRule.id)
        .toPromise();
      this.accessRightsService.filterViewEditSetVisibilityModule(sharingRuleDetails.module);
      this.sharingRule = sharingRuleDetails;
    } else {
      this.sharingRule.module = this.module;
      this.sharingRule.privilege = new Privilege();
      this.sharingRule.privilege.level=0;
    }
    this.getSearchableEntities();
  }

  loadEntityRule(label) {
    let scope;
    if (this.sharingRule.module.name.toString() == 'PIPELINE') {
      scope = 'DEAL';
    } else if (this.sharingRule.module.name.toString() == 'COMMITTEE') {
      scope = 'COMMITTEE_MEETING';
    } else if (this.sharingRule.module.name.toString() == 'VEHICLE') {
      scope = 'INVESTOR_VEHICLE';
    } else {
      scope = this.sharingRule.module.name;
    }
    this.ruleService.loadRulesByScopeNameAndLabel(scope, label).subscribe((res) => {
      this.ruleListEntities = res;
    });
  }

  loadUserRule(label) {
    this.ruleService.loadRulesByScopeNameAndLabel('USER', label).subscribe((res) => {
      this.ruleListUsers = res;
    });
  }

  saveSharingRule() {
    this.submitted = true;
    if (!this.sharingRule.name || !this.sharingRule.name.trim()) {
      if (this.sharingRule.name) {
        this.sharingRule.name = this.sharingRule.name.trim();
      }
      return;
    }
    this.sharingRule.description = this.formatHtmlToString(this.sharingRule.description);
    if (this.sharingRule) {
      if (!this.isUserSelected()) {
        this.messageService.add({
          key: 'notificationKey',
          severity: 'error',
          summary: 'Error',
          detail: 'User Rule or User Set must be specified',
        });
      } else {
        this.accessRightsService.saveSharingRule(this.sharingRule).subscribe((res) => {
          this.dataChangeEvent.emit();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Sharing rule been updated successfully',
            'Success',
          );
          this.closeEvent.emit();
        });
      }
    }
  }

  formatHtmlToString(strInputCode): string {
    if (strInputCode != null) return strInputCode.replace(/<\/?[^>]+(>|$)/g, '');
    return '';
  }

  isUserSelected(): boolean {
    return !this.isUserRuleFieldEmpty() || !this.isUserSetFieldEmpty();
  }

  isEntitySelected(): boolean {
    return !this.isEntityRuleFieldEmpty() || !this.isEntitySetFieldEmpty();
  }

  isUserRuleFieldEmpty(): boolean {
    return this.sharingRule.userRule == null;
  }

  isUserSetFieldEmpty(): boolean {
    return this.sharingRule.userSet == null || this.sharingRule.userSet[0] == null;
  }

  isEntityRuleFieldEmpty(): boolean {
    return this.sharingRule.entityRule == null;
  }

  isEntitySetFieldEmpty(): boolean {
    return this.sharingRule.entitySet == null || this.sharingRule.entitySet[0] == null;
  }

  getSearchableEntities() {
    const moduleKey = this.sharingRule.module.name;
    const moduleName = ModuleKeyToEnumMap[moduleKey];
    const entity = this.map.get(moduleName);
    this.searchEntities = [];
    this.searchEntities.push(entity);
  }

  isPipelineModule() {
    return this.searchEntities.includes(CustomSearchEntityEnum.DEAL);
  }

  handleEntityRuleOnClear(event) {
    if (event == null) {
      this.sharingRule.entityRule = null;
    }
  }
  handleUserRuleOnClear(event) {
    if (event == null) {
      this.sharingRule.userRule = null;
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
}
