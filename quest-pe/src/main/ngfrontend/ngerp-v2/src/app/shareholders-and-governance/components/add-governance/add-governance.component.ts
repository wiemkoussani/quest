import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
} from '@angular/core';
import { AuditComponent, CustomSearchEntityEnum, SearchDirective } from 'utils-lib';
import { CommitteeMembership } from 'src/app/shareholders-and-governance/models/committee-membership';
import { ShareholderService } from 'src/app/shareholders-and-governance/services/shareholder.service';
import { INTRO_CONFIG_COMPANY, INTRO_CONFIG_CONTACT, WindowConfigService, WindowService } from 'window-lib';
import { SearchService } from 'src/app/utils/services/search.service';
import { CustomFormVisibilityMap, NotificationStatusEnum, SubModuleScopeEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { isNil } from 'lodash';
import { AddSummarizedContactComponent } from 'src/app/utils/components/add-summarized-contact/add-summarized-contact.component';
import { SUMMARIZED_CONTACT_CONFIG } from 'src/app/utils/components/add-summarized-contact/summarized-contact.config';
import { ADD_COMPANY_CONFIG } from 'src/app/utils/components/add-company/company.config';
import { CommitteeMember } from 'src/app/pipeline/models/committee-member';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { AddCompanySummaryComponent } from 'company-deal-lib';
import { CustomFormVisibilityService } from 'src/app/custom-form/services/custom-form-visiblity.service';
import { PermissionService } from 'src/app/utils/services/permission.service';

@Component({
  selector: 'app-add-governance',
  templateUrl: './add-governance.component.html',
  styleUrls: ['./add-governance.component.css'],
})
export class AddGovernanceComponent extends AuditComponent implements OnInit {
  @ViewChild('searchDirective', { static: true }) schDirective: SearchDirective;

  @Input() data;
  @Output() valueChange = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent: EventEmitter<any> = new EventEmitter();

  governance: CommitteeMembership;
  dealId: number;
  companyId: number;

  //type: string;

  himself: any;
  governanceName: any;
  editMode: boolean = false;

  submitted: boolean;

  validCustomFields: boolean = true;
  searchingList: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.COMPANY,
    CustomSearchEntityEnum.CONTACT,
    CustomSearchEntityEnum.INVESTOR,
    CustomSearchEntityEnum.USER,
  ];
  customFormVisibilityMap: CustomFormVisibilityMap = new CustomFormVisibilityMap();

  constructor(
    private shareholderService: ShareholderService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private customFormVisibilityService: CustomFormVisibilityService,
    private permissionService: PermissionService,
  ) {
    super(sharedService);
    this.himself = {
      name: 'Himself',
      id: '',
      type: 'OTHER',
    };
  }

  ngOnInit() {
    //this.type = this.data.type;
    this.dealId = !isNil(this.data.deal) ? this.data.deal.id : null;
    this.companyId = !isNil(this.data.company) ? this.data.company.id : null;

    if (this.data.governance != null) {
      this.setData();
    } else {
      this.governance = new CommitteeMembership();
      this.governance.startDate = new Date();
      this.governance.endDate = new Date();
      this.editMode = false;
    }

    //this.governance.type = this.type;
    this.schDirective.searchResults.push(this.himself);
    this.initVisibilityMap();
  }
  setData() {
    this.governance = this.data.governance;
    this.editMode = true;
    if (this.governance.himself == true) this.governance.representing = this.himself;
  }

  clearItem(field: string) {
    switch (field) {
      case 'Name': {
        this.governance.name = null;
        break;
      }
      case 'Representing': {
        this.governance.representing = null;
        this.schDirective.searchResults.push(this.himself);
        break;
      }
      default: {
        break;
      }
    }
  }

  searchRepresenting(event) {
    this.schDirective.searchResults = [];
    this.schDirective.searchResults.push(this.himself);
    if (event.query.length != 0) {
      this.schDirective.asyncSearch(event, this.searchService.searchBeneficiaryOwnerNames, null, [this.himself]);
    }
  }

  validSave(): boolean {
    console.log(this.governance.endDate, '    ', this.governance.endDate >= this.governance.startDate);
    return (
      !isNil(this.governance.name) && this.governance.endDate >= this.governance.startDate && this.validCustomFields
    );
  }
  save() {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }

    let representing: any;
    representing = this.governance.representing;
    if (representing != null && representing.name == 'Himself') {
      this.governance.himself = true;
    } else {
      this.governance.himself = false;
    }
    let committeeMember: CommitteeMember = this.data.committeeMember;
    if (this.editMode) {
      let index = committeeMember.committeMemberships.findIndex((a) => a.id == this.governance.id);
      committeeMember.committeMemberships[index] = this.governance;

      let updatedGovernance = { ...committeeMember.committeMemberships[index] };
      if (this.governance.himself) {
        updatedGovernance.representing = this.governance.name;
      }
      committeeMember.committeMemberships[index] = updatedGovernance;
    } else {
      let gov = { ...this.governance };
      if (this.governance.himself) gov.representing = this.governance.name;
      committeeMember.committeMemberships.push(gov);
    }
    if (this.dealId != null) {
      this.shareholderService.saveCompanyDealCommitteeMember(this.dealId, committeeMember).subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    } else {
      this.shareholderService.saveCompanyCommitteeMember(this.companyId, committeeMember).subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    }
  }

  addContact(field) {
    let windowConf = { ...SUMMARIZED_CONTACT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addSummarizedContact;
    let data: any = { isFakeContact: true };
    this.windowService
      .openWindowDeprecated(
        AddSummarizedContactComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Add contact'),
      )
      .then((contactWindow) => {
        contactWindow.onDataChange.subscribe((contact) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Contact has been saved successfully',
            'Success',
          );
          let entry: any = {};
          entry = { id: contact.id, name: `${contact.firstName} ${contact.lastName}`, type: 'CONTACT' };
          this.governance[field] = entry;
        });
      });
  }

  addOtherCompany(field) {
    let windowConf = { ...ADD_COMPANY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMPANY.addcompany;
    let overviewWindow = this.windowService
      .openWindowDeprecated(
        AddCompanySummaryComponent,
        { category: { category: 'OTHER', value: 'Other' }, isQuickAddOtherCompany: true },
        this.windowConfigService.createConfig(windowConf, 'Add other company'),
      )
      .then((otherCompanyWindow) => {
        otherCompanyWindow.onDataChange.subscribe((company) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Company had been saved successfully',
            'Success',
          );
          let entry: any = {};
          entry = { id: company.id, name: company.name, type: 'OTHER_COMPANY' };
          this.governance[field] = entry;
        });
      });
  }
  cancel() {
    this.closeEvent.emit();
  }

  initVisibilityMap() {
    let governance = new CommitteeMembership();
    governance.submittedForm = this.governance.submittedForm;
    governance.committeeMember = new CommitteeMember(this.data.committeeMember.committeeMemberShipParam);
    governance.committeeMember.committeMemberships = this.data.committeeMember.committeMemberships;
    this.customFormVisibilityService
      .getUpdatedCustomFormVisibilityMapInstantlyByCustomTabViewId(this.data.customTabView.id, governance)
      .subscribe(
        (res) => (this.customFormVisibilityMap = res),
        (error) => console.log(error),
      );
  }

  updateVisibilityMap() {
    let governance = new CommitteeMembership();
    governance.submittedForm = this.governance.submittedForm;
    governance.committeeMember = new CommitteeMember(this.data.committeeMember.committeeMemberShipParam);
    governance.committeeMember.committeMemberships = this.data.committeeMember.committeMemberships;
    this.customFormVisibilityService.getUpdatedCustomFormVisibilityMapBuCustomTabViewId(
      this.data.customTabView.id,
      governance,
      (res) => (this.customFormVisibilityMap = res),
    );
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }
}
