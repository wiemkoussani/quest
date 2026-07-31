import { Component, ElementRef, OnInit, Renderer2, ViewChild } from '@angular/core';
import { ConfirmationDialogService, INTRO_CONFIG_PIPELINE, WindowConfigService, WindowService } from 'window-lib';
import { saveAs } from 'file-saver';
import { NotificationStatusEnum, EntityAuditEnum, PageQuery, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FOLLOWUP_CONFIG } from '../../../committee-meeting.config';
import { AddFollowUpComponent } from '../add-follow-up/add-follow-up.component';
import { CommitteeService } from '../../../services/committee.service';
import { FollowUp } from '../../../models/follow-up';
import { switchMap } from 'rxjs/operators';
import { noop, Observable, of } from 'rxjs';
import { isNil } from 'lodash';
import { Table } from 'primeng/table';
import { AuditComponent, FilterService, GLOBAL_DOCUMENTS_CONFIG, LARGE, TableDirective } from 'utils-lib';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';
import { TableUtil } from '../../../../utils/models/table-util';
import { TableConfig } from '../../../committee-config';
import { FollowUpListFilter } from '../../../models/follow-up-list-filter';
import { DocumentsListComponent } from '../../../../documents/components/documents-list/documents-list.component';

@Component({
  selector: 'app-follow-up-list',
  templateUrl: './follow-up-list.component.html',
  styleUrls: ['./follow-up-list.component.css'],
})
export class FollowUpListComponent extends AuditComponent implements OnInit {
  @ViewChild('followUpTable', { static: true }) table: Table;
  followUps: FollowUp[] = [];
  nbOfRows: number = 20;
  filterWord: string;
  filterFields: any[] = [
    'topic',
    'discussion',
    'action',
    'relatedTo.shortName',
    'owner.username',
    'initialDate',
    'updatedDate',
    'comment',
  ];
  componentName: any;
  dealOverviewMode: boolean = false;
  fundMode: boolean = false;
  companyMode: boolean = false;
  totalRecords: number;
  tableDirective: TableDirective;
  currentPage: number = 1;

  filter: FollowUpListFilter;
  tableUtil: TableUtil;

  responseIconList = {
    null: 'fa fa-question response-item',
    YES: 'fa fa-check response-item',
    NO: 'fa fa-times response-item',
    ONGOING: 'fa fa-refresh response-item',
    N_A: 'fa fa-ban response-item',
  };
  responseClassMap = {
    null: 'question',
    YES: 'check',
    NO: 'times',
    ONGOING: 'refresh',
    N_A: 'ban',
  };
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private committeeService: CommitteeService,
    private filterService: FilterService,
    private translateService: TranslateService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    if (this.dealOverviewMode || this.fundMode || this.companyMode) {
      this.committeeService.setCommitteeMode(false);
    }
    this.filter = new FollowUpListFilter(
      !this.dealOverviewMode && !this.fundMode && !this.companyMode ? this.data.committeeId : null,
      this.fundMode ? this.data.fund.id : null,
      this.dealOverviewMode ? this.data.id : null,
      this.companyMode ? this.data.id : null,
    );
    this.committeeService.setFollowUpListFilter(this.filter);
    this.committeeService.readOnly = this.data.readOnly;
    this.committeeService.revisionId = this.data.revisionId;
    this.tableUtil = new TableUtil(
      this.committeeService.loadFollowUpsPage,
      this.committeeService.getFollowUpsTableColumns,
      null,
      TableConfig.getFollowUpFieldMapping(),
    );
  }

  addFollowUp() {
    let data: any = { committeeId: this.data.committeeId, documentSource: this.data.documentSource };
    let windowConf = { ...FOLLOWUP_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.manageFollowUp;
    this.windowService
      .openWindowDeprecated(
        AddFollowUpComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_FOLLOW_UP),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.COMMITTEE_FOLLOW_UP,
          );
          this.tableDirective.reloadTable();
          this.getCommitteeFollowUps();
        });
      });
  }

  getCommitteeFollowUps() {
    this.followUps = [];
    if (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS')) {
      this.committeeService.loadFollowUpsPage(new PageQuery(1, 20, 1)).subscribe((res) => {
        this.totalRecords = res.count;
        this.followUps = res['results'];
      });
    } else if (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.TOPICS')) {
      this.committeeService
        .getCommitteeFollowUps(this.data.committeeId)
        .pipe(switchMap((follows) => this.transformEntries(follows)))
        .subscribe((res) => {
          this.followUps = res['results'];
        });
    }
  }

  showDocumentsList(data?) {
    this.windowService
      .openWindowDeprecated(
        DocumentsListComponent,
        { viewMode: true, documents: data },
        this.windowConfigService.createConfig(GLOBAL_DOCUMENTS_CONFIG, ' Documents List'),
      )
      .then((documentsList) => {});
  }

  transformEntries(followUps): Observable<any> {
    followUps.results.map((followUp) => {
      !isNil(followUp.owner)
        ? (followUp.owner.username = `${followUp.owner.firstName} ${followUp.owner.lastName}`)
        : noop();
      followUp.attachementsDisplay = '';
      followUp.attachement.map((doc) => {
        if (followUp.attachement.indexOf(doc) == 0) {
          followUp.attachementsDisplay += doc.name;
        } else {
          followUp.attachementsDisplay += `,${doc.name}`;
        }
      });
    });
    return of(followUps);
  }

  editFollowUp(followUp: FollowUp) {
    console.log(followUp);
    let data: any = {
      committeeId: followUp.committeeId,
      followUp: { ...followUp },
      documentSource: this.data.documentSource,
    };
    let windowConf = { ...FOLLOWUP_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.manageFollowUp;
    data = { ...data, isReadOnlyAccessRights: !this.isFollowUpEditable(followUp) };
    this.windowService
      .openWindowDeprecated(
        AddFollowUpComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_FOLLOW_UP),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Edit,
            EntityEnum.COMMITTEE_FOLLOW_UP,
          );
          this.getCommitteeFollowUps();
        });
      });
  }

  downloadZipDocuments(followUp: FollowUp) {
    let ids: number[] = [];
    followUp.attachement.map((doc) => {
      ids.push(doc.id);
    });
    this.committeeService.downloadZipFile(ids).subscribe(
      (res) => {
        const data = new Blob([res], { type: 'text/zip' });
        saveAs(data, 'Attachements.zip');
      },
      (err) => {
        console.log(err);
      },
    );
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateFollowUps: FollowUp[] = this.table.first != 0 ? this.followUps.slice(0, this.table.first) : [];
      let page: FollowUp[] = this.followUps.slice(this.table.first, this.table.first + this.nbOfRows);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateFollowUps.push(entry);
      });
      this.table.value = duplicateFollowUps;
      this.table.totalRecords = duplicateFollowUps.length;
    } else {
      this.table.value = this.followUps;
      this.table.totalRecords = this.followUps.length;
    }
  }

  removeFollowUp(followUp) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this committee followup ?')
      .subscribe(() => {
        this.committeeService.deleteFollowUp(followUp.id).subscribe(() => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Delete,
            EntityEnum.COMMITTEE_FOLLOW_UP,
          );
          this.getCommitteeFollowUps();
          this.tableDirective.reloadTable();
        });
      });
  }

  viewHistory(committee) {
    const title = 'Revisions';
    const data = { entity: committee, entityName: EntityAuditEnum.COMMITTEE_FOLLOW_UP };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  paginate(event) {
    this.currentPage = event.page + 1;
    this.committeeService.getCommitteesPage(new PageQuery(event.page + 1, 20, this.currentPage)).subscribe((res) => {
      this.followUps = res['results'];
    });
  }

  isFollowUpViewable(followUp: FollowUp) {
    return followUp.permissionLevel > 1;
  }

  isFollowUpEditable(followUp: FollowUp) {
    return followUp.permissionLevel > 2;
  }

  isFollowUpDeletable(followUp: FollowUp): boolean {
    return followUp.permissionLevel === 4;
  }
}
