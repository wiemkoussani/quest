import {
  Component,
  OnInit,
  Input,
  Output,
  EventEmitter,
  ComponentFactoryResolver,
  ChangeDetectorRef,
  TemplateRef,
  Injector,
  ApplicationRef,
  ViewContainerRef,
  ViewChild,
  ElementRef,
  Renderer2,
} from '@angular/core';
import {
  Fund,
  WindowDisplayConfiguration,
  TeamManagement,
  BankAccount,
  SubModuleScopeEnum,
  CustomForm,
  NotificationStatusEnum,
  NotificationTypeEnum,
  EntityEnum,
} from 'models-lib';
import { FundProfileService } from '../../services/fund-profile.service';
import { isNil } from 'lodash';
import { FundParameters } from '../../models/fund-parameters';
import { SearchService } from '../../../utils/services/search.service';
import { WindowConfigService, WindowService, INTRO_CONFIG_CONTACT } from 'window-lib';
import { FundState } from '../../models/fund-state';
import { MailComponent } from 'src/app/utils/components/mail/mail.component';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { OtherTeamService } from 'src/app/user-management/services/other-team.service';
import { noop, Observable } from 'rxjs';
import { InvestorContactDislayWindowComponent } from './investor-contact-dislay-window/investor-contact-dislay-window.component';
import { ADD_FUND_MEETING_CONFIG } from 'src/app/fund-meeting/fund-Meeting.config';
import { Contact } from 'src/app/investors/models/Contact';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FormBuilderService } from '../../../custom-form/services/form-builder.service';
import { GlobalMessageService } from '../../../utils/services/global-message.service';

@Component({
  selector: 'app-fund-profile',
  templateUrl: './fund-profile.component.html',
  styleUrls: ['./fund-profile.component.css'],
})
export class FundProfileComponent extends AuditComponent implements OnInit {
  @ViewChild('email', { read: ViewContainerRef, static: true }) emailContainerRef: ViewContainerRef;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  emailComponent: MailComponent;
  fund: Fund = new Fund();
  // currentFund: Fund = new Fund();
  fundParameters: FundParameters;
  fundState: FundState;
  funds: any[];
  teams: TeamManagement[] = [];
  team: TeamManagement;
  bankAccounts: BankAccount[] = [];
  windowDisplayConfig: WindowDisplayConfiguration;
  isDuplicatedShortName: boolean = false;
  isDuplicatedName: boolean = false;
  validCustomFields: boolean = true;
  oldShortName: any;

  originalFundName: any = {
    fullName: null,
    shortName: null,
  };
  customForm: CustomForm;
  contactUserSearchEntities: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.CONTACT, CustomSearchEntityEnum.USER];
  investorCompaniesSearchEntities: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.COMPANY,
    CustomSearchEntityEnum.INVESTOR,
  ];
  userSearchEntities: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.USER];
  contactCompanySearchEntities: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.CONTACT,
    CustomSearchEntityEnum.COMPANY,
  ];
  investorContactSearchEntities: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.CONTACT,
    CustomSearchEntityEnum.INVESTOR,
  ];
  fundSearchEntities: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.FUND];
  constructor(
    private fundProfileService: FundProfileService,
    private globalMessageService: GlobalMessageService,
    private componentFactoryResolver: ComponentFactoryResolver,
    public searchService: SearchService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private otherTeamService: OtherTeamService,
    public featureToggleService: FeatureToggleService,
    private notificationService: NotificationService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    private formBuilderService: FormBuilderService,
  ) {
    super(sharedAuditService);

    this.windowDisplayConfig = new WindowDisplayConfiguration();
    this.fundParameters = new FundParameters();
    this.fundState = new FundState();
    this.funds = [] = [];
    this.team = new TeamManagement();
  }

  ngOnInit() {
    this.getCustomForm();
    this.getFund();
    this.getTeams();
    this.setParameters();
    this.getAllBankAccounts();
  }
  getCustomForm() {
    this.formBuilderService.getCustomForm(SubModuleScopeEnum.FUND_PROFILE, this.getFundId()).subscribe(
      (customForm: CustomForm) => {
        this.customForm = customForm;
      },
      (err) => {
        this.customForm = {
          id: null,
          entityScope: SubModuleScopeEnum.FUND_PROFILE,
          fieldSets: [],
        };
      },
    );
  }
  async getFund() {
    if (!isNil(this.data) && !isNil(this.data.fund)) {
      this.fundState.editMode = true;
      await this.getFundFromSource(this.data.fund.id, this.data.revisionId)
        .toPromise()
        .then((res) => {
          this.fund = { ...res };
          this.originalFundName = {
            fullName: this.fund.name.toLowerCase(),
            shortName: this.fund.shortName.toLowerCase(),
          };
          if (!isNil(this.fund.fundOwners))
            this.fund.fundOwners.forEach((fundOwner) => {
              fundOwner.name = `${fundOwner.firstName} ${fundOwner.lastName}`;
            });
          this.setOverlapOtherFunds();
        });
    } else {
      this.fund.fundOwners = [{ ...this.notificationService.user }];
      if (!isNil(this.fund.fundOwners))
        this.fund.fundOwners.forEach((fundOwner) => {
          fundOwner.name = `${fundOwner.firstName} ${fundOwner.lastName}`;
        });
    }
  }
  getFundFromSource(id: number, revisionId: number): Observable<any> {
    if (isNil(revisionId)) {
      return this.fundProfileService.getFund(id);
    }
    return this.fundProfileService.getFundAtSpecificRevision(id, revisionId);
  }

  getTeams() {
    this.otherTeamService.getTeamList().subscribe((res) => {
      this.teams = [...res];
    });
  }

  setParameters() {
    this.fundProfileService.getParameters().subscribe((res) => {
      this.fundParameters = { ...res };
      this.selectDefaultFundStatus();
    });
    console.log(JSON.stringify(this.fundParameters));
  }

  selectDefaultFundStatus() {
    if (isNil(this.data.fund)) {
      this.fundParameters.fundStatusParameters.forEach((fundStatus: any) => {
        if (fundStatus.defaultValue) {
          this.fund.fundStatusParameter = fundStatus;
        }
      });
      this.fundParameters.fundType.forEach((fundType: any) => {
        if (fundType.defaultValue) {
          this.fund.fundType = fundType;
        }
      });
      this.fundParameters.legalForm.forEach((legalForm: any) => {
        if (legalForm.defaultValue) {
          this.fund.legalForm = legalForm;
        }
      });
      this.fundParameters.currency.forEach((currency: any) => {
        if (currency.defaultCurrency) {
          this.fund.currency = currency;
        }
      });
    }
  }

  setOverlapOtherFunds() {
    this.fund.otherFund.map((fund) => {
      this.funds.push(fund);
    });
  }

  addFund() {
    let fund: any = {
      fund: null,
      description: null,
      invalid: false,
    };
    this.funds.push(fund);
  }

  validateExistence(isFullName: boolean) {
    console.log('validation');
    if (isFullName && !isNil(this.fund.name)) {
      this.originalFundName.fullName === this.fund.name.toLowerCase()
        ? (this.isDuplicatedName = false)
        : this.fundProfileService
            .checkFundNameExistence(this.fund.name)
            .subscribe((res) => (this.isDuplicatedName = res.result));
    } else if (!isNil(this.fund.shortName)) {
      this.originalFundName.shortName === this.fund.shortName.toLowerCase()
        ? (this.isDuplicatedShortName = false)
        : this.fundProfileService
            .checkFundShortNameExistence(this.fund.shortName)
            .subscribe((res) => (this.isDuplicatedShortName = res.result));
    }
  }

  nameChanged(event) {
    if (isNil(this.fund.shortName) || this.fund.shortName == this.oldShortName) {
      this.fund.shortName = event;
      this.validateExistence(false);
    }
    this.oldShortName = this.fund.name;
    this.validateExistence(true);
  }

  validSave(invalidForm): boolean {
    let isValid: boolean;
    let validRegion: boolean = this.fund.fundRegion.length != 0;
    let validName: boolean = !isNil(this.fund.name) ? this.fund.name.length != 0 : false;
    let validShortName: boolean = !isNil(this.fund.shortName) ? this.fund.shortName.length != 0 : false;
    let validJuridiction: boolean = !isNil(this.fund.juridiction) ? this.fund.juridiction.length != 0 : false;
    isValid =
      validRegion &&
      validName &&
      validShortName &&
      validJuridiction &&
      !isNil(this.fund.fundType) &&
      !isNil(this.fund.fundStatusParameter) &&
      !isNil(this.fund.currency) &&
      !isNil(this.fund.fundOwners) &&
      this.fund.fundOwners.length > 0 &&
      !this.isDuplicatedName &&
      !this.isDuplicatedShortName &&
      this.validCustomFields;
    if (isValid && invalidForm) {
      isValid = false;
    }
    return isValid;
  }

  saveFund(invalidForm: boolean) {
    this.fundState.submitted = true;
    if (!this.validSave(invalidForm)) {
      return;
    }
    //this.updateContactMails();
    this.fund.otherFund = [...this.funds];
    this.fundProfileService.saveFund(this.fund).subscribe(
      (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.FUND,
        );
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.FUND,
        );
      },
    );
  }

  onClear(field: string) {
    switch (field) {
      case 'FundType': {
        this.fund.fundType = null;
        break;
      }
      case 'FundStatus': {
        this.fund.fundStatusParameter = null;
        break;
      }
      case 'Currency': {
        this.fund.currency = null;
        break;
      }
      case 'LegalForm': {
        this.fund.legalForm = null;
        break;
      }
    }
  }

  showLinkSection() {
    this.fundState.addLink = true;
  }

  saveLink() {
    this.fund.linkToDocument =
      this.fund.linkToDocument.length != 0
        ? this.fund.linkToDocument.startsWith('http://') || this.fund.linkToDocument.startsWith('https://')
          ? this.fund.linkToDocument
          : `http://${this.fund.linkToDocument}`
        : null;

    // this.fund.linkToDocument.length != 0 ? (this.fund.linkToDocument.startsWith("http://") || this.fund.linkToDocument.startsWith("https://") ?noop: `http://${this.fund.linkToDocument}`):noop;
    this.fundState.addLink = false;
  }

  cancel() {
    if (this.fundState.editMode) {
      this.funds = [];
      this.fundProfileService.getFund(this.data.fund.id).subscribe((res) => {
        this.fund = { ...res };
        this.setOverlapOtherFunds();
        this.closeEvent.emit();
      });
    } else {
      this.closeEvent.emit();
    }
  }

  invalidOverlapFundsDescriptions(): boolean {
    let aux: boolean = false;
    this.funds.map((fund) => {
      if (fund.invalid) {
        aux = true;
      }
    });
    return aux;
  }

  getAllBankAccounts() {
    this.fundProfileService.getAllBankAccounts().subscribe((res) => {
      this.bankAccounts = [...res];
    });
  }

  deleteOverleapFund(fund, index) {
    if (this.funds.length > 1) {
      this.funds.splice(index, 1);
    } else if (this.funds.length == 1) {
      this.funds = [];
      //this.addFund();
    }
  }

  hasUpdateAccess(): boolean {
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
  }

  isOwnerUpdatable(): boolean {
    return (
      isNil(this.data) || isNil(this.data.fund) || (!isNil(this.data) && !isNil(this.data.isOwner) && this.data.isOwner)
    );
  }

  getFundId(): number | null {
    if (this.data != null && this.data.fund != null) {
      return this.data.fund.id;
    }
    return null;
  }
}
