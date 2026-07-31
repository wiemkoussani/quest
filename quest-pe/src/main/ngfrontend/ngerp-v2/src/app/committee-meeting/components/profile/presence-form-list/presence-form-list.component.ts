import { Component, ElementRef, OnInit, Renderer2, ViewChild } from '@angular/core';
import { PresenceForm } from 'src/app/committee-meeting/models/presence-form';
import { switchMap } from 'rxjs/operators';
import { Observable, of } from 'rxjs';
import { CommitteeService } from 'src/app/committee-meeting/services/committee.service';
import { ConfirmationDialogService, INTRO_CONFIG_PIPELINE, WindowConfigService, WindowService } from 'window-lib';
import { PresenceFormAddComponent } from '../presence-form-add/presence-form-add.component';
import { NotificationStatusEnum, EntityEnum, NotificationTypeEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { PRESENCE_FORM_CONFIG } from 'src/app/committee-meeting/committee-meeting.config';
import { Table } from 'primeng/table';
import { AuditComponent, FilterService, LARGE } from 'utils-lib';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';
import { isNil } from 'lodash';
import { OverlayPanel } from 'primeng/overlaypanel';

@Component({
  selector: 'app-presence-form-list',
  templateUrl: './presence-form-list.component.html',
  styleUrls: ['./presence-form-list.component.css'],
})
export class PresenceFormListComponent extends AuditComponent implements OnInit {
  @ViewChild('FormsTable', { static: false }) table: Table;
  PresForms: PresenceForm[];
  submitted: boolean;
  meetingType: string;
  nbOfRows: number = 20;
  totalRecords: number = 0;
  filterWord: string;
  componentName: any;
  filterFields: any[] = ['nonPermanentMember.username', 'privateEquityTitle', 'signature', 'topic'];

  constructor(
    private translateService: TranslateService,
    private committeeService: CommitteeService,
    private windowService: WindowService,
    private globalMessageService: GlobalMessageService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private filterService: FilterService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    this.PresForms = [];
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    this.getPresenceForms();
    this.setCommitteeMeetingType();
  }
  setCommitteeMeetingType() {
    this.committeeService.getCommitteeSummary(this.data.committeeId).subscribe((res) => {
      this.meetingType = res.committeeType.value;
    });
  }
  getPresenceForms() {
    this.PresForms = [];
    this.getPresenceFormsFromSource(this.data.committeeId, this.data.revisionId)
      .pipe(switchMap((forms) => this.transformPresenceForms(forms)))
      .subscribe((res) => {
        console.log(res);
        this.totalRecords = res.count;
        this.PresForms = [...res];
      });
  }
  getPresenceFormsFromSource(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.committeeService.getPresenceForms(id);
    }
    return this.committeeService.getPresenceFormsAtSpecificRevision(id, revisionId);
  }

  transformPresenceForms(forms): Observable<any> {
    forms.map((presForm) => {
      presForm.nonPermanentMember.username = `${presForm.nonPermanentMember.firstName} ${presForm.nonPermanentMember.lastName}`;
    });
    return of(forms);
  }

  addPresenceForm() {
    let data: any = { committeeId: this.data.committeeId, mode: 'add' };
    let windowConf = { ...PRESENCE_FORM_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.presenceForm;
    this.windowService
      .openWindowDeprecated(
        PresenceFormAddComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_PRESENCE_FORM),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          if (res != 'error') {
            this.globalMessageService.NotificationPopupGenerator(
              NotificationStatusEnum.Success,
              NotificationTypeEnum.Save,
              EntityEnum.COMMITTEE_PRESENCE_FORM,
            );
            this.getPresenceForms();
          } else {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Info,
              'Member is already existing!',
            );
          }
        });
      });
  }

  editPresenceForm(presForm: PresenceForm) {
    let data: any = {
      committeeId: this.data.committeeId,
      presenceForm: presForm,
      mode: 'edit',
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
    };
    let windowConf = { ...PRESENCE_FORM_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.presenceForm;
    this.windowService
      .openWindowDeprecated(
        PresenceFormAddComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_PRESENCE_FORM),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Edit,
            EntityEnum.COMMITTEE_PRESENCE_FORM,
          );
          this.getPresenceForms();
        });
      });
  }

  deletePresenceForm(presenceForm: PresenceForm) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this presence form ?')
      .subscribe(() => {
        this.committeeService.deletePresenceForm(presenceForm.id, this.data.committeeId).subscribe(() => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Delete,
            EntityEnum.COMMITTEE_PRESENCE_FORM,
          );
          this.getPresenceForms();
        });
      });
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateForms: PresenceForm[] = this.table.first != 0 ? this.PresForms.slice(0, this.table.first) : [];
      let page: PresenceForm[] = this.PresForms.slice(this.table.first, this.table.first + this.nbOfRows);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateForms.push(entry);
      });
      this.table.value = duplicateForms;
      this.table.totalRecords = duplicateForms.length;
    } else {
      this.table.value = this.PresForms;
      this.table.totalRecords = this.PresForms.length;
    }
  }

  viewHistory(presenceForm: PresenceForm) {
    const title = 'Revisions';
    const data = {
      entity: presenceForm,
      entityName: EntityEnum.COMMITTEE_PRESENCE_FORM,
      committeeId: this.data.committeeId,
    };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }
}
