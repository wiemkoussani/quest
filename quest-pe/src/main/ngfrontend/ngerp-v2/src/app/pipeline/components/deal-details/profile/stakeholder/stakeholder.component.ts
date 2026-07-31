import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import {
  CustomSectionDetails,
  CustomTabView,
  NotificationStatusEnum,
  EntityAuditEnum,
  DealSource,
  NotificationTypeEnum,
  EntityEnum,
} from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { MessageService } from 'primeng/api';
import { COMPANY_DEAL_DIALOG_CONFIG } from 'src/app/pipeline/pipeline.config';
import { PipelineService } from 'src/app/pipeline/services/pipeline.service';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_PIPELINE,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { DealStakeholderComponent } from './deal-stakeholder/deal-stakeholder.component';
import { FeatureToggleService } from '../../../../../utils/services/feature-toggle.service';
import { RevisionsListComponent } from '../../../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../../../utils/config/audits.config';
import { LARGE, AuditComponent } from 'utils-lib';
import { StakeholdersByRole } from '../../../../models/StakeholdersByRole';
import { GovernanceView } from '../../../../../shareholders-and-governance/models/governance-view';
import { isNil } from 'lodash';
import { Observable } from 'rxjs';
import { GovernanceService } from '../../../../../shareholders-and-governance/services/governance.service';
import { DealAuditorsComponent } from './deal-auditors/deal-auditors.component';
import { TranslateService } from '@ngx-translate/core';
import { DealService } from '../../../../../deal/services/deal.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { DealSourcesComponent } from 'company-deal-lib';

@Component({
  selector: 'app-stakeholder',
  templateUrl: './stakeholder.component.html',
  styleUrls: ['./stakeholder.component.css'],
})
export class StakeholderComponent extends AuditComponent implements OnInit {
  deal: any;

  stakeholdersByRoleList: StakeholdersByRole[] = [];
  readOnly;
  revisionId;
  governanceView: GovernanceView = new GovernanceView();
  dealSources: DealSource[] = [];
  customSection: CustomSectionDetails;
  constructor(
    public pipelineService: PipelineService,
    public windowService: WindowService,
    public windowConfigService: WindowConfigService,
    public featureToggleService: FeatureToggleService,
    private confirmationDialogService: ConfirmationDialogService,
    private governanceService: GovernanceService,
    private translateService: TranslateService,
    private dealService: DealService,
    private globalMessageService: GlobalMessageService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.getDealStakeholders(this.deal.id, this.revisionId).subscribe((res) => {
      return (this.stakeholdersByRoleList = [...res]);
    });
    this.getGovernanceCommittees();
    this.getDealSources();
  }

  getDealStakeholders(id: number, revisionId: number) {
    if (revisionId == null) {
      return this.pipelineService.getDealStakeholders(id);
    }
    return this.pipelineService.getDealStakeholdersAtSpecificRevision(id, revisionId);
  }

  addStakeholder(stakeHoldersByRole: StakeholdersByRole, groupIndex: number) {
    let windowConf = { ...COMPANY_DEAL_DIALOG_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addStakeholder;
    let data = {
      dealId: this.deal.id,
      role: stakeHoldersByRole.role,
      customTabView: this.customSection.customTabViews.find(
        (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Stakeholders',
      ),
      customSection: this.customSection,
      relatedToEntity: this.data?.relatedToEntity,
    };
    this.windowService
      .openWindowDeprecated(
        DealStakeholderComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Add stakeholder'),
      )
      .then((dealStakeholderWindow) => {
        dealStakeholderWindow.onDataChange.subscribe((res) => {
          this.getDealStakeholders(this.deal.id, this.revisionId).subscribe(
            (res) => (this.stakeholdersByRoleList = [...res]),
          );
        });
      });
  }

  editStakeholder(stakeHoldersByRole: StakeholdersByRole, groupIndex: number, stakeHolderIndex: number) {
    let windowConf = { ...COMPANY_DEAL_DIALOG_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addStakeholder;
    let stakeholder = this.stakeholdersByRoleList[groupIndex].stakeholders[stakeHolderIndex];

    let data = {
      dealId: this.deal.id,
      role: stakeHoldersByRole.role,
      stakeholder,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
      customTabView: this.customSection.customTabViews.find(
        (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Stakeholders',
      ),
      customSection: this.customSection,
    };
    this.windowService
      .openWindowDeprecated(
        DealStakeholderComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Edit stakeholder'),
      )
      .then((dealStakeholderWindow) => {
        dealStakeholderWindow.onDataChange.subscribe((res) => {
          this.getDealStakeholders(this.deal.id, this.revisionId).subscribe(
            (res) => (this.stakeholdersByRoleList = [...res]),
          );
        });
      });
  }

  deleteStakeholder(stakeHoldersByRole: StakeholdersByRole, groupIndex: number, stakeHolderIndex: number) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this Stakeholder?')
      .subscribe(() => {
        this.pipelineService
          .deleteStakeholder(stakeHoldersByRole.stakeholders[stakeHolderIndex].id, this.deal.id)
          .subscribe(() => {
            this.getDealStakeholders(this.deal.id, this.revisionId).subscribe(
              (res) => (this.stakeholdersByRoleList = [...res]),
            );
            this.globalMessageService.NotificationPopupGenerator(
              NotificationStatusEnum.Success,
              NotificationTypeEnum.Delete,
              EntityEnum.STAKEHOLDER,
            );
          });
      });
  }

  openAuditorsWindow() {
    let windowTitle: string = 'Auditors';
    this.translateService.get('COMPANY').subscribe((res) => (windowTitle = res.AUDITORS));
    let windowConf = { ...COMPANY_DEAL_DIALOG_CONFIG };

    let data = {
      companyId: this.deal.company.id,
      governanceView: this.governanceView,
      dealId: this.deal.id,
    };
    this.windowService
      .openWindowDeprecated(DealAuditorsComponent, data, this.windowConfigService.createConfig(windowConf, windowTitle))
      .then((dealStakeholderWindow) => {
        dealStakeholderWindow.onDataChange.subscribe((res) => (this.governanceView = res));
      });
  }

  viewHistory(stakeholder?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;

    const title = 'Revisions';
    const data = { entity: stakeholder, entityName: EntityAuditEnum.STAKEHOLDER };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  getGovernanceCommittees() {
    this.getGovernanceCommitteesFromSource(this.deal.id, this.revisionId).subscribe(
      (res) => (this.governanceView = res),
    );
  }

  getDealSources() {
    this.dealService.getDealSourcesByDealId(this.deal.id).subscribe((res: DealSource[]) => (this.dealSources = res));
  }

  getGovernanceCommitteesFromSource(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.governanceService.getCompanyGovernanceCommittees(id);
    }
    return this.governanceService.getCompanyGovernanceCommitteesAtSpecificRevision(id, revisionId);
  }

  deleteDealSource(sourceId: number, sourceIndex: number) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this source?').subscribe(() => {
      this.dealService.deleteDealSource(sourceId, this.deal.id).subscribe(
        () => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.DEAL_SOURCES,
          );
          this.dealSources.splice(sourceIndex, 1);
        },
        (error) => {
          console.error(error);
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Error,
            NotificationTypeEnum.Save,
            EntityEnum.DEAL_SOURCES,
          );
        },
      );
    });
  }

  addDealSourceWindow() {
    let windowTitle: string = 'Deal source';
    this.translateService.get('TABLE').subscribe((res) => (windowTitle = res.DEAL_SOURCE));
    let windowConf = {
      width: 650,
      tutoInfo: INTRO_CONFIG_PIPELINE.manageDealSource,
    };
    let data = {
      parameters: undefined,
      dealSource: new DealSource(),
      dealId: this.deal.id,
    };
    this.windowService
      .openWindowDeprecated(DealSourcesComponent, data, this.windowConfigService.createConfig(windowConf, windowTitle))
      .then((dealStakeholderWindow) => {
        dealStakeholderWindow.onDataChange.subscribe((res) => {
          this.getDealSources();
        });
      });
  }

  editDealSourceWindow(dealSource: DealSource) {
    let windowTitle: string = 'Deal source';
    this.translateService.get('TABLE').subscribe((res) => (windowTitle = res.DEAL_SOURCE));
    let windowConf = {
      width: 650,
      tutoInfo: INTRO_CONFIG_PIPELINE.manageDealSource,
    };

    let data = {
      parameters: undefined,
      dealSource,
      dealId: this.deal.id,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
    };
    this.windowService
      .openWindowDeprecated(DealSourcesComponent, data, this.windowConfigService.createConfig(windowConf, windowTitle))
      .then((dealStakeholderWindow) => {
        dealStakeholderWindow.onDataChange.subscribe((res) => this.getDealSources());
      });
  }
}
