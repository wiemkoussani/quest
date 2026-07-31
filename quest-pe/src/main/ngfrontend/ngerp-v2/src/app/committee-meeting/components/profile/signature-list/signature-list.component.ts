import { Component, ElementRef, OnInit, Renderer2, ViewChild } from '@angular/core';
import { CommitteeParameters } from 'src/app/committee-meeting/models/committee-parameters';
import { Signature } from 'src/app/committee-meeting/models/signature';
import { CommitteeService } from 'src/app/committee-meeting/services/committee.service';
import { SignatureAddComponent } from '../signature-add/signature-add.component';
import { SIGNATURE_CONFIG } from 'src/app/committee-meeting/committee-meeting.config';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_PORTFOLIO,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { NotificationStatusEnum, EntityEnum, NotificationTypeEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { switchMap } from 'rxjs/operators';
import { Observable, of } from 'rxjs';
import { Table } from 'primeng/table';
import { AuditComponent, FilterService, LARGE } from 'utils-lib';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';
import { isNil } from 'lodash';

@Component({
  selector: 'app-signature-list',
  templateUrl: './signature-list.component.html',
  styleUrls: ['./signature-list.component.css'],
})
export class SignatureListComponent extends AuditComponent implements OnInit {
  @ViewChild('SignatureTable', { static: false }) table: Table;
  signatures: Signature[];
  parameters: CommitteeParameters;
  submitted: boolean;
  nbOfRows: number = 20;
  totalRecords: number = 0;
  filterWord: string;
  meetingType: string;
  componentName: any;
  filterFields: any[] = ['permanentMember.username', 'exCommiteeTitle', 'privateEquityTitle', 'signature', 'comments'];

  constructor(
    private translateService: TranslateService,
    private committeeService: CommitteeService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private filterService: FilterService,
    private confirmationDialogService: ConfirmationDialogService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    this.signatures = [];
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    this.getSignatures();
    this.setCommitteeMeetingType();
  }

  setCommitteeMeetingType() {
    this.committeeService.getCommitteeSummary(this.data.committeeId).subscribe((res) => {
      this.meetingType = res.committeeType.value;
    });
  }

  getSignatures() {
    this.signatures = [];
    this.getSignaturesFromSource(this.data.committeeId, this.data.revisionId)
      .pipe(switchMap((signatures) => this.transformSignatures(signatures)))
      .subscribe((res) => {
        this.totalRecords = res.count;
        this.signatures = [...res];
      });
  }
  getSignaturesFromSource(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.committeeService.getSignature(id);
    }
    return this.committeeService.getSignatureAtSpecificRevision(id, revisionId);
  }

  transformSignatures(signatures): Observable<any> {
    signatures.map((sign) => {
      sign.permanentMember.username = `${sign.permanentMember.firstName} ${sign.permanentMember.lastName}`;
    });
    return of(signatures);
  }

  addSignature() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.addSignature;
    let data: any = { committeeId: this.data.committeeId, mode: 'add' };
    this.windowService
      .openWindowDeprecated(
        SignatureAddComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_SIGNATURE),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          if (res != 'error') {
            this.globalMessageService.NotificationPopupGenerator(
              NotificationStatusEnum.Success,
              NotificationTypeEnum.Save,
              EntityEnum.COMMITTEE_SIGNATURE,
            );
            this.getSignatures();
          } else {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Info,
              'Member is already existing!',
            );
          }
        });
      });
  }

  editSignature(signature: Signature) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.editsignature;
    let data: any = {
      committeeId: this.data.committeeId,
      signature,
      mode: 'edit',
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
    };
    this.windowService
      .openWindowDeprecated(
        SignatureAddComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_SIGNATURE),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Edit,
            EntityEnum.COMMITTEE_SIGNATURE,
          );
          this.getSignatures();
        });
      });
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateSignatures: Signature[] = this.table.first != 0 ? this.signatures.slice(0, this.table.first) : [];
      let page: Signature[] = this.signatures.slice(this.table.first, this.table.first + this.nbOfRows);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateSignatures.push(entry);
      });
      this.table.value = duplicateSignatures;
      this.table.totalRecords = duplicateSignatures.length;
    } else {
      this.table.value = this.signatures;
      this.table.totalRecords = this.signatures.length;
    }
  }

  deleteSignature(signature: Signature) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this committee signature ?')
      .subscribe(() => {
        this.committeeService.deleteSignature(signature.id, this.data.committeeId).subscribe(() => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Delete,
            EntityEnum.COMMITTEE_SIGNATURE,
          );
          this.getSignatures();
        });
      });
  }

  viewHistory(committee) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    const data = { entity: committee, entityName: EntityEnum.COMMITTEE_SIGNATURE, committeeId: this.data.committeeId };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }
}
