import { Component, OnInit, Input, Renderer2, ElementRef, Output, EventEmitter } from '@angular/core';
import {
  ComponentIdentifierForVisibilityEnum,
  NotificationStatusEnum,
  STableConfig,
  TableColumn,
  AboutCompanyParameters,
  WindowDisplayConfiguration,
  EntityAuditEnum,
  NotificationTypeEnum,
  EntityEnum,
} from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { WindowConfigService, ConfirmationDialogService, WindowService, INTRO_CONFIG_PIPELINE } from 'window-lib';
import { isNil } from 'lodash';
import { AFFILIATE_CONFIG } from 'src/app/shareholders-and-governance/shareholders-and-governance-config';
import { GovernanceView } from 'src/app/shareholders-and-governance/models/governance-view';
import { GovernanceService } from 'src/app/shareholders-and-governance/services/governance.service';
import { AddGovernanceComponent } from 'src/app/shareholders-and-governance/components/add-governance/add-governance.component';
import { SearchService } from '../../../utils/services/search.service';
import { ShareholderService } from 'src/app/shareholders-and-governance/services/shareholder.service';
import { CommitteeMember } from 'src/app/pipeline/models/committee-member';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { Observable } from 'rxjs';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TableColumnCommitteeService } from '../../services/table-column-committe.service';

@Component({
  selector: 'app-governance-committee',
  templateUrl: './governance-committee.component.html',
  styleUrls: ['./governance-committee.component.css'],
})
export class GovernanceCommitteeComponent extends AuditComponent implements OnInit {
  @Input() deal: any;
  @Input() company: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data;
  governanceView: GovernanceView = new GovernanceView();
  parameters: AboutCompanyParameters = new AboutCompanyParameters();
  windowDisplayConfig: WindowDisplayConfiguration = new WindowDisplayConfiguration();
  committeeMembers: CommitteeMember[] = [];
  revisionId;
  tableColumns: TableColumn[];
  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: false,
    includeSort: true,
    isNoRecordsVisible: false,
    maxHeight: '200px',
    isSearchEnabled: false,
  };
  constructor(
    private governanceService: GovernanceService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private windowService: WindowService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private windowConfigService: WindowConfigService,
    private shareholderService: ShareholderService,
    public searchService: SearchService,
    private confirmationDialogService: ConfirmationDialogService,
    sharedService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
    private globalMessageService: GlobalMessageService,
    private parameterStorageService: ParameterStorageService,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    this.revisionId = isNil(this.data.revisionId) ? 0 : this.data.revisionId;
    this.getGovernanceCommittees();
    this.setGovernanceColumns();
    this.getParameters();
  }
  getParameters() {
    this.parameters.legalForms = this.parameterStorageService.companyParameters['legalForms'];
  }
  getCommitteeMembersParameters() {
    this.governanceService.getCommitteeMembersParameters().subscribe((res) => {
      this.parameters.committeeMembers = [...res];
      this.setCommitteeMembers();
    });
  }

  setCommitteeMembers() {
    this.committeeMembers = [];
    this.parameters.committeeMembers.map((member) => {
      let rslt = this.governanceView.committeeMemberDtos.filter((elt) => elt.committeeMemberShipParam.id == member.id);
      if (rslt.length > 0) {
        rslt.map((targetMember) => {
          this.committeeMembers.push(targetMember);
        });
      } else {
        let newMember = new CommitteeMember(member);
        this.committeeMembers.push(newMember);
      }
    });
  }
  setGovernanceColumns() {
    this.tableColumns = TableColumnCommitteeService.getCommitteeTableColumns();
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.COMMITTEE_STABLE,
      this.tableColumns,
    );
  }
  getGovernanceCommittees() {
    (!isNil(this.deal)
      ? this.getGovernanceCommitteesFromSource(this.deal.id, this.data.revisionId)
      : this.governanceService.getGovernanceCommittees(this.company.id)
    ).subscribe((res) => {
      this.governanceView = res;
      this.getCommitteeMembersParameters();
    });
  }
  getGovernanceCommitteesFromSource(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.governanceService.getCompanyGovernanceCommittees(id);
    }
    return this.governanceService.getCompanyGovernanceCommitteesAtSpecificRevision(id, revisionId);
  }
  addGovernance(committee: CommitteeMember, entity: any) {
    let windowConf = { ...AFFILIATE_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addGovernance;
    let data: any;
    data = {
      deal: this.deal,
      company: this.company,
      governance: entity,
      committeeMember: committee,
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
      customTabView: this.data?.customTabView,
      customSection: this.data?.customSection,
      relatedToEntity: this.data?.relatedToEntity,
    };
    this.windowService
      .openWindowDeprecated(
        AddGovernanceComponent,
        data,
        this.windowConfigService.createConfig(
          windowConf,
          (!isNil(entity) ? 'Edit ' : 'Add ') + committee.committeeMemberShipParam.value,
        ),
      )
      .then((governanceWindow) => {
        governanceWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            `${committee.committeeMemberShipParam.value} had been saved successfully`,
          );
          // let index = this.committeeMembers.findIndex(a => a.committeeMemberShipParam.id == res.committeeMemberShipParam.id);
          // this.committeeMembers[index] = res;
          this.getGovernanceCommittees();
        });
      });
  }

  viewHistory(committeeMember) {
    let title = 'Revisions';
    var data = { entity: committeeMember, entityName: EntityAuditEnum.COMMITTEEMEMBER };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  removeGovernance(committee: CommitteeMember, entity: any) {
    let message: string;
    message = `Do you really want to delete this ${committee.committeeMemberShipParam.value} ?`;
    this.confirmationDialogService.displayConfirmModal(message).subscribe(() => {
      this.governanceService.removeGovernance(entity.id).subscribe((res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Delete,
          EntityEnum.COMPANY_GOVERNERANCE,
        );
        this.getGovernanceCommittees();
      });
    });
  }
  save() {
    if (this.deal != null) {
      this.governanceService.saveCompanyGovernance(this.deal.company.id, this.governanceView).subscribe((res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.COMPANY_GOVERNERANCE,
        );
      });
    } else {
      this.governanceService.saveCompanyGovernance(this.company.id, this.governanceView).subscribe((res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.COMPANY_GOVERNERANCE,
        );
      });
    }
  }

  viewGoverneranceHistory() {
    let title = 'Revisions';
    var data = {
      entity: !isNil(this.deal) ? this.deal : this.company,
      entityName: EntityAuditEnum.COMPANY_GOVERNERANCE,
    };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  updateVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.COMMITTEE_STABLE)
      .subscribe();
  }
}
