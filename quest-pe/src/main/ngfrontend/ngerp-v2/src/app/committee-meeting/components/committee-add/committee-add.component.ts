import { Component, ElementRef, OnInit, Renderer2, ViewChild } from '@angular/core';
import { Committee } from '../../models/committee';
import { CommitteeService } from '../../services/committee.service';
import { COMMITTEE_TYPES, COMMITTEE_ADD_CONFIG } from '../../committee-meeting.config';
import { CommitteeParameters } from '../../models/committee-parameters';
import { switchMap } from 'rxjs/operators';
import { Observable, of } from 'rxjs';
import { isNil } from 'lodash';
import { SearchService } from 'src/app/utils/services/search.service';
import { CustomSearchEntityEnum, SearchDirective, AuditComponent } from 'utils-lib';
import { AddOtherOperationTypeComponent } from 'src/app/pipeline/components/deal-details/profile/add-other-operation-type/add-other-operation-type.component';
import { WindowService, WindowConfigService, INTRO_CONFIG_PIPELINE } from 'window-lib';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { UserManagement, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-committee-add',
  templateUrl: './committee-add.component.html',
  styleUrls: ['./committee-add.component.css'],
})
export class CommitteeAddComponent extends AuditComponent implements OnInit {
  @ViewChild('schDirective', { static: true }) schDirective: SearchDirective;
  committee: Committee;
  committeeTypes: any[];
  parameters: CommitteeParameters;
  submitted: boolean;
  componentName: any;
  disabledCompany: boolean;
  disabledDeal: boolean = false;
  disabledFund: boolean = false;
  showTeamsLink: boolean = false;

  teamsLink: string;
  users: UserManagement[] = [];
  disabledParticipants: boolean = true;

  searchFundEntities: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.FUND];
  searchDealEntities: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.DEAL];
  fundId: number;
  constructor(
    private translateService: TranslateService,
    private committeeService: CommitteeService,
    public searchService: SearchService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private renderer: Renderer2,
    private globalMessageService: GlobalMessageService,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedAuditService);
    this.committee = new Committee();
    this.committeeTypes = COMMITTEE_TYPES;
    this.parameters = new CommitteeParameters();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    if (!isNil(this.data)) {
      this.committee.deal = this.data.deal;
      this.committee.company = this.data.company;
      this.disabledCompany = true;
      if (this.isFundMode()) {
        this.committee.fund = this.data.fund;
        this.fundId = this.committee.fund ? this.committee.fund.id : null;
        this.disableFundField();
      } else if (this.isDealMode()) {
        this.committee.deal = this.data.deal;
        this.disableDealField();
        if (this.data.fund) {
          this.committee.fund = this.data.fund;
          this.disableFundField();
        }
      }
    }
    this.getParameters();
    console.log(this.committee);
  }

  isGlobalMode(): boolean {
    return isNil(this.data) || (!isNil(this.data) && !this.isDealMode() && this.isFundMode());
  }

  isCompanyMode(): boolean {
    return !isNil(this.data) && this.data?.isCompanyMode;
  }

  isDealMode(): boolean {
    return !isNil(this.data) && this.data?.isDealMode;
  }

  isFundMode(): boolean {
    return !isNil(this.data) && this.data?.isFundMode;
  }

  disableDealField() {
    this.disabledDeal = true;
  }

  disableFundField() {
    this.disabledFund = true;
  }

  isDealFieldDisabled(): boolean {
    return this.disabledDeal || (this.isGlobalMode && isNil(this.committee.fund));
  }

  selectDefaultMeetingTypeAndLocation() {
    if (isNil(this.data)) {
      this.parameters.commiteeTypes.forEach((commiteeType: any) => {
        if (commiteeType.defaultValue) {
          this.committee.committeeType = commiteeType;
        }
      });
      this.parameters.committeeLocations.forEach((committeeLocation: any) => {
        if (committeeLocation.defaultValue) {
          this.committee.committeeLocation = committeeLocation;
        }
      });
    }
  }

  getParameters() {
    this.committeeService
      .getParameters()
      .pipe(switchMap((params) => this.transformParams(params)))
      .subscribe((res) => {
        this.parameters.locations = res['countries'];
        //this.parameters.participants = res['users'];
        this.parameters.commiteeTypes = res['commiteeTypes'];
        this.parameters.committeeLocations = res['committeeLocations'];
        this.selectDefaultMeetingTypeAndLocation();
        console.log(this.parameters);
      });
  }

  getSelectedCategoryParameters() {
    this.disabledParticipants = false;
    this.committeeService
      .getParametersByMemebrTypeId(this.committee.committeeType.id)
      .pipe(switchMap((params) => this.transformParams(params)))
      .subscribe((res) => {
        console.log(res);
        this.parameters.locations = res['countries'];
        this.parameters.commiteeTypes = res['commiteeTypes'];
        this.parameters.committeeLocations = res['committeeLocations'];
        this.parameters.lastCommitteeMembershipConfigUsers = res['lastCommitteeMembershipConfigUsers'];
        this.parameters.lastCommitteeMembershipConfigUsers
          .filter((member) => !member.permanent)
          .map((member) => this.parameters.participants.push(member.user));
      });
  }

  searchName(event) {
    this.schDirective.syncSearch(event, this.parameters.committeeLocations, 'value');
    this.schDirective.searchResults.push({ value: 'other', type: 'OTHER' });
  }
  onSelectLocation(event) {
    let windowConf = { ...COMMITTEE_ADD_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addOtherCommitteeLocation;
    if (event.type == 'OTHER') {
      this.committee.committeeLocation = null;
      this.windowService
        .openWindowDeprecated(
          AddOtherOperationTypeComponent,
          { type: 'OTHER_COMMITTEE_LOCATION' },
          this.windowConfigService.createConfig(windowConf, this.componentName.ADD_OTHER_LOCATION),
        )
        .then((addWindow) => {
          addWindow.onDataChange.subscribe((res) => {
            this.committee.committeeLocation = res;
          });
        });
    }
  }

  transformParams(params): Observable<any> {
    params.users.map((user) => {
      user.username = `${user.firstName} ${user.lastName}`;
    });
    return of(params);
  }

  validSave(): boolean {
    return this.committee.committeeType != null &&
      this.committee.date != null &&
      this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS')
      ? this.committee.deal != null
      : true;
  }

  save() {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    this.committeeService.saveCommittee(this.committee).subscribe(
      (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.COMMITTEE_OVERVIEW,
        );
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.COMMITTEE_OVERVIEW,
        );
      },
    );
  }

  showTeamsLinkSection() {
    this.showTeamsLink = true;
    this.teamsLink = this.committee.teamsLink != null ? this.committee.teamsLink : '';
  }

  saveTeamsLink() {
    this.committee.teamsLink =
      this.teamsLink.length != 0
        ? this.teamsLink.startsWith('http://') || this.teamsLink.startsWith('https://')
          ? this.teamsLink
          : `http://${this.teamsLink}`
        : null;
    this.showTeamsLink = false;
  }
  cancel() {
    this.closeEvent.emit();
  }

  onFundChange(selectedFund: any): void {
    this.fundId = selectedFund ? selectedFund.id : null;
    this.committee.deal = null;
  }

  dealSearch = (query: string) => {
    return this.searchService.searchRelatedToFundDeals(query, this.fundId);
  };

  fundSearch = (query: string) => {
    if (this.isCompanyMode()) {
      return this.searchService.searchFundsRelatedToDealCompany(query, this.data?.company.id);
    }
    return this.searchService.searchFunds(query);
  };

  uploadFinishedEvent($event) {
    console.log('finsihed');

    this.committee.documents.forEach((file) => {
      file.relatedTo = [];
      if (!isNil(this.data) && !isNil(this.data.relatedToEntity)) {
        if (Array.isArray(this.data.relatedToEntity)) {
          file.relatedTo = [...this.data.relatedToEntity];
        } else {
          file.relatedTo.push(this.data.relatedToEntity);
        }
      }
      if (this.data && this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }
}
